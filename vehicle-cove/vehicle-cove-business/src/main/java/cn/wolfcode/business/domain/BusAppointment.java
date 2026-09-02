package cn.wolfcode.business.domain;

import cn.wolfcode.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BusAppointment extends BaseEntity {

    public static final Integer STATUS_BOOKING = 0;             // 预约中
    public static final Integer STATUS_ARRIVED = 1;             // 已到店
    public static final Integer STATUS_USER_CANCELLED = 2;      // 用户取消
    public static final Integer STATUS_TIMEOUT_CANCELLED = 3;   // 超时取消
    public static final Integer STATUS_SETTLED = 4;             // 已结算
    public static final Integer STATUS_PAID = 5;                // 已支付

    private Long id;
    private String customerName;
    private String customerPhone;
    private String gender;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date appointmentTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualArrivalTime;
    private String licensePlate;
    private String carSeries;
    private Integer serviceType;
    private Date createTime;
    private String info;
    private Integer status;
}
