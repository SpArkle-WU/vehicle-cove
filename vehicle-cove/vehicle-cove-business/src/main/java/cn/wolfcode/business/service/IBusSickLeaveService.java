package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusSickLeave;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.vo.HistoryVO;
import cn.wolfcode.common.core.domain.AjaxResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.InputStream;
import java.util.List;

public interface IBusSickLeaveService extends IService<BusSickLeave> {
    /**
     * 查询病假单列表
     * @param busSickLeave 查询对象
     * @return 病假单集合
     */
    List<BusSickLeave> selectSickLeaveList(BusSickLeave busSickLeave);

    /**
     * 发起病假单审核
     *
     * @param id 病假单id
     * @param managerUserId 部门经理用户id
     * @return 发起结果
     */
    AjaxResult submitAudit(Long id, Long managerUserId);

    /**
     * 流程图
     *
     * @param instanceId 流程实例id
     * @return 流程图
     */
    InputStream getProcessImage(String instanceId);

    /**
     * 撤销病假单审核
     *
     * @param id 病假单id
     * @return 撤销结果
     */
    AjaxResult retract(Long id);

    /**
     * 查询待办任务列表
     *
     * @param busSickLeave 病假单
     * @return 待办任务列表
     */
    List<BusSickLeave> todoTaskList(BusSickLeave busSickLeave);

    /**
     * 完成任务
     *
     * @param auditTaskDTO 审核结果
     * @return 完成结果
     */
    AjaxResult completeTask(AuditTaskDTO auditTaskDTO);

    /**
     * 查询已办任务列表
     *
     * @param busSickLeave 病假单
     * @return 已办任务列表
     */
    List<BusSickLeave> doneTaskList(BusSickLeave busSickLeave);

    /**
     * 查询历史任务列表
     *
     * @param instanceId 流程实例id
     * @return 历史任务列表
     */
    List<HistoryVO> historyTaskList(String instanceId);
}
