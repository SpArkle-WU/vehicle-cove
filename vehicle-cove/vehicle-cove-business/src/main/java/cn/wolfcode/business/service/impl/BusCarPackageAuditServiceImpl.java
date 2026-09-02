package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusBpmnInfo;
import cn.wolfcode.business.domain.BusCarPackageAudit;
import cn.wolfcode.business.domain.BusServiceItem;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.mapper.BusBpmnInfoMapper;
import cn.wolfcode.business.mapper.BusCarPackageAuditMapper;
import cn.wolfcode.business.mapper.BusServiceItemMapper;
import cn.wolfcode.business.service.IBusCarPackageAuditService;
import cn.wolfcode.business.vo.HistoryVO;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.domain.entity.SysUser;
import cn.wolfcode.common.exception.ServiceException;
import cn.wolfcode.common.utils.DateUtils;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.system.mapper.SysUserMapper;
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
import java.util.*;

/**
 * 套餐审核Service业务层处理
 *
 * @author wolfcode
 * @date 2026-07-21
 */
@Service
@Transactional
public class BusCarPackageAuditServiceImpl implements IBusCarPackageAuditService {
    @Autowired
    private BusCarPackageAuditMapper busCarPackageAuditMapper;
    @Autowired
    private RuntimeService runtimeService;
    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private BusServiceItemMapper busServiceItemMapper;
    @Autowired
    private BusBpmnInfoMapper busBpmnInfoMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private HistoryService historyService;

    /**
     * 查询套餐审核
     *
     * @param id 套餐审核主键
     * @return 套餐审核
     */
    @Override
    public BusCarPackageAudit selectBusCarPackageAuditById(Long id) {
        return busCarPackageAuditMapper.selectBusCarPackageAuditById(id);
    }

    /**
     * 查询套餐审核列表
     *
     * @param busCarPackageAudit 套餐审核
     * @return 套餐审核
     */
    @Override
    public List<BusCarPackageAudit> selectBusCarPackageAuditList(BusCarPackageAudit busCarPackageAudit) {
        return busCarPackageAuditMapper.selectBusCarPackageAuditList(busCarPackageAudit);
    }

    /**
     * 新增套餐审核
     *
     * @param busCarPackageAudit 套餐审核
     * @return 结果
     */
    @Override
    public int insertBusCarPackageAudit(BusCarPackageAudit busCarPackageAudit) {
        busCarPackageAudit.setCreateTime(DateUtils.getNowDate());
        return busCarPackageAuditMapper.insertBusCarPackageAudit(busCarPackageAudit);
    }

    /**
     * 修改套餐审核
     *
     * @param busCarPackageAudit 套餐审核
     * @return 结果
     */
    @Override
    public int updateBusCarPackageAudit(BusCarPackageAudit busCarPackageAudit) {
        return busCarPackageAuditMapper.updateBusCarPackageAudit(busCarPackageAudit);
    }

    /**
     * 批量删除套餐审核
     *
     * @param ids 需要删除的套餐审核主键
     * @return 结果
     */
    @Override
    public int deleteBusCarPackageAuditByIds(Long[] ids) {
        return busCarPackageAuditMapper.deleteBusCarPackageAuditByIds(ids);
    }

    /**
     * 删除套餐审核信息
     *
     * @param id 套餐审核主键
     * @return 结果
     */
    @Override
    public int deleteBusCarPackageAuditById(Long id) {
        return busCarPackageAuditMapper.deleteBusCarPackageAuditById(id);
    }

