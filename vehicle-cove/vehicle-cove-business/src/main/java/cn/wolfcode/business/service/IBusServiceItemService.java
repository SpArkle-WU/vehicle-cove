package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusServiceItem;
import cn.wolfcode.business.vo.AuditInfoVO;
import cn.wolfcode.business.dto.AuditDTO;

import java.util.List;

/**
 * 服务项Service接口
 *
 * @author wolfcode
 * @date 2026-07-15
 */
public interface IBusServiceItemService {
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
     * 根据id删除服务项信息
     *
     * @param id 服务项主键
     * @return 结果
     */
    public int deleteBusServiceItemById(Long id);

    /**
     * 上架功能
     *
     * @param id id
     * @return 结果
     */
    int saleOn(Long id);

    /**
     * 下架功能
     *
     * @param id id
     * @return 结果
     */
    int saleOff(Long id);

    /**
     * // 将已上架服务项加载到结算明细表的服务项部分
     * @param busServiceItem 已上架服务项
     * @return 结果
     */
    List<BusServiceItem> selectBusServiceItemListToStatementItem(BusServiceItem busServiceItem);

    /**
     * 获取审核信息
     * @param id id
     * @return 结果
     */
    AuditInfoVO getAuditInfo(Long id);

    /**
     * 提交审核
     * @param auditVO 审核信息
     * @return 提交结果
     */
    int submitAudit(AuditDTO auditVO);
}
