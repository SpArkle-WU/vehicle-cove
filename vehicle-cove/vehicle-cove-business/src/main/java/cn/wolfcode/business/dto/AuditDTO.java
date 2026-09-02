package cn.wolfcode.business.dto;

import lombok.Data;

@Data
public class AuditDTO {

    // DTO 对象,前端封装对象向后端传输

    /**
     * 服务项id
     */
    private Long serviceItemId;
    /**
     * 店长id
     */
    private Long shopOwnerId;
    /**
     * 财务id
     */
    private Long financeId;
    /**
     * 审核结果
     */
    private String info;

}