    /**
     * 流程图
     *
     * @param instanceId 流程实例id
     * @return 流程图
     */
    @Override
    public InputStream getProcessImage(String instanceId) {

        // 1.参数合理化验证
        if (instanceId == null || instanceId.isEmpty()) {
            throw new RuntimeException("参数错误：流程实例ID不能为空");
        }

        // 流程图的生成器
        DefaultProcessDiagramGenerator diagramGenerator = new DefaultProcessDiagramGenerator();
        // 2.实例对象验证
        ProcessInstance instance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(instanceId)
                .singleResult();
        if (instance == null) {

            // 查询历史实例流程（一个流程可能有多个历史任务，使用list而非singleResult）
            List<HistoricTaskInstance> historyInstanceList = historyService.createHistoricTaskInstanceQuery()
                    .processInstanceId(instanceId)
                    .list();
            if (historyInstanceList != null && !historyInstanceList.isEmpty()) {
                // 存在历史实例，显示流程图（无高亮）
                HistoricTaskInstance historyInstance = historyInstanceList.get(0);
                BpmnModel bpmnModel = repositoryService.getBpmnModel(historyInstance.getProcessDefinitionId());
                if (bpmnModel == null) {
                    throw new RuntimeException("无法获取流程模型");
                }
                return diagramGenerator.generateDiagram(
                        bpmnModel,
                        Collections.emptyList(),  // 高亮节点列表（无高亮）
                        Collections.emptyList(),  // 高亮连线列表（无高亮）
                        "宋体",
                        "宋体",
                        "宋体"
                );
            }
            throw new RuntimeException("流程实例不存在");
        }
        // 3.获取流程模型
        BpmnModel bpmnModel = repositoryService.getBpmnModel(instance.getProcessDefinitionId());
        if (bpmnModel == null) {
            throw new RuntimeException("无法获取流程模型");
        }

        // 4.获取当前活动节点
        List<Task> taskList = taskService.createTaskQuery()
                .processInstanceId(instanceId)
                .list();

        List<String> activeActivityIds = new ArrayList<>();

        // 如果当前没有活动节点(任务)，流程可能已结束
        if (taskList == null || taskList.isEmpty()) {
            // 流程已结束，不标记任何活动节点
            return diagramGenerator.generateDiagram(
                    bpmnModel,
                    Collections.emptyList(),  // 高亮节点列表
                    Collections.emptyList(),  // 高亮连线列表
                    "宋体",
                    "宋体",
                    "宋体"
            );
        }

        // 存在活动节点(任务)，收集所有活动节点Id
        for (Task task : taskList) {
            String executionId = task.getExecutionId();
            if (executionId != null) {
                try {
                    // 获取该执行实例下的活动节点Id
                    List<String> activityIds = runtimeService.getActiveActivityIds(executionId);
                    if (activityIds != null && !activityIds.isEmpty()) {
                        activeActivityIds.addAll(activityIds);
                    }
                } catch (Exception e) {
                    // 处理执行实例可能已结束的情况
                    throw new RuntimeException("执行实例可能已结束：" + executionId);
                }
            }
        }

        // 5.生成流程图（高亮显示活动节点）
        InputStream inputStream = diagramGenerator.generateDiagram(
                bpmnModel,
                activeActivityIds,  // 高亮当前活动节点
                Collections.emptyList(),  // 高亮连线（可根据需要添加）
                "宋体",
                "宋体",
                "宋体"
        );
        return inputStream;
    }

    /**
     * 撤回套餐审核
     *
     * @param id 套餐审核id
     * @return 撤回结果
     */
    @Override
    public AjaxResult retract(Long id) {

        // 1.参数验证
        if (id == null) {
            throw new RuntimeException("参数错误：套餐审核ID不能为空");
        }

        // 2.审核对象验证
        BusCarPackageAudit audit = this.selectBusCarPackageAuditById(id);
        if (audit == null) {
            throw new RuntimeException("套餐审核不存在：" + id);
        }

        // 3.状态验证
        if (audit.getStatus() != BusCarPackageAudit.STATUS_IN_PROGRESS) {
            throw new RuntimeException("非审核中状态不允许撤回：" + audit.getStatus());
        }

        // 4.执行撤回(实际实例执行删除)
        runtimeService.deleteProcessInstance(audit.getInstanceId(), "用户撤回");

        // 5.撤回成功 -->服务项更新状态-->初始化
        busServiceItemMapper.changeAuditStatus(audit.getServiceItemId(), BusServiceItem.AUDITSTATUS_INIT);

        // 6.审核表更新套餐审核状态 -->审核撤销
        audit.setStatus(BusCarPackageAudit.STATUS_CANCEL);
        busCarPackageAuditMapper.updateBusCarPackageAudit(audit);

        // 7.返回结果
        return AjaxResult.success("撤回成功");
    }

