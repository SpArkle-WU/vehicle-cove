package cn.wolfcode.business.domain;

import cn.wolfcode.common.annotation.Excel;
import cn.wolfcode.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 套餐审核对象 bus_car_package_audit
 * 
 * @author wolfcode
 * @date 2026-07-21
 */
@Getter
@Setter
public class BusCarPackageAudit extends BaseEntity
{

    private static final long serialVersionUID = 1L;

    public static final Integer FLOW_AUDIT_TYPE = 0;//服务套餐审核状态
    public static final Long STATUS_IN_PROGRESS = 0L;//审核中
    public static final Long STATUS_REJECT = 1L;//审核拒绝
    public static final Long STATUS_PASS = 2L;//审核通过
    public static final Long STATUS_CANCEL = 3L;//审核撤销

    /** 主键 */
    private Long id;

    /** 服务单项id */
    @Excel(name = "服务单项id")
    private Long serviceItemId;

    /** 服务项名称 */
    @Excel(name = "服务项名称")
    private String serviceItemName;

    /** 服务单项备注 */
    @Excel(name = "服务单项备注")
    private String serviceItemInfo;

    /** 服务单项审核价格 */
    @Excel(name = "服务单项审核价格")
    private BigDecimal serviceItemPrice;

    /** 流程实例id */
    @Excel(name = "流程实例id")
    private String instanceId;

    /** 创建者 */
    @Excel(name = "创建者")
    private String creatorId;

    /** 备注 */
    @Excel(name = "备注")
    private String info;

    /** 状态【审核中0/审核拒绝1/审核通过2/审核撤销3】 */
    @Excel(name = "状态【审核中0/审核拒绝1/审核通过2/审核撤销3】")
    private Long status;

}
