package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusStatement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
/**
 * 结算单Mapper接口
 *
 * @author wolfcode
 * @date 2026-07-16
 */
public interface BusStatementMapper {
    /**
     * 查询结算单
     *
     * @param id 结算单主键
     * @return 结算单
     */
    public BusStatement selectBusStatementById(Long id);

    /**
     * 查询结算单列表
     *
     * @param busStatement 结算单
     * @return 结算单集合
     */
    public List<BusStatement> selectBusStatementList(BusStatement busStatement);

    /**
     * 新增结算单
     *
     * @param busStatement 结算单
     * @return 结果
     */
    public int insertBusStatement(BusStatement busStatement);

    /**
     * 修改结算单
     *
     * @param busStatement 结算单
     * @return 结果
     */
    public int updateBusStatement(BusStatement busStatement);

    /**
     * 软删除
     *
     * @param isDelete 状态
     * @param id id
     * @return 结果
     */
    int deleteBusStatementById(@Param("isDelete") Integer isDelete, @Param("id") Long id);


    /**
     * 恢复用户状态
     *
     * @param isNotDelete 有效
     * @param id id
     * @return 结果
     */
    int resetCustomerStatusById(@Param("isNotDelete") Integer isNotDelete, @Param("id") Long id);

    /**
     * 根据预约单ID查找结算单
     *
     * @param appointmentId 预约单ID
     * @return 结算单
     */
    BusStatement selectBusStatementByAppointmentId(@Param("appointmentId") Long appointmentId);

    /**
     * 恢复结算单类型为消费中
     * @param statusConsume 状态 消费中
     * @param id 结算单Id
     */
    void resetBusStatementStatusById(@Param("statusConsume") Integer statusConsume, @Param("id") Long id);
}
