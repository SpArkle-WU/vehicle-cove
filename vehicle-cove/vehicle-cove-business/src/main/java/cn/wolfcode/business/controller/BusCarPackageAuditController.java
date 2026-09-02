package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusCarPackageAudit;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.service.IBusCarPackageAuditService;
import cn.wolfcode.business.vo.HistoryVO;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.List;

/**
 * 套餐审核Controller
 *
 * @author wolfcode
 * @date 2026-07-21
 */
@RestController
@RequestMapping("/business/carPackageAudit")
public class BusCarPackageAuditController extends BaseController {
    @Autowired
    private IBusCarPackageAuditService busCarPackageAuditService;

    /**
     * 查询套餐审核列表
     * @Audit 查询对象
     * @return 查询结果
     */
    @GetMapping("/list")
    public TableDataInfo list(BusCarPackageAudit busCarPackageAudit) {
        startPage();
        List<BusCarPackageAudit> list = busCarPackageAuditService.selectBusCarPackageAuditList(busCarPackageAudit);
        return getDataTable(list);
    }


    /**
     * 查询套餐审核详细信息
     * @param id 套餐审核id
     * @return 套餐审核详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(busCarPackageAuditService.selectBusCarPackageAuditById(id));
    }

    /**
     * 新增套餐审核
     * @param busCarPackageAudit 新增对象
     * @return 新增结果
     */
    @PostMapping
    public AjaxResult add(@RequestBody BusCarPackageAudit busCarPackageAudit) {
        return toAjax(busCarPackageAuditService.insertBusCarPackageAudit(busCarPackageAudit));
    }

    /**
     * 修改套餐审核
     * @param busCarPackageAudit 修改对象
     * @return 修改结果
     */
    @PutMapping
    public AjaxResult edit(@RequestBody BusCarPackageAudit busCarPackageAudit) {
        return toAjax(busCarPackageAuditService.updateBusCarPackageAudit(busCarPackageAudit));
    }

    /**
     * 删除套餐审核
     * @param ids 需要删除的套餐
     * @return 删除结果
     */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(busCarPackageAuditService.deleteBusCarPackageAuditByIds(ids));
    }

    /**
     * 查询流程图
     *
     * @param instanceId 流程实例id
     * @param response 响应对象
     * @throws Exception 抛出异常
     */
    @GetMapping
    public void processShow(String instanceId, HttpServletResponse response) throws Exception {

        // 获取流程图
        InputStream inputStream = busCarPackageAuditService.getProcessImage(instanceId);
        // 输出流输出
        IOUtils.copy(inputStream, response.getOutputStream());
    }

    /**
     * 撤销套餐审核
     *
     * @param id
     * @return
     */
    @PatchMapping("/{id}")
    public AjaxResult patch(@PathVariable Long id) {

        return busCarPackageAuditService.retract(id);
    }

    /**
     * 查询我的待办任务列表
     *
     * @param busCarPackageAudit 审核对象
     * @return 待办任务列表
     */
    @GetMapping("/todoTaskList")
    public TableDataInfo todoTaskList(BusCarPackageAudit busCarPackageAudit) {

        startPage();
        List<BusCarPackageAudit> list = busCarPackageAuditService.todoTaskList(busCarPackageAudit);
        return getDataTable(list);
    }

    /**
     * 发起审批(完成任务)
     *
     * @param auditTaskDTO
     * @return 审批完成状态
     */
    @PatchMapping(headers = "cmd=audit")
    public AjaxResult completeTask(@RequestBody AuditTaskDTO auditTaskDTO) {

        return busCarPackageAuditService.completeTask(auditTaskDTO);
    }

    /**
     * 查询我的已完成审批任务列表
     *
     * @param busCarPackageAudit 审批对象
     * @return 已完成审批任务列表
     */
    @GetMapping("/doneTaskList")
    public TableDataInfo doneTaskList(BusCarPackageAudit busCarPackageAudit) {

        startPage();
        List<BusCarPackageAudit> list = busCarPackageAuditService.doneTaskList(busCarPackageAudit);
        return getDataTable(list);
    }

    /**
     * 查询审批历史列表
     *
     * @param instanceId 审批任务id
     * @return 审批历史列表
     */
    @GetMapping("/historyTaskList")
    public AjaxResult historyTaskList(@RequestParam Long instanceId) {

        List<HistoryVO> list = busCarPackageAuditService.historyTaskList(instanceId);

        if (list.isEmpty()) return AjaxResult.warn("无审批历史");
        return AjaxResult.success(list);
    }
}







