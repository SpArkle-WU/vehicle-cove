package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusAppointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface BusAppointmentMapper {

    /**
     *  查询列表
     * @param busAppointment 对象
     * @return 结果
     */

    List<BusAppointment> selectBusAppointmentList(BusAppointment busAppointment);

    /**
     * 根据id查找
     * @param id Id
     * @return 结果
     */
    BusAppointment selectAppointmentById(Long id);

    /**
     *  新增
     * @param busAppointment 对象
     * @return 结果
     */
    int insertAppointment(BusAppointment busAppointment);

    /**
     * 修改
     * @param busAppointment 对象
     * @return 结果
     */
    int updateAppointment(BusAppointment busAppointment);

    /**
     *  删除单个
     * @param id Id
     * @return 结果
     */
    int deleteAppointment(Long id);


    /**
     * 到店功能
     * @param statusArrived 状态
     * @param id Id
     * @return 结果
     */
    int arrival(@Param("statusArrival") Integer statusArrival, @Param("id") Long id , @Param("actualArrivalTime") Date actualArrivalTime);

    /**
     *  用户取消
     * @param status 状态
     * @param id id
     * @return 结果
     */
    int cancel(@Param("statusCancel") Integer statusCancel, @Param("id") Long id);

    /**
     * 支付
     * @param statusPaid 状态
     * @param appointmentId 预约Id
     */
    int transStatusToPaid(@Param("STATUS_PAID") Integer STATUS_PAID, @Param("appointmentId") Long appointmentId);

    /**
     * 已到店 -> 已结算
     * @param statusSettled 状态
     * @param appointmentId 预约Id
     */
    int transStatusToSettled(@Param("STATUS_SETTLED") Integer STATUS_SETTLED, @Param("appointmentId") Long appointmentId);

    /**
     * 根据预约Id查找查询预约单对象
     * @param appointmentId
     * @return
     */
    BusAppointment selectBusStatementByAppointmentId(Long appointmentId);

    /**
     * 删除预约客户将已结算 --> 已到店
     * @param statusArrived
     * @param id
     */
    void transStatusToArrival(@Param("STATUS_ARRIVAL") Integer STATUS_ARRIVAL, @Param("appointmentId") Long appointmentId);
}
