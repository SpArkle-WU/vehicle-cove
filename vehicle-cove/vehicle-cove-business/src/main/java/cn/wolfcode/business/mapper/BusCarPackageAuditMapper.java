package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusCarPackageAudit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
/**
 * 套餐审核Mapper接口
 * 
 * @author wolfcode
 * @date 2026-07-21
 */
public interface BusCarPackageAuditMapper 
{
    /**
     * 查询套餐审核
     * 
     * @param id 套餐审核主键
     * @return 套餐审核
     */
    public BusCarPackageAudit selectBusCarPackageAuditById(Long id);

    /**
     * 查询套餐审核列表
     * 
     * @param busCarPackageAudit 套餐审核
     * @return 套餐审核集合
     */
    public List<BusCarPackageAudit> selectBusCarPackageAuditList(BusCarPackageAudit busCarPackageAudit);

    /**
     * 新增套餐审核
     * 
     * @param busCarPackageAudit 套餐审核
     * @return 结果
     */
    public int insertBusCarPackageAudit(BusCarPackageAudit busCarPackageAudit);

    /**
     * 修改套餐审核
     * 
     * @param busCarPackageAudit 套餐审核
     * @return 结果
     */
    public int updateBusCarPackageAudit(BusCarPackageAudit busCarPackageAudit);

    /**
     * 删除套餐审核
     * 
     * @param id 套餐审核主键
     * @return 结果
     */
    public int deleteBusCarPackageAuditById(Long id);

    /**
     * 批量删除套餐审核
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBusCarPackageAuditByIds(Long[] ids);

    /**
     * 修改套餐审核状态
     *
     * @param busId businessKey
     * @param statusCancel 状态
     */
    void changeAuditStatus(@Param("busId") Long busId, @Param("statusCancel") Long statusCancel);

    /**
     * 根据用户昵称查询套餐审核列表
     *
     * @param userNickName 用户昵称
     * @return 套餐审核列表
     */
    List<BusCarPackageAudit> selectBusCarPackageAuditListByNickName(String userNickName);
}
