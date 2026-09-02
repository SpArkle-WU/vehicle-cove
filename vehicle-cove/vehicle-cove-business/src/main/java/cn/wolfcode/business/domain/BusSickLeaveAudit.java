package cn.wolfcode.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("bus_sick_leave_audit")
public class BusSickLeaveAudit implements Serializable {

    private static final long serialVersionUID = 1L;
    // 流程类型常量
    public static final Integer FLOW_AUDIT_TYPE = 2;     // 病假单审核流程类型

    // 状态常量
        public static final Integer STATUS_INIT = 0;      // 初始化
        public static final Integer STATUS_IN_PROGRESS = 1; // 审核中
        public static final Integer STATUS_PASS = 2;     // 审核通过
        public static final Integer STATUS_REJECT = 3;   // 审核拒绝
        public static final Integer STATUS_CANCEL = 4;   // 审核撤销
        public static final Integer STATUS_NO_AUDIT = 5; // 无需审核


    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("sick_leave_id")
    private Long sickLeaveId;

    @TableField("sick_leave_no")
    private String sickLeaveNo;

    @TableField("instance_id")
    private String instanceId;

    @TableField("status")
    private Integer status;

    @TableField("create_by")
    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private Date createTime;

    @TableField("update_by")
    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("update_time")
    private Date updateTime;

    @TableField("remark")
    private String remark;
}
