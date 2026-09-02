package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusStatementItem;
import cn.wolfcode.business.vo.StatementItemVO;

import java.util.List;

/**
 * 结算单明细Service接口
 * 
 * @author vehiclecove
 * @date 2026-07-17
 */
public interface IBusStatementItemService 
{
    /**
     * 查询结算单明细
     * 
     * @param id 结算单明细主键
     * @return 结算单明细
     */
    public BusStatementItem selectBusStatementItemById(Long id);

    /**
     * 查询结算单明细列表
     * 
     * @param busStatementItem 结算单明细
     * @return 结算单明细集合
     */
    public List<BusStatementItem> selectBusStatementItemList(BusStatementItem busStatementItem);

    /**
     * 新增结算单明细
     * 
     * @param busStatementItem 结算单明细
     * @return 结果
     */
    public int insertBusStatementItem(BusStatementItem busStatementItem);

    /**
     * 修改结算单明细
     * 
     * @param busStatementItem 结算单明细
     * @return 结果
     */
    public int updateBusStatementItem(BusStatementItem busStatementItem);

    /**
     * 删除结算单明细信息
     * 
     * @param id 结算单明细主键
     * @return 结果
     */
    public int deleteBusStatementItemById(Long id);

    /**
     * 结算单明细列表保存功能
     * @param statementItemVos vo
     * @return 结果
     */
    int addStatementItemByStatementId(StatementItemVO statementItemVos);

    /**
     * 支付功能（先保存明细再支付）
     * @param statementItemVos 结算单明细数据
     * @return 结果
     */
    int payStatementItemByStatementId(StatementItemVO statementItemVos);
}
