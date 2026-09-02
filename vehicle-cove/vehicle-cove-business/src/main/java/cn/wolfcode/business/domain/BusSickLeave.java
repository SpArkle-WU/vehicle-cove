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
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 病假单实体 类
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("bus_sick_leave")
public class BusSickLeave implements Serializable {


    private static final long serialVersionUID = 1L;

    // 状态常量
    public static final Integer STATUS_INIT = 0;      // 初始化
    public static final Integer STATUS_IN_PROGRESS = 1; // 审核中
    public static final Integer STATUS_PASS = 2;     // 审核通过
    public static final Integer STATUS_REJECT = 3;   // 审核拒绝
    public static final Integer STATUS_CANCEL = 4;   // 审核撤销
    public static final Integer STATUS_NO_AUDIT = 5; // 无需审核


    public static final Integer is_Not_Delete = 0; // 未删除
    public static final Integer is_Delete = 1; // 已删除

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("user_name")
    private String userName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField("start_date")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField("end_date")
    private Date endDate;

    @TableField("days")
    private Integer days;

    @TableField("reason")
    private String reason;

    // 审批状态
    @TableField("status")
    private Integer status;

    // 逻辑删除字段 0 未删除 1 已删除
    @TableLogic (value = "0", delval = "1")
    @TableField("is_delete")
    private Integer isDelete;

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

    /**
     * 请求参数 --> 接收前端传递的时间参数
     */
    @TableField(exist = false)
    private Map<String, Object> params = new HashMap<>();

    /**
     * 高级查询：搜索开始日期（用于按请假日期范围搜索）
     */
    @TableField(exist = false)
    private String searchBeginDate;

    /**
     * 高级查询：搜索结束日期（用于按请假日期范围搜索）
     */
    @TableField(exist = false)
    private String searchEndDate;

    /**
     * 流程实例ID（用于前端查看流程进度和历史审批）
     */
    @TableField(exist = false)
    private String instanceId;
}
