package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusStatementItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 结算单明细Mapper接口
 * 
 * @author vehiclecove
 * @date 2026-07-17
 */
@Mapper
public interface BusStatementItemMapper 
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
     * 删除结算单明细
     * 
     * @param id 结算单明细主键
     * @return 结果
     */
    public int deleteBusStatementItemById(Long id);

    /**
     * 批量插入结算单明细
     * @param items 结算单明细列表
     */
    void batchInsertStatementItem(List<BusStatementItem> items);

    /**
     * 根据结算单ID删除所有明细
     * @param statementId 结算单ID
     */
    void deleteStatementItemByStatementId(Long statementId);

    /**
     * 支付
     * @param statusPaid 状态
     * @param statementId 结算单Id
     * @return 结果
     */
    int transStatusToPaid(@Param("STATUS_PAID") Integer STATUS_PAID, @Param("statementId") Long statementId);
}
