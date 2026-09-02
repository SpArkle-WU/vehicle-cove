package cn.wolfcode.business.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("bus_customer")
public class BusCustomer implements Serializable {

    // 客户状态常量
    public static final String STATUS_RESERVED = "0";      // 预约
    public static final String STATUS_ARRIVED = "1";       // 到店
    public static final String STATUS_SERVING = "2";       // 服务中
    public static final String STATUS_COMPLETED = "3";     // 服务完成
    public static final String STATUS_USER_CANCELLED = "4"; // 用户取消

    // 客户来源常量
    public static final String SOURCE_WEBSITE = "0";       // 网站
    public static final String SOURCE_PHONE = "1";         // 电话
    public static final String SOURCE_WALKIN = "2";        // 门店Walk-in
    public static final String SOURCE_REFERRAL = "3";      // 朋友介绍

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String customerName;
    private String phone;
    @TableField("gender")
    private String gender;
    private String carSeries;
    private String source;
    private String status;
    private Long salesmanId;
    private String salesmanName;
    private String remark;

    @TableLogic(value = "0", delval = "1")
    @TableField("is_delete")
    private String isDelete;

    // ====== 养修预约相关信息（与bus_appointment关联） ======
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("appointment_time")
    private Date appointmentTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("actual_arrival_time")
    private Date actualArrivalTime;

    @TableField("license_plate")
    private String licensePlate;
    
    @TableField("service_type")
    private Integer serviceType;

    @TableField("appointment_id")
    private Long appointmentId;

    // ====== 结算单相关信息（与bus_statement关联） ======
    @TableField("statement_id")
    private Long statementId;

    // ====== 支付状态 ======
    @TableField("pay_status")
    private Integer payStatus;  // 0=未支付, 1=已支付

    // 审计字段
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 请求参数 --> 接收前端传递的查询参数
     */
    @TableField(exist = false)
    private String searchBeginDate;

    @TableField(exist = false)
    private String searchEndDate;
}