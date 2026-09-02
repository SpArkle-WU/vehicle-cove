package cn.wolfcode.business.controller;

import cn.wolfcode.business.domain.BusStatementItem;
import cn.wolfcode.business.service.IBusStatementItemService;
import cn.wolfcode.business.vo.StatementItemVO;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 结算单明细Controller
 *
 * @author vehiclecove
 * @date 2026-07-17
 */
@RestController
@RequestMapping("/business/StatementItem")
public class BusStatementItemController extends BaseController {
    @Autowired
    private IBusStatementItemService busStatementItemService;

    /**
     * 查询结算单明细列表
     */
    @GetMapping("/list")
    public AjaxResult list(BusStatementItem busStatementItem) {
        // 不要分页
        List<BusStatementItem> list = busStatementItemService.selectBusStatementItemList(busStatementItem);
        return AjaxResult.success(list);
    }

    /**
     * 获取结算单明细详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(busStatementItemService.selectBusStatementItemById(id));
    }

    /**
     * 新增结算单明细
     */
    @PostMapping
    public AjaxResult add(@RequestBody BusStatementItem busStatementItem) {
        return toAjax(busStatementItemService.insertBusStatementItem(busStatementItem));
    }

    /**
     * 修改结算单明细
     */

    @PutMapping
    public AjaxResult edit(@RequestBody BusStatementItem busStatementItem) {
        return toAjax(busStatementItemService.updateBusStatementItem(busStatementItem));
    }

    /**
     * 删除结算单明细
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        return toAjax(busStatementItemService.deleteBusStatementItemById(id));
    }

    /**
     * 结算单明细列表保存功能
     *
     * @param statementItemVos vo
     * @return 结果
     */
    @PostMapping("/batch")
    public AjaxResult addStatementItem(@RequestBody StatementItemVO statementItemVos) {

        return toAjax(busStatementItemService.addStatementItemByStatementId(statementItemVos));

    }

    /**
     * 支付功能（先保存明细再支付）
     * @param statementItemVos 结算单明细数据
     * @return 结果
     */
    @PostMapping("/pay")
    public AjaxResult payStatementItem(@RequestBody StatementItemVO statementItemVos){

        return toAjax(busStatementItemService.payStatementItemByStatementId(statementItemVos));
    }

}
