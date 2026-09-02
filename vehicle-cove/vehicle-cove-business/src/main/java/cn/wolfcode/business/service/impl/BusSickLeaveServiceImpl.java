package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusBpmnInfo;
import cn.wolfcode.business.domain.BusSickLeave;
import cn.wolfcode.business.domain.BusSickLeaveAudit;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.mapper.BusBpmnInfoMapper;
import cn.wolfcode.business.mapper.BusSickLeaveAuditMapper;
import cn.wolfcode.business.mapper.BusSickLeaveMapper;
import cn.wolfcode.business.service.IBusSickLeaveService;
import cn.wolfcode.business.util.DateUtil;
import cn.wolfcode.business.vo.HistoryVO;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.domain.entity.SysUser;
import cn.wolfcode.common.exception.ServiceException;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.common.utils.StringUtils;
import cn.wolfcode.system.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Comment;
import org.activiti.engine.task.Task;
import org.activiti.image.impl.DefaultProcessDiagramGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BusSickLeaveServiceImpl extends ServiceImpl<BusSickLeaveMapper, BusSickLeave> implements IBusSickLeaveService {

    @Autowired
    private BusSickLeaveMapper busSickLeaveMapper;

    @Autowired
    private BusSickLeaveAuditMapper busSickLeaveAuditMapper;

    @Autowired
    private BusBpmnInfoMapper busBpmnInfoMapper;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询病假单列表
     *
     * @param busSickLeave 查询对象
     * @return 列表
     */
    @Override
    public List<BusSickLeave> selectSickLeaveList(BusSickLeave busSickLeave) {

        // 1.参数合理化验证
        if (busSickLeave == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.构造查询条件
        LambdaQueryWrapper<BusSickLeave> wrapper = new LambdaQueryWrapper<>();

        // 审核状态（仅当状态不为null时添加）
        if (busSickLeave.getStatus() != null) {
            wrapper.eq(BusSickLeave::getStatus, busSickLeave.getStatus());
        }

        // 创建人搜索
        if (StringUtils.hasText(busSickLeave.getCreateBy())) {
            wrapper.like(BusSickLeave::getCreateBy, busSickLeave.getCreateBy());
        }

        // ========== 高级时间搜索：基于请假开始日期(start_date) ==========
        String beginDate = busSickLeave.getSearchBeginDate();
        String endDate = busSickLeave.getSearchEndDate();

        boolean hasBegin = StringUtils.hasText(beginDate);
        boolean hasEnd = StringUtils.hasText(endDate);

        if (hasBegin || hasEnd) {
            // 验证日期格式
            if (hasBegin && !DateUtil.isValidDate(beginDate, "yyyy-MM-dd")) {
                throw new RuntimeException("开始日期格式不合法，必须为 yyyy-MM-dd");
            }
            if (hasEnd && !DateUtil.isValidDate(endDate, "yyyy-MM-dd")) {
                throw new RuntimeException("结束日期格式不合法，必须为 yyyy-MM-dd");
            }

            // 验证日期范围合理性
            if (hasBegin && hasEnd && beginDate.compareTo(endDate) > 0) {
                throw new RuntimeException("开始日期不能大于结束日期");
            }

            // 构建查询条件
            if (hasBegin && hasEnd) {
                // 完整日期范围：beginDate <= start_date <= endDate
                wrapper.ge(BusSickLeave::getStartDate, beginDate);
                wrapper.le(BusSickLeave::getStartDate, endDate);
            } else if (hasBegin) {
                // 只有开始日期：搜索从该日期开始及之后的请假
                wrapper.ge(BusSickLeave::getStartDate, beginDate);
            } else {
                // 只有结束日期：搜索截止到该日期的请假
                wrapper.le(BusSickLeave::getStartDate, endDate);
            }
        }

        // 按创建时间倒序排列（最新的在前）
        wrapper.orderByDesc(BusSickLeave::getCreateTime);

        // 执行查询
        List<BusSickLeave> result = list(wrapper);

        // 填充流程实例ID（用于前端查看进度和历史审批）
        if (result != null && !result.isEmpty()) {
            for (BusSickLeave sickLeave : result) {
                BusSickLeaveAudit audit = busSickLeaveAuditMapper.selectBySickLeaveId(sickLeave.getId());
                if (audit != null) {
                    sickLeave.setInstanceId(audit.getInstanceId());
                }
            }
        }
        return result;
    }

    /**
     * 添加病假单
     *
     * @param busSickLeave 实体对象
     * @return 添加结果
     */
    @Override
    public boolean save(BusSickLeave busSickLeave) {

        // 1.参数验证
        if (busSickLeave == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.必填字段验证
        if (StringUtils.isNull(busSickLeave.getUserId())) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (StringUtils.isNull(busSickLeave.getUserName())) {
            throw new RuntimeException("用户名称不能为空");
        }
        if (StringUtils.isNull(busSickLeave.getStartDate())) {
            throw new RuntimeException("开始时间不能为空");
        }
        if (StringUtils.isNull(busSickLeave.getEndDate())) {
            throw new RuntimeException("结束时间不能为空");
        }
        if (StringUtils.isEmpty(busSickLeave.getReason())) {
            throw new RuntimeException("请假理由不能为空");
        }

        // 3.时间验证（支持当天请假）
        DateUtil.validateLeaveDateRange(busSickLeave.getStartDate(), busSickLeave.getEndDate());

        // 4.自动计算请假天数
        busSickLeave.setDays(DateUtil.calculateDays(busSickLeave.getStartDate(), busSickLeave.getEndDate()));

        // 5.设置初始状态：<=1天无需审核，>1天等待审核
        if (busSickLeave.getStatus() == null) {
            if (busSickLeave.getDays() != null && busSickLeave.getDays() <= 1) {
                busSickLeave.setStatus(BusSickLeave.STATUS_NO_AUDIT);
            } else {
                busSickLeave.setStatus(BusSickLeave.STATUS_INIT);
            }
        }
        if (busSickLeave.getIsDelete() == null) {
            busSickLeave.setIsDelete(BusSickLeave.is_Not_Delete);
        }
        if (busSickLeave.getCreateBy() == null) {
            busSickLeave.setCreateBy(SecurityUtils.getUsername());
        }
        if (busSickLeave.getCreateTime() == null) {
            busSickLeave.setCreateTime(new Date());
        }

        // 6.调用父类方法保存
        boolean result = super.save(busSickLeave);

        // 7.小于等于1天的请假，同步保存审核记录
        if (result && busSickLeave.getDays() != null && busSickLeave.getDays() <= 1) {
            BusSickLeaveAudit audit = new BusSickLeaveAudit();
            audit.setSickLeaveId(busSickLeave.getId());
            audit.setSickLeaveNo("SL" + System.currentTimeMillis());
            audit.setStatus(BusSickLeaveAudit.STATUS_PASS);
            audit.setCreateBy(SecurityUtils.getUsername());
            audit.setCreateTime(new Date());
            audit.setRemark("请假天数小于等于1天，无需审核");
            busSickLeaveAuditMapper.insert(audit);
        }

        return result;
    }

    /**
     * 修改病假单
     *
     * @param busSickLeave 实体对象
     * @return 修改结果
     */
    @Override
    public boolean updateById(BusSickLeave busSickLeave) {

        // 1.参数验证
        if (busSickLeave == null || busSickLeave.getId() == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.必填字段验证
        if (StringUtils.isNull(busSickLeave.getUserId())) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (StringUtils.isNull(busSickLeave.getUserName())) {
            throw new RuntimeException("用户名称不能为空");
        }
        if (StringUtils.isNull(busSickLeave.getStartDate())) {
            throw new RuntimeException("开始时间不能为空");
        }
        if (StringUtils.isNull(busSickLeave.getEndDate())) {
            throw new RuntimeException("结束时间不能为空");
        }
        if (StringUtils.isEmpty(busSickLeave.getReason())) {
            throw new RuntimeException("请假理由不能为空");
        }

        // 3.时间验证
        DateUtil.validateLeaveDateRange(busSickLeave.getStartDate(), busSickLeave.getEndDate());

        // 4.重新计算天数
        busSickLeave.setDays(DateUtil.calculateDays(busSickLeave.getStartDate(), busSickLeave.getEndDate()));

        // 5.设置更新人
        busSickLeave.setUpdateBy(SecurityUtils.getUsername());
        busSickLeave.setUpdateTime(new Date());

        // 6.调用父类方法更新
        return super.updateById(busSickLeave);
    }

    /**
     * 发起病假单审核
     *
     * @param id            病假单id
     * @param managerUserId 部门经理用户id
     * @return 发起结果
     */
    @Override
    public AjaxResult submitAudit(Long id, Long managerUserId) {

        // 1.参数验证
        if (id == null) {
            throw new RuntimeException("参数错误：病假单ID不能为空");
        }
        if (managerUserId == null) {
            throw new RuntimeException("参数错误：部门经理ID不能为空");
        }

        // 2.病假单对象验证
        BusSickLeave sickLeave = busSickLeaveMapper.selectById(id);
        if (sickLeave == null) {
            throw new RuntimeException("病假单不存在：" + id);
        }

        // 3.状态验证：仅初始化状态可发起审核
        if (sickLeave.getStatus() != BusSickLeave.STATUS_INIT) {
            throw new RuntimeException("非初始化状态的病假单不允许发起审核：" + sickLeave.getStatus());
        }

        // 4.查询病假单流程定义
        BusBpmnInfo bpmnInfo = busBpmnInfoMapper.selectBusBpmnInfoByBpmnType(BusSickLeaveAudit.FLOW_AUDIT_TYPE);
        if (bpmnInfo == null) {
            throw new ServiceException("找不到病假单审批流程，请先部署流程");
        }
        String processDefinitionKey = bpmnInfo.getProcessDefinitionKey();

        // 5.大于1天：启动流程
        Map<String, Object> variables = new HashMap<>();
        variables.put("managerUserId", managerUserId.toString());

        // 6.启动流程实例（使用病假单id作为businessKey）
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                processDefinitionKey,
                String.valueOf(sickLeave.getId()),
                variables
        );

        // 7.保存审核记录
        BusSickLeaveAudit audit = new BusSickLeaveAudit();
        audit.setSickLeaveId(sickLeave.getId());
        audit.setSickLeaveNo("SL" + System.currentTimeMillis());
        audit.setInstanceId(instance.getId());
        audit.setStatus(BusSickLeaveAudit.STATUS_IN_PROGRESS);
        audit.setCreateBy(SecurityUtils.getUsername());
        audit.setCreateTime(new Date());
        busSickLeaveAuditMapper.insert(audit);

        // 8.更新病假单状态为审核中
        sickLeave.setStatus(BusSickLeave.STATUS_IN_PROGRESS);
        busSickLeaveMapper.updateById(sickLeave);

        return AjaxResult.success("审核已发起");
    }

    /**
     * 流程图
     *
     * @param instanceId 流程实例id
     * @return 流程图
     */
    @Override
    public InputStream getProcessImage(String instanceId) {

        // 1.参数验证
        if (instanceId == null || instanceId.isEmpty()) {
            throw new RuntimeException("参数错误：流程实例ID不能为空");
        }

        try {
            // 2.流程图的生成器
            DefaultProcessDiagramGenerator diagramGenerator = new DefaultProcessDiagramGenerator();
            
            // 使用系统默认字体，避免"宋体"不存在的问题
            String fontName = "Arial";

            // 3.实例对象验证
            ProcessInstance instance = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(instanceId)
                    .singleResult();
                    
            if (instance == null) {
                // 查询历史实例流程
                List<HistoricTaskInstance> historyInstanceList = historyService.createHistoricTaskInstanceQuery()
                        .processInstanceId(instanceId)
                        .list();
                if (historyInstanceList != null && !historyInstanceList.isEmpty()) {
                    HistoricTaskInstance historyInstance = historyInstanceList.get(0);
                    BpmnModel bpmnModel = repositoryService.getBpmnModel(historyInstance.getProcessDefinitionId());
                    if (bpmnModel == null) {
                        throw new RuntimeException("无法获取流程模型");
                    }
                    return diagramGenerator.generateDiagram(
                            bpmnModel,
                            Collections.emptyList(),
                            Collections.emptyList(),
                            fontName,
                            fontName,
                            fontName
                    );
                }
                throw new RuntimeException("流程实例不存在");
            }

            // 4.获取流程模型
            BpmnModel bpmnModel = repositoryService.getBpmnModel(instance.getProcessDefinitionId());
            if (bpmnModel == null) {
                throw new RuntimeException("无法获取流程模型");
            }

            // 5.获取当前活动节点
            List<Task> taskList = taskService.createTaskQuery()
                    .processInstanceId(instanceId)
                    .list();

            // 6.如果当前没有活动节点(任务)，流程可能已结束
            if (taskList == null || taskList.isEmpty()) {
                return diagramGenerator.generateDiagram(
                        bpmnModel,
                        Collections.emptyList(),
                        Collections.emptyList(),
                        fontName,
                        fontName,
                        fontName
                );
            }

            // 7.存在活动节点(任务)，收集所有活动节点Id
            List<String> activeActivityIds = new ArrayList<>();
            for (Task task : taskList) {
                String executionId = task.getExecutionId();
                if (executionId != null) {
                    try {
                        List<String> activityIds = runtimeService.getActiveActivityIds(executionId);
                        if (activityIds != null && !activityIds.isEmpty()) {
                            activeActivityIds.addAll(activityIds);
                        }
                    } catch (Exception e) {
                        // 执行实例可能已结束，忽略异常
                    }
                }
            }

            // 8.生成流程图（高亮显示活动节点）
            return diagramGenerator.generateDiagram(
                    bpmnModel,
                    activeActivityIds,
                    Collections.emptyList(),
                    fontName,
                    fontName,
                    fontName
            );
        } catch (Exception e) {
            throw new RuntimeException("生成流程图失败：" + e.getMessage(), e);
        }
    }

    /**
     * 撤销病假单审核
     *
     * @param id 病假单id
     * @return 撤销结果
     */
    @Override
    public AjaxResult retract(Long id) {

        // 1.参数验证
        if (id == null) {
            throw new RuntimeException("参数错误：病假单ID不能为空");
        }

        // 2.病假单对象验证
        BusSickLeave sickLeave = busSickLeaveMapper.selectById(id);
        if (sickLeave == null) {
            throw new RuntimeException("病假单不存在：" + id);
        }

        // 3.状态验证：仅审核中状态可撤销
        if (sickLeave.getStatus() != BusSickLeave.STATUS_IN_PROGRESS) {
            throw new RuntimeException("非审核中状态不允许撤回：" + sickLeave.getStatus());
        }

        // 4.查询审核记录获取流程实例id
        BusSickLeaveAudit audit = busSickLeaveAuditMapper.selectBySickLeaveId(id);
        if (audit == null || audit.getInstanceId() == null) {
            throw new RuntimeException("未找到病假单审核记录或流程实例");
        }

        // 5.执行撤回(实际删除流程实例)
        runtimeService.deleteProcessInstance(audit.getInstanceId(), "用户撤回");

        // 6.更新审核记录状态为审核撤销
        audit.setStatus(BusSickLeaveAudit.STATUS_CANCEL);
        audit.setUpdateBy(SecurityUtils.getUsername());
        audit.setUpdateTime(new Date());
        busSickLeaveAuditMapper.updateById(audit);

        // 7.更新病假单状态为初始化
        sickLeave.setStatus(BusSickLeave.STATUS_INIT);
        busSickLeaveMapper.updateById(sickLeave);

        return AjaxResult.success("撤回成功");
    }

    /**
     * 待办任务列表
     *
     * @param busSickLeave 待办任务参数
     * @return 待办任务列表
     */
    @Override
    public List<BusSickLeave> todoTaskList(BusSickLeave busSickLeave) {

        // 1.获取当前登录用户id
        Long userId = SecurityUtils.getUserId();

        // 2.查询病假单流程定义
        BusBpmnInfo bpmnInfo = busBpmnInfoMapper.selectBusBpmnInfoByBpmnType(BusSickLeaveAudit.FLOW_AUDIT_TYPE);
        if (bpmnInfo == null) {
            throw new ServiceException("找不到病假单审批流程");
        }
        String processDefinitionKey = bpmnInfo.getProcessDefinitionKey();

        // 3.获取待办任务列表
        List<Task> taskList = taskService.createTaskQuery()
                .processDefinitionKey(processDefinitionKey)
                .taskAssignee(userId.toString())
                .list();

        // 4.任务列表为空直接返回
        if (taskList == null || taskList.size() == 0) {
            return Collections.emptyList();
        }

        // 5.根据businessKey获取病假单
        List<BusSickLeave> sickLeaveList = new ArrayList<>();
        for (Task task : taskList) {
            ProcessInstance instance = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(task.getProcessInstanceId())
                    .singleResult();
            if (instance == null) {
                continue;
            }
            String businessKey = instance.getBusinessKey();
            if (businessKey == null) {
                continue;
            }
            Long sickLeaveId = Long.valueOf(businessKey);
            BusSickLeave sickLeave = busSickLeaveMapper.selectById(sickLeaveId);
            if (sickLeave != null) {
                sickLeave.setInstanceId(instance.getId());
                sickLeaveList.add(sickLeave);
            }
        }
        return sickLeaveList;
    }

    /**
     * 提交功能（完成任务）
     *
     * @param auditTaskDTO 任务完成参数
     * @return 任务完成结果
     */
    @Override
    public AjaxResult completeTask(AuditTaskDTO auditTaskDTO) {

        // 1.参数验证
        if (auditTaskDTO == null) {
            throw new RuntimeException("参数错误：任务完成参数不能为空");
        }
        if (auditTaskDTO.getId() == null) {
            throw new RuntimeException("参数错误：病假单ID不能为空");
        }
        if (auditTaskDTO.getAuditStatus() == null) {
            throw new RuntimeException("参数错误：审核状态不能为空");
        }

        // 2.病假单对象验证
        BusSickLeave sickLeave = busSickLeaveMapper.selectById(auditTaskDTO.getId());
        if (sickLeave == null) {
            throw new RuntimeException("病假单不存在：" + auditTaskDTO.getId());
        }

        // 3.状态验证
        if (sickLeave.getStatus() != BusSickLeave.STATUS_IN_PROGRESS) {
            throw new RuntimeException("非审核中状态不允许审批：" + sickLeave.getStatus());
        }

        // 4.查询审核记录
        BusSickLeaveAudit audit = busSickLeaveAuditMapper.selectBySickLeaveId(sickLeave.getId());
        if (audit == null) {
            throw new RuntimeException("未找到病假单审核记录");
        }

        // 5.获取任务对象
        Long userId = SecurityUtils.getUserId();
        Task task = taskService.createTaskQuery()
                .processInstanceId(audit.getInstanceId())
                .taskAssignee(String.valueOf(userId))
                .singleResult();

        if (task == null) {
            throw new RuntimeException("当前用户无审批任务");
        }

        // 6.判断是否通过
        boolean isPass = auditTaskDTO.getAuditStatus().equals(BusSickLeaveAudit.STATUS_PASS);

        // 7.拼接审批信息字符串
        StringBuffer stringBuffer = new StringBuffer();
        SysUser user = sysUserMapper.selectUserById(userId);
        String userNickName = user != null ? user.getNickName() : SecurityUtils.getUsername();
        stringBuffer.append("审核人：").append(userNickName).append("；");
        stringBuffer.append("审核结果：[").append(isPass ? "通过" : "拒绝").append("]；");
        stringBuffer.append("审核意见：").append(auditTaskDTO.getInfo() != null ? auditTaskDTO.getInfo() : "").append("");

        // 8.添加审批信息
        taskService.addComment(task.getId(), audit.getInstanceId(), stringBuffer.toString());

        // 9.添加流程变量
        Map<String, Object> map = new HashMap<>();
        map.put("shopOwner", isPass);

        // 10.设置流程变量并完成任务
        runtimeService.setVariables(audit.getInstanceId(), map);
        taskService.complete(task.getId(), map);

        // 11.更新审核记录备注
        StringBuffer result = new StringBuffer();
        result.append(audit.getRemark() != null ? audit.getRemark() : "")
                .append("\n")
                .append(stringBuffer.toString());
        audit.setRemark(result.toString());
        audit.setUpdateBy(SecurityUtils.getUsername());
        audit.setUpdateTime(new Date());
        busSickLeaveAuditMapper.updateById(audit);

        // 12.判断本次任务是否审核完成
        if (isPass) {
            // 审核通过
            List<Task> list = taskService.createTaskQuery()
                    .processInstanceId(audit.getInstanceId())
                    .list();
            if (list.isEmpty()) {
                // 没有后续任务：更新病假单和审核记录为通过
                sickLeave.setStatus(BusSickLeave.STATUS_PASS);
                busSickLeaveMapper.updateById(sickLeave);

                audit.setStatus(BusSickLeaveAudit.STATUS_PASS);
                busSickLeaveAuditMapper.updateById(audit);
            }
        } else {
            // 审核不通过：病假单和审核记录更新为拒绝
            sickLeave.setStatus(BusSickLeave.STATUS_REJECT);
            busSickLeaveMapper.updateById(sickLeave);

            audit.setStatus(BusSickLeaveAudit.STATUS_REJECT);
            busSickLeaveAuditMapper.updateById(audit);
        }

        return AjaxResult.success("审批完成!");
    }

    /**
     * 已完成任务列表
     *
     * @param busSickLeave 病假单
     * @return 已完成任务列表
     */
    @Override
    public List<BusSickLeave> doneTaskList(BusSickLeave busSickLeave) {

        // 1.查询审批人
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectUserById(userId);
        String userNickName = user != null ? user.getNickName() : SecurityUtils.getUsername();

        // 2.查询该审批人已完成的病假单审核列表（根据审批人昵称匹配审核记录备注）
        List<BusSickLeave> result = busSickLeaveMapper.selectSickLeaveDoneListByNickName(userNickName);

        // 填充流程实例ID（用于前端查看进度和历史审批）
        if (result != null && !result.isEmpty()) {
            for (BusSickLeave sickLeave : result) {
                BusSickLeaveAudit audit = busSickLeaveAuditMapper.selectBySickLeaveId(sickLeave.getId());
                if (audit != null) {
                    sickLeave.setInstanceId(audit.getInstanceId());
                }
            }
        }
        return result;
    }

    /**
     * 查询审批历史列表
     *
     * @param instanceId 实例id
     * @return 审批历史列表
     */
    @Override
    public List<HistoryVO> historyTaskList(String instanceId) {

        // 1.参数合理化校验
        if (instanceId == null || instanceId.isEmpty()) {
            throw new RuntimeException("参数错误：实例id不能为空");
        }

        // 2.根据实例id查询历史任务列表
        List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(instanceId)
                .list();

        // 3.判断list是否为空
        if (list == null || list.size() == 0) {
            return Collections.emptyList();
        }

        // 4.封装数据
        List<HistoryVO> historyVOList = new ArrayList<>();
        for (HistoricTaskInstance historicTask : list) {
            String taskName = historicTask.getName();
            Date startTime = historicTask.getStartTime();
            Date endTime = historicTask.getEndTime();
            Long durationInMillis = historicTask.getDurationInMillis();
            // 获取审批信息
            List<Comment> taskComments = taskService.getTaskComments(historicTask.getId());
            String comment = "";
            if (taskComments != null && taskComments.size() > 0) {
                comment = taskComments.get(0).getFullMessage();
            }
            // 封装数据
            HistoryVO historyVO = new HistoryVO();
            historyVO.setTaskName(taskName);
            historyVO.setStartTime(startTime);
            historyVO.setEndTime(endTime);
            historyVO.setDurationInMillis(durationInMillis);
            historyVO.setComment(comment);
            historyVOList.add(historyVO);
        }
        return historyVOList;
    }
}