    /**
     * 待办任务列表
     *
     * @param busCarPackageAudit 待办任务参数
     * @return 待办任务列表
     */
    @Override
    public List<BusCarPackageAudit> todoTaskList(BusCarPackageAudit busCarPackageAudit) {

        // 1.获取当前登录用户id
        Long userId = SecurityUtils.getUserId();

        // 2.查到套餐审核的流程定义
        BusBpmnInfo bpmnInfo = busBpmnInfoMapper.selectBusBpmnInfoByBpmnType(BusCarPackageAudit.FLOW_AUDIT_TYPE);
        if (bpmnInfo == null) {
            throw new ServiceException("找不到套餐审批流程");
        }

        // 3.获取流程定义key
        String processDefinitionKey = bpmnInfo.getProcessDefinitionKey();

        // 4.获取待办任务列表
        List<Task> taskList = taskService.createTaskQuery()
                .processDefinitionKey(processDefinitionKey)
                .taskAssignee(userId.toString())
                .list();

        // 5.任务列表为空 -->返回空列表
        if (taskList == null || taskList.size() == 0) {
            return Collections.emptyList();
        }

        // 6.任务列表不为空 -->获取任务列表对应的套餐审核对象
        List<BusCarPackageAudit> auditList = new ArrayList<>();
        for (Task task : taskList) {
            ProcessInstance instance = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(task.getProcessInstanceId())
                    .singleResult();
            // 获取任务对应的套餐审核对象
            String businessKey = instance.getBusinessKey();
            Long auditId = Long.valueOf(businessKey);
            // 获取套餐审核对象
            BusCarPackageAudit audit = busCarPackageAuditMapper.selectBusCarPackageAuditById(auditId);
            // 添加到列表中
            auditList.add(audit);
        }
        // 7.返回结果
        return auditList;
    }

