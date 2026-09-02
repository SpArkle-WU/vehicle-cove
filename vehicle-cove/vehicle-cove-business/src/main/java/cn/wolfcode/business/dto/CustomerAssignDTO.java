package cn.wolfcode.business.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CustomerAssignDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 客户ID */
    private Long customerId;

    /** 销售人员ID */
    private Long salesmanId;
}