package cn.wolfcode.business.vo;

import cn.wolfcode.business.domain.BusServiceItem;
import cn.wolfcode.common.core.domain.entity.SysUser;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class AuditInfoVO {


     // VO 对象 -->后端向前端 传递数据,联表查询建议使用

    /**
     * 服务项
     */
    private BusServiceItem busServiceItem;
    /**
     * 店长列表
    */
     private List<SysUser> shopOwners;
    /**
     * 财务列表
     */
    private List<SysUser> finances;
    /**
     * 折扣价
     */
    private BigDecimal discountPrice;
}
    

