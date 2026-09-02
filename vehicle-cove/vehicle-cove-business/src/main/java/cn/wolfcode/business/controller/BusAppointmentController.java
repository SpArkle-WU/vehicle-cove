package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusAppointment;
import cn.wolfcode.business.service.IBusAppointmentService;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/business/appointment")
public class BusAppointmentController extends BaseController {

    @Autowired
    private IBusAppointmentService busAppointmentService;

    /*
    查询列表
     */
    @GetMapping("/list")
    public TableDataInfo list(BusAppointment busAppointment) {

        startPage();
        List<BusAppointment> list = busAppointmentService.selectAll(busAppointment);
        return getDataTable(list);
    }

    /*
    根据id查询
     */
    @GetMapping("/{id}")
    public AjaxResult select(@PathVariable Long id) {

        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return success(busAppointmentService.selectAppointmentById(id));
    }

    /*
    新增
     */
    @PostMapping
    public AjaxResult add(@RequestBody BusAppointment busAppointment) {

        return toAjax(busAppointmentService.insertAppointment(busAppointment));
    }

    /*
    修改
     */
    @PutMapping
    public AjaxResult edit(@RequestBody BusAppointment busAppointment) {

        return toAjax(busAppointmentService.updateAppointment(busAppointment));
    }

    /*
    单个删除
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {

        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busAppointmentService.deleteAppointmentById(id));
    }


    /**
     * 到店功能
     *
     * @param id 具体到店用户id
     * @return 结果
     */
    @PatchMapping(value = "/{id}", headers = "cmd=arrival")
    public AjaxResult arrival(@PathVariable Long id) {

        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busAppointmentService.arrival(id));
    }

    /**
     * 取消功能
     * @param id Id
     * @return 结果
     */
    @PatchMapping(value = "/{id}", headers = "cmd=cancel")
    public AjaxResult cancelAppointment(@PathVariable Long id) {

        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busAppointmentService.cancelAppointment(id));
    }

}
