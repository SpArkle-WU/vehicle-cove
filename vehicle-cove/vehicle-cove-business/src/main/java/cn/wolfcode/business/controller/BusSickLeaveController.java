package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusSickLeave;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.service.IBusSickLeaveService;
import cn.wolfcode.business.vo.HistoryVO;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;


@RestController
@RequestMapping("/business/sickLeave")

public class BusSickLeaveController extends BaseController {

    @Autowired
    private IBusSickLeaveService busSickLeaveService;

    /**
     * 查询病假单列表
     *
     * @param busSickLeave 查询对象
     * @return 列表
     */
    @GetMapping("/list")
    public TableDataInfo list(BusSickLeave busSickLeave) {

        startPage();
        List<BusSickLeave> list = busSickLeaveService.selectSickLeaveList(busSickLeave);
        return getDataTable(list);
    }

    /**
     * 查询单个病假单
     * @param id 病假单id
     * @return 病假单对象
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(busSickLeaveService.getById(id));
    }

    /**
     * 新增病假单
     * @param busSickLeave 病假单对象
     * @return 结果
     */
    @PostMapping
    public AjaxResult add(@RequestBody BusSickLeave busSickLeave) {
        return toAjax(busSickLeaveService.save(busSickLeave));
    }

    /**
     * 修改病假单
     * @param busSickLeave 病假单对象
     * @return 结果
     */
    @PutMapping
    public AjaxResult edit(@RequestBody BusSickLeave busSickLeave) {
        return toAjax(busSickLeaveService.updateById(busSickLeave));
    }

    /**
     * 删除病假单
     * @param ids 病假单id集合
     * @return 结果
     */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(busSickLeaveService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * 发起病假单审核
     *
     * @param id 病假单id
     * @param managerUserId 部门经理用户id
     * @return 发起结果
     */
    @PostMapping("/submitAudit/{id}")
    public AjaxResult submitAudit(@PathVariable("id") Long id, @RequestParam("managerUserId") Long managerUserId) {
        return busSickLeaveService.submitAudit(id, managerUserId);
    }

    /**
     * 查询流程图
     *
     * @param instanceId 流程实例id
     * @param response   响应对象
     * @throws Exception 抛出异常
     */
    @GetMapping("/processImage")
    public void processImage(@RequestParam("instanceId") String instanceId, HttpServletResponse response) throws Exception {
        // 获取流程图
        try (InputStream inputStream = busSickLeaveService.getProcessImage(instanceId)) {
            // 设置响应内容类型
            response.setContentType("image/png");
            // 输出流输出
            IOUtils.copy(inputStream, response.getOutputStream());
            response.getOutputStream().flush();
        }
    }

    /**
     * 撤销病假单审核
     *
     * @param id 病假单id
     * @return 撤销结果
     */
    @PatchMapping("/{id}")
    public AjaxResult patch(@PathVariable("id") Long id) {
        return busSickLeaveService.retract(id);
    }

    /**
     * 查询待办任务列表
     *
     * @param busSickLeave 病假单
     * @return 待办任务列表
     */
    @GetMapping("/todoTaskList")
    public TableDataInfo todoTaskList(BusSickLeave busSickLeave) {

        startPage();
        List<BusSickLeave> list = busSickLeaveService.todoTaskList(busSickLeave);
        return getDataTable(list);
    }

    /**
     * 发起审批(完成任务)
     *
     * @param auditTaskDTO 审批参数
     * @return 审批完成状态
     */
    @PatchMapping(headers = "cmd=audit")
    public AjaxResult completeTask(@RequestBody AuditTaskDTO auditTaskDTO) {
        return busSickLeaveService.completeTask(auditTaskDTO);
    }

    /**
     * 查询我的已办审批任务列表
     *
     * @param busSickLeave 审批对象
     * @return 已办审批任务列表
     */
    @GetMapping("/doneTaskList")
    public TableDataInfo doneTaskList(BusSickLeave busSickLeave) {

        startPage();
        List<BusSickLeave> list = busSickLeaveService.doneTaskList(busSickLeave);
        return getDataTable(list);
    }

    /**
     * 查询审批历史列表
     *
     * @param instanceId 流程实例id
     * @return 审批历史列表
     */
    @GetMapping("/historyTaskList")
    public AjaxResult historyTaskList(@RequestParam("instanceId") String instanceId) {

        List<HistoryVO> list = busSickLeaveService.historyTaskList(instanceId);

        if (list.isEmpty()) return AjaxResult.warn("无审批历史");
        return AjaxResult.success(list);
    }
}
