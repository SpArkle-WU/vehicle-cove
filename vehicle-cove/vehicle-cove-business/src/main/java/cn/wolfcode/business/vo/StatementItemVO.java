package cn.wolfcode.business.vo;

import cn.wolfcode.business.domain.BusStatementItem;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatementItemVO {

    /**
     * 结算单ID
     */
    private Long statementId;

    /**
     * 总优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 结算单明细列表
     */
    private List<BusStatementItem> items;
}
