package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusServiceItem;
import cn.wolfcode.business.mapper.BusServiceItemMapper;
import cn.wolfcode.business.service.IBusServiceItemService;
import cn.wolfcode.business.vo.AuditInfoVO;
import cn.wolfcode.business.dto.AuditDTO;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务项Controller
 *
 * @author wolfcode
 * @date 2026-07-15
 */
@RestController
@RequestMapping("/business/serviceItem")
public class BusServiceItemController extends BaseController {
    @Autowired
    private IBusServiceItemService busServiceItemService;
    @Autowired
    private BusServiceItemMapper busServiceItemMapper;

    /**
     * 查询服务项列表
     * @param busServiceItem 查询对象
     * @return 列表
     */
    @GetMapping("/list")
    public TableDataInfo list(BusServiceItem busServiceItem) {
        startPage();
        List<BusServiceItem> list = busServiceItemService.selectBusServiceItemList(busServiceItem);
        return getDataTable(list);
    }

    /**
     * 获取服务项详细信息
     * @param id id
     * @return 服务项对象
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return success(busServiceItemService.selectBusServiceItemById(id));
    }

    /**
     * 新增服务项
     * @param busServiceItem 服务项对象
     * @return 结果
     */
    @PostMapping
    public AjaxResult add(@RequestBody BusServiceItem busServiceItem) {
        return toAjax(busServiceItemService.insertBusServiceItem(busServiceItem));
    }

    /**
     * 修改服务项
     * @param busServiceItem 服务项对象
     * @return 结果
     */
    @PutMapping
    public AjaxResult edit(@RequestBody BusServiceItem busServiceItem) {
        return toAjax(busServiceItemService.updateBusServiceItem(busServiceItem));
    }

    /**
     * 删除服务项
     * @param id id
     * @return 结果
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busServiceItemService.deleteBusServiceItemById(id));
    }


    /**
     * 上架功能
     * @param id id
     * @return 结果
     */
    @PatchMapping(value = "/{id}", headers = ("cmd=saleOn"))
    public AjaxResult saleOn(@PathVariable Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busServiceItemService.saleOn(id));
    }

    /**
     * 下架功能
     * @param id id
     * @return 结果
     */
    @PatchMapping(value = "/{id}", headers = ("cmd=saleOff"))
    public AjaxResult saleOff(@PathVariable Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return toAjax(busServiceItemService.saleOff(id));
    }

    /**
     * 将已上架服务项加载到结算明细表的服务项部分
     * @param busServiceItem 服务项对象
     * @return 结果
     */
    @GetMapping("/list/notpage")
    public AjaxResult listToStatementItem(BusServiceItem busServiceItem) {

        List<BusServiceItem> list = busServiceItemService.selectBusServiceItemListToStatementItem(busServiceItem);
        return AjaxResult.success(list);
    }

    /**
     * 获取审核信息
     * @param id  服务项id
     * @return 结果
     */
    @GetMapping("/auditInfo/{id}")
    public AjaxResult getAuditInfo(@PathVariable Long id ) {

         AuditInfoVO auditInfoVO = busServiceItemService.getAuditInfo(id);
         return AjaxResult.success(auditInfoVO);
    }

    /**
     * 提交审核
     * @param auditDTO 前端传递的参数
     * @return 结果
     */
    @PostMapping("/submitAudit")
    public AjaxResult submitAudit(@RequestBody AuditDTO auditDTO) {

        return toAjax(busServiceItemService.submitAudit(auditDTO));
    }

}