    /**
     * 提交功能(完成任务)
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
            throw new RuntimeException("参数错误：任务ID不能为空");
        }
        if (auditTaskDTO.getAuditStatus() == null) {
            throw new RuntimeException("参数错误：审核状态不能为空");
        }

        // 2.任务对应的审批对象验证
        BusCarPackageAudit audit = busCarPackageAuditMapper.selectBusCarPackageAuditById(auditTaskDTO.getId());
        if (audit == null) {
            throw new RuntimeException("任务不存在：" + auditTaskDTO.getId());
        }

        // 3.审批状态验证
        if (audit.getStatus() != BusCarPackageAudit.STATUS_IN_PROGRESS) {
            throw new RuntimeException("非审核中状态不允许审批：" + audit.getStatus());
        }

        // 4.获取任务对象
        Long userId = SecurityUtils.getUserId();
        Task taskList = taskService.createTaskQuery()
                .processInstanceId(audit.getInstanceId())
                .taskAssignee(String.valueOf(userId))
                .singleResult();

        if (taskList == null) {
            throw new RuntimeException("任务不存在：" + auditTaskDTO.getId());
        }

        // 5.组装参数 -->is Pass or Not 是否通过
        boolean isPass = auditTaskDTO.getAuditStatus().equals(BusCarPackageAudit.STATUS_PASS);

        // 拼接审批信息字符串(Info)
        StringBuffer stringBuffer = new StringBuffer();
        // 审批人身份信息
        SysUser user = sysUserMapper.selectUserById(userId);
        String userNickName = user.getNickName();
        // 审批信息
        stringBuffer.append("审核人：").append(userNickName).append("；");
        stringBuffer.append("审核结果：[").append(isPass ? "通过" : "拒绝").append("]；");
        stringBuffer.append("审核意见：").append(auditTaskDTO.getInfo() != null ? auditTaskDTO.getInfo() : "").append("");

        // 6.添加审批信息
        taskService.addComment(taskList.getId(), audit.getInstanceId(), stringBuffer.toString());

        // 7.添加流程变量 -->根据是否通过决定下一步流程
        Map<String, Object> map = new HashMap<>();
        // 流程变量 -->是否通过
        map.put("shopOwner", isPass);
        // 流程变量 -->折扣价(用于网关判断，必须传递)

        BusServiceItem serviceItem = busServiceItemMapper.selectBusServiceItemById(audit.getServiceItemId());
        // 折扣价(用于网关判断，必须传递)
        if (serviceItem != null && serviceItem.getDiscountPrice() != null) {
            map.put("discountPrice", Double.valueOf(serviceItem.getDiscountPrice().doubleValue()));
        } else {
            map.put("discountPrice", Double.valueOf(0.0));
        }

        // 8.先设置流程实例变量，确保网关能访问
        runtimeService.setVariables(audit.getInstanceId(), map);
        // 9.执行本次任务审批(完成任务)
        taskService.complete(taskList.getId(), map);

        // 10.设置审批信息
        StringBuffer result = new StringBuffer();
        result.append(audit.getInfo() != null ? audit.getInfo() : "")
                .append("\n")
                .append(stringBuffer.toString());
        // 更新审批信息
        audit.setInfo(result.toString());
        busCarPackageAuditMapper.updateBusCarPackageAudit(audit);

        // 11.判断本次任务是否审核完成
        if (isPass) {
            // 审核通过
            // 判断是否是最后一个任务
            List<Task> list = taskService.createTaskQuery()
                    .processInstanceId(audit.getInstanceId())
                    .list();
            if (list.isEmpty()) {
                // 没有后续任务 -->套餐审核和服务项更新状态 -->审核通过
                busCarPackageAuditMapper.changeAuditStatus(audit.getId(), BusCarPackageAudit.STATUS_PASS);
                busServiceItemMapper.changeAuditStatus(audit.getServiceItemId(), BusServiceItem.AUDITSTATUS_APPROVED);
            }
        } else {
            // 审核不通过 -->  1.套餐审核更新状态 -->审核拒绝 2.服务项更新状态 -->初始化
            busCarPackageAuditMapper.changeAuditStatus(audit.getId(), BusCarPackageAudit.STATUS_REJECT);
            busServiceItemMapper.changeAuditStatus(audit.getServiceItemId(), BusServiceItem.AUDITSTATUS_INIT);
        }

        return AjaxResult.success("审批完成!");
    }

    /**
     * 查询已完成任务列表
     *
     * @param busCarPackageAudit 套餐审核
     * @return 已完成任务列表
     */
    @Override
    public List<BusCarPackageAudit> doneTaskList(BusCarPackageAudit busCarPackageAudit) {

        // 1.查询审批人
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectUserById(userId);
        String userNickName = user.getNickName();

        // 2.查询该审批人已完成任务列表
        List<BusCarPackageAudit> list = busCarPackageAuditMapper.selectBusCarPackageAuditListByNickName(userNickName);

        return list;
    }

    /**
     * 查询已完成任务列表
     *
     * @param instanceId 实例id
     * @return 已完成任务列表
     */
    @Override
    public List<HistoryVO> historyTaskList(Long instanceId) {

        // 1.参数合理化校验
        if (instanceId == null) {
            throw new RuntimeException("参数错误：实例id不能为空");
        }

        // 2.根据实例id查询历史任务列表
        List<HistoricTaskInstance> list = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(instanceId.toString())
                .list();

        // 3.判断list是否为空
        if (list == null || list.size() == 0) {
            return Collections.emptyList();
        }

        // 4.封装数据 -->historyVO传递给 前端展示
        List<HistoryVO> historyVOList = new ArrayList<>();
        for (HistoricTaskInstance task : list) {
            String taskName = task.getName();
            Date startTime = task.getStartTime();
            Date endTime = task.getEndTime();
            Long durationInMillis = task.getDurationInMillis();
            // 获取审批信息
            List<Comment> taskComments = taskService.getTaskComments(task.getId());
            // 判断taskComments是否为空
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
















