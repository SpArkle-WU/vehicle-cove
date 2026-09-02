package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusServiceItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
/**
 * 服务项Mapper接口
 * 
 * @author wolfcode
 * @date 2026-07-15
 */
public interface BusServiceItemMapper 
{
    /**
     * 查询服务项
     * 
     * @param id 服务项主键
     * @return 服务项
     */
    public BusServiceItem selectBusServiceItemById(Long id);

    /**
     * 查询服务项列表
     * 
     * @param busServiceItem 服务项
     * @return 服务项集合
     */
    public List<BusServiceItem> selectBusServiceItemList(BusServiceItem busServiceItem);

    /**
     * 新增服务项
     * 
     * @param busServiceItem 服务项
     * @return 结果
     */
    public int insertBusServiceItem(BusServiceItem busServiceItem);

    /**
     * 修改服务项
     * 
     * @param busServiceItem 服务项
     * @return 结果
     */
    public int updateBusServiceItem(BusServiceItem busServiceItem);

    /**
     * 删除服务项
     * 
     * @param id 服务项主键
     * @return 结果
     */
    public int deleteBusServiceItemById(@Param("id") Long id);

    /**
     * 上架功能
     * @param statusSaleOn 状态
     * @param id id
     * @return 结果
     */
    int saleOnServiceItemById(@Param("statusSaleOn") Integer statusSaleOn, @Param("id") Long id);

    /**
     * 下架功能
     * @param statusSaleOff 状态
     * @param id id
     * @return 结果
     */
    int saleOffServiceItemById(@Param("statusSaleOff") Integer statusSaleOff, @Param("id") Long id);

    /**
     * // 将已上架服务项加载到结算明细表的服务项部分
     * @param busServiceItem 已上架服务项
     * @return 结果
     */
    List<BusServiceItem> selectBusServiceItemListToStatementItem(@Param("busServiceItem") BusServiceItem busServiceItem, @Param("saleStatus") Integer saleStatus);

    /**
     * 撤销成功更新服务项状态到初始化
     * @param serviceItemId 服务项Id
     * @param auditStatusInit 初始化状态
     */
    void changeAuditStatus(@Param("serviceItemId") Long serviceItemId, @Param("auditStatusInit") Integer auditStatusInit);

}
