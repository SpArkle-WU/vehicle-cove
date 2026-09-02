package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusInspectionOrder;
import cn.wolfcode.business.dto.AuditTaskDTO;
import cn.wolfcode.business.service.IBusInspectionOrderService;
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
@RequestMapping("/business/inspectionOrder")
public class BusInspectionOrderController extends BaseController {

    @Autowired
    private IBusInspectionOrderService busInspectionOrderService;

    @GetMapping("/list")
    public TableDataInfo list(BusInspectionOrder order) {
        startPage();
        List<BusInspectionOrder> list = busInspectionOrderService.selectOrderList(order);
        return getDataTable(list);
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(busInspectionOrderService.getById(id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody BusInspectionOrder order) {
        return toAjax(busInspectionOrderService.save(order));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody BusInspectionOrder order) {
        return toAjax(busInspectionOrderService.updateById(order));
    }

    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(busInspectionOrderService.removeByIds(Arrays.asList(ids)));
    }

    @PostMapping("/submitAudit/{id}")
    public AjaxResult submitAudit(@PathVariable Long id, @RequestParam Long assigneeId) {
        return busInspectionOrderService.submitAudit(id, assigneeId);
    }

    @GetMapping("/processImage")
    public void processImage(@RequestParam String instanceId, HttpServletResponse response) throws Exception {
        try (InputStream is = busInspectionOrderService.getProcessImage(instanceId)) {
            response.setContentType("image/png");
            IOUtils.copy(is, response.getOutputStream());
            response.getOutputStream().flush();
        }
    }

    @PatchMapping("/{id}")
    public AjaxResult retract(@PathVariable Long id) {
        return busInspectionOrderService.retract(id);
    }

    @GetMapping("/todoTaskList")
    public TableDataInfo todoTaskList(BusInspectionOrder order) {
        startPage();
        List<BusInspectionOrder> list = busInspectionOrderService.todoTaskList(order);
        return getDataTable(list);
    }

    @GetMapping("/doneTaskList")
    public TableDataInfo doneTaskList(BusInspectionOrder order) {
        startPage();
        List<BusInspectionOrder> list = busInspectionOrderService.doneTaskList(order);
        return getDataTable(list);
    }

    @PatchMapping(headers = "cmd=audit")
    public AjaxResult completeTask(@RequestBody AuditTaskDTO auditTaskDTO) {
        return busInspectionOrderService.completeTask(auditTaskDTO);
    }

    @GetMapping("/historyTaskList")
    public AjaxResult historyTaskList(@RequestParam String instanceId) {
        List<HistoryVO> list = busInspectionOrderService.historyTaskList(instanceId);
        if (list.isEmpty()) return AjaxResult.warn("无审批历史");
        return AjaxResult.success(list);
    }
}
