package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusAppointment;

import java.util.List;

public interface IBusAppointmentService {

    /**
     * 查询列表
     *
     * @return 结果
     */
    List<BusAppointment> selectAll(BusAppointment busAppointment);

    /**
     * 根据id查找
     *
     * @param id Id
     * @return 结果
     */
    BusAppointment selectAppointmentById(Long id);

    /**
     * 新增
     *
     * @param busAppointment 对象
     * @return 结果
     */
    int insertAppointment(BusAppointment busAppointment);

    /**
     * 修改
     *
     * @param busAppointment 对象
     * @return 结果
     */
    int updateAppointment(BusAppointment busAppointment);

    /**
     * 删除单个
     *
     * @param id Id
     * @return 结果
     */
    int deleteAppointmentById(Long id);

    /**
     * 到店功能
     *
     * @param id 具体到店用户id
     * @return 结果
     */
    int arrival(Long id);

    /**
     * 取消功能
     *
     * @param id id
     * @return 结果
     */
    int cancelAppointment(Long id);
}
