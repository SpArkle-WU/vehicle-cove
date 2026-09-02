package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusStatement;

import java.util.List;

/**
 * 结算单Service接口
 * 
 * @author wolfcode
 * @date 2026-07-16
 */
public interface IBusStatementService 
{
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
     * 删除结算单信息
     * 
     * @param id 结算单主键
     * @return 结果
     */
    public int deleteBusStatementById(Long id);

    /**
     * 恢复用户状态
     * @param id 结算单主键
     * @return 结果
     */
    int resetCustomerStatusById(Long id);

    /**
     * 根据预约单ID查找或生成结算单
     * @param appointmentId 预约单ID
     * @return 结算单ID
     */
    Long getOrCreateStatementByAppointmentId(Long appointmentId);
}
