package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusCarPackageAudit;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.vo.HistoryVO;
import cn.wolfcode.common.core.domain.AjaxResult;

import java.io.InputStream;
import java.util.List;

/**
 * 套餐审核Service接口
 * 
 * @author wolfcode
 * @date 2026-07-21
 */
public interface IBusCarPackageAuditService 
{
    /**
     * 查询套餐审核
     * 
     * @param id 套餐审核主键
     * @return 套餐审核
     */
    public BusCarPackageAudit selectBusCarPackageAuditById(Long id);

    /**
     * 查询套餐审核列表
     * 
     * @param busCarPackageAudit 套餐审核
     * @return 套餐审核集合
     */
    public List<BusCarPackageAudit> selectBusCarPackageAuditList(BusCarPackageAudit busCarPackageAudit);

    /**
     * 新增套餐审核
     * 
     * @param busCarPackageAudit 套餐审核
     * @return 结果
     */
    public int insertBusCarPackageAudit(BusCarPackageAudit busCarPackageAudit);

    /**
     * 修改套餐审核
     * 
     * @param busCarPackageAudit 套餐审核
     * @return 结果
     */
    public int updateBusCarPackageAudit(BusCarPackageAudit busCarPackageAudit);

    /**
     * 批量删除套餐审核
     * 
     * @param ids 需要删除的套餐审核主键集合
     * @return 结果
     */
    public int deleteBusCarPackageAuditByIds(Long[] ids);

    /**
     * 删除套餐审核信息
     * 
     * @param id 套餐审核主键
     * @return 结果
     */
    public int deleteBusCarPackageAuditById(Long id);

    /**
     * 流程图
     * @param instanceId 流程实例id
     * @return 流程图
     */
    InputStream getProcessImage(String instanceId);

    /**
     * 撤回套餐审核
     * @param id 套餐审核id
     * @return 撤回结果
     */
    AjaxResult retract(Long id);

    /**
     * 查询待办任务列表
     * @param busCarPackageAudit 套餐审核
     * @return 待办任务列表
     */
    List<BusCarPackageAudit> todoTaskList(BusCarPackageAudit busCarPackageAudit);

    /**
     * 完成任务
     * @param auditTaskDTO 审核结果
     * @return 完成结果
     */
    AjaxResult completeTask(AuditTaskDTO auditTaskDTO);

    /**
     * 查询已完成任务列表
     * @param busCarPackageAudit 套餐审核
     * @return 已完成任务列表
     */
    List<BusCarPackageAudit> doneTaskList(BusCarPackageAudit busCarPackageAudit);

    /**
     * 查询历史任务列表
     * @param id 套餐审核id
     * @return 历史任务列表
     */
    List<HistoryVO> historyTaskList(Long instanceId);

}
