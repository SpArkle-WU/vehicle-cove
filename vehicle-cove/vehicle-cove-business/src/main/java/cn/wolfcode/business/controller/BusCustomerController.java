package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusCustomer;
import cn.wolfcode.business.dto.CustomerAssignDTO;
import cn.wolfcode.business.service.IBusCustomerService;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/business/customerManager")
public class BusCustomerController extends BaseController {

    @Autowired
    private IBusCustomerService busCustomerService;

    /**
     * 查询客户列表
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:list')")
    @GetMapping("/list")
    public TableDataInfo list(BusCustomer busCustomer) {
        startPage();
        List<BusCustomer> list = busCustomerService.selectCustomerList(busCustomer);
        return getDataTable(list);
    }

    /**
     * 获取客户详情
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(busCustomerService.getById(id));
    }

    /**
     * 新增客户
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:add')")
    @PostMapping
    public AjaxResult add(@RequestBody BusCustomer busCustomer) {
        return toAjax(busCustomerService.save(busCustomer));
    }

    /**
     * 修改客户
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody BusCustomer busCustomer) {
        return toAjax(busCustomerService.updateById(busCustomer));
    }

    /**
     * 删除客户（只有预约中状态才能删除）
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(busCustomerService.deleteCustomers(ids));
    }

    /**
     * 调整销售人员
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:assign')")
    @PutMapping("/assign")
    public AjaxResult assignSalesman(@RequestBody CustomerAssignDTO dto) {

        return success(busCustomerService.assignSalesman(dto));
    }

    /**
     * 更新客户状态
     */
    @PreAuthorize("@ss.hasPermi('business:customerManager:edit')")
    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestParam Long id, @RequestParam String status) {

        return success(busCustomerService.updateStatus(id, status));
    }

    /**
     * 查询当前用户可分配的销售人员列表（店长只看本店，管理员看全部）
     * 所有能查看客户的用户都能查询销售人员列表
     */
    @PreAuthorize("@ss.hasPermi('business:customer:list')")
    @GetMapping("/salesman/list")
    public AjaxResult listSalesman() {
        return success(busCustomerService.listAssignableSalesmen());
    }
}