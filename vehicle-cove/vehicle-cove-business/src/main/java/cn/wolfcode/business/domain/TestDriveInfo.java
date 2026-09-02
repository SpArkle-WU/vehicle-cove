package cn.wolfcode.business.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@TableName("test_drive_info")

// 直接实现Serializable接口 -->使用mp时 继承baseEnttiy 若依框架会添加默认字段,导致与数据库字段不统一,mp自动生成SQL时会报错
public class TestDriveInfo implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("customer_name")
    private String customerName;

    @TableField("customer_contact")
    private String customerContact;

    @TableField("appointment_model")
    private Integer appointmentModel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("appointment_date")
    private Date appointmentDate;

    @TableField("created_at")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("actual_start_time")
    private Date actualStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("actual_end_time")
    private Date actualEndTime;

    @TableField("license_plate")
    private String licensePlate;

    @TableField("customer_rating")
    private Integer customerRating;

    @TableField("customer_feedback")
    private String customerFeedback;

    // 逻辑删除字段 0 正常 1 删除
    @TableLogic(value = "0", delval = "1")
    @TableField("is_delete")
    private Integer isDelete;

    /** 请求参数 --> 接收前端传递的时间参数*/
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @TableField(exist = false)
    private Map<String, Object> params = new HashMap<>();
}
