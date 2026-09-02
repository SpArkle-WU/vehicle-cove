package cn.wolfcode.business.domain;

import cn.wolfcode.common.annotation.Excel;
import cn.wolfcode.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 结算单明细对象 bus_statement_item
 * 
 * @author vehiclecove
 * @date 2026-07-17
 */

@Getter
@Setter
public class BusStatementItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 结算单ID */
    private Long statementId;

    /** 服务项明细ID */
    private Long itemId;

    /** 服务项明细名称 */
    @Excel(name = "服务项明细名称")
    private String itemName;

    /** 服务项价格 */
    @Excel(name = "服务项价格")
    private BigDecimal itemPrice;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private BigDecimal itemQuantity;

}
