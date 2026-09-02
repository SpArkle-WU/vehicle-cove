package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusStatement;
import cn.wolfcode.business.service.IBusStatementService;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 结算单Controller
 *
 * @author wolfcode
 * @date 2026-07-16
 */
@RestController
@RequestMapping("/business/statement")
public class BusStatementController extends BaseController {
    @Autowired
    private IBusStatementService busStatementService;

    /**
     * 查询结算单列表
     */
    @GetMapping("/list")
    public TableDataInfo list(BusStatement busStatement) {
        startPage();
        List<BusStatement> list = busStatementService.selectBusStatementList(busStatement);
        return getDataTable(list);
    }

    /**
     * 获取结算单详细信息
     */
    @GetMapping(value = "/{id}", headers = ("cmd=get"))
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return success(busStatementService.selectBusStatementById(id));
    }

    /**
     * 新增结算单
     */
    @PostMapping
    public AjaxResult add(@RequestBody BusStatement busStatement) {
        return toAjax(busStatementService.insertBusStatement(busStatement));
    }

    /**
     * 修改结算单
     */
    @PutMapping
    public AjaxResult edit(@RequestBody BusStatement busStatement) {
        return toAjax(busStatementService.updateBusStatement(busStatement));
    }

    /**
     * 软删除结算单
     */
    @PatchMapping(value = "/{id}", headers = ("cmd=update"))
    public AjaxResult remove(@PathVariable Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busStatementService.deleteBusStatementById(id));
    }

    /**
     * 用户状态恢复
     */
    @PatchMapping(value = "/{id}", headers = ("cmd=reset"))
    public AjaxResult reset(@PathVariable Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busStatementService.resetCustomerStatusById(id));
    }

    /**
     * 根据预约单ID查找或生成结算单
     */
    @GetMapping("/getOrCreateByAppointment/{appointmentId}")
    public AjaxResult getOrCreateByAppointment(@PathVariable Long appointmentId) {
        if (appointmentId == null) {
            throw new RuntimeException("非法参数");
        }
        return success(busStatementService.getOrCreateStatementByAppointmentId(appointmentId));
    }
}
