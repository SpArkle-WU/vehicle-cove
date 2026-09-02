package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusBpmnInfo;
import cn.wolfcode.business.domain.BusCarPackageAudit;
import cn.wolfcode.business.domain.BusServiceItem;
import cn.wolfcode.business.dto.AuditDTO;
import cn.wolfcode.business.mapper.BusBpmnInfoMapper;
import cn.wolfcode.business.mapper.BusCarPackageAuditMapper;
import cn.wolfcode.business.mapper.BusServiceItemMapper;
import cn.wolfcode.business.service.IBusServiceItemService;
import cn.wolfcode.business.vo.AuditInfoVO;
import cn.wolfcode.common.core.domain.entity.SysUser;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.common.utils.StringUtils;
import cn.wolfcode.system.service.ISysConfigService;
import cn.wolfcode.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 服务项Service业务层处理
 *
 * @author wolfcode
 * @date 2026-07-15
 */
@Slf4j
@Service
public class BusServiceItemServiceImpl implements IBusServiceItemService {
    @Autowired
    private BusServiceItemMapper busServiceItemMapper;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private BusCarPackageAuditMapper busCarPackageAuditMapper;
    @Autowired
    private BusBpmnInfoMapper busBpmnInfoMapper;
    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private RuntimeService runtimeService;

    /**
     * 查询服务项
     *
     * @param id 服务项主键
     * @return 服务项
     */
    @Override
    public BusServiceItem selectBusServiceItemById(Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return busServiceItemMapper.selectBusServiceItemById(id);
    }

    /**
     * 查询服务项列表
     *
     * @param busServiceItem 服务项
     * @return 服务项
     */
    @Override
    public List<BusServiceItem> selectBusServiceItemList(BusServiceItem busServiceItem) {
        return busServiceItemMapper.selectBusServiceItemList(busServiceItem);
    }

    /**
     * 新增服务项
     *
     * @param busServiceItem 服务项
     * @return 结果
     */
    @Override
    public int insertBusServiceItem(BusServiceItem busServiceItem) {

        // 参数合理化验证
        // 1.对象验空
        if (busServiceItem == null) {
            throw new RuntimeException("非法参数");
        }
        // 2.属性验空
        if (StringUtils.isEmpty(busServiceItem.getName()) ||
                StringUtils.isNull(busServiceItem.getOriginalPrice()) ||
                StringUtils.isNull(busServiceItem.getDiscountPrice()) ||
                busServiceItem.getCarPackage() == null ||
                busServiceItem.getServiceCatalog() == null) {
            throw new RuntimeException("非法参数");

        }
        // 3.价格验证(原价和折扣价都要大于0 折扣价不能大于原价)
        if ((busServiceItem.getOriginalPrice().compareTo(new BigDecimal(0.00)) < 0 ||
                (busServiceItem.getDiscountPrice().compareTo(new BigDecimal(0.00)) < 0))) {

            throw new RuntimeException("原价和折扣价都要大于0");
        }
        if (busServiceItem.getDiscountPrice().compareTo(busServiceItem.getOriginalPrice()) >= 0) {
            throw new RuntimeException("折扣价不能大于原价");
        }

        // 5.参数初始值设置(创建时间、审批状态和上架状态)
        busServiceItem.setCreateTime(new Date());
        if (busServiceItem.getCarPackage().equals(BusServiceItem.CARPACKAGE_YES)) {
            busServiceItem.setAuditStatus(BusServiceItem.AUDITSTATUS_INIT);
        } else {
            busServiceItem.setAuditStatus(BusServiceItem.AUDITSTATUS_NO_REQUIRED);
        }
        return busServiceItemMapper.insertBusServiceItem(busServiceItem);
    }

    /**
     * 修改服务项
     *
     * @param busServiceItem 服务项
     * @return 结果
     */
    @Override
    public int updateBusServiceItem(BusServiceItem busServiceItem) {

        // 参数合理化验证
        // 1.对象验空
        if (busServiceItem == null) {
            throw new RuntimeException("非法参数");
        }
        // 2.属性验空
        if (StringUtils.isEmpty(busServiceItem.getName()) ||
                StringUtils.isNull(busServiceItem.getOriginalPrice()) ||
                StringUtils.isNull(busServiceItem.getDiscountPrice()) ||
                busServiceItem.getCarPackage() == null ||
                busServiceItem.getServiceCatalog() == null) {
            throw new RuntimeException("非法参数");

        }
        // 3.价格验证(原价和折扣价都要大于0 折扣价不能大于原价)
        if ((busServiceItem.getOriginalPrice().compareTo(new BigDecimal(0.00)) < 0 ||
                (busServiceItem.getDiscountPrice().compareTo(new BigDecimal(0.00)) < 0))) {

            throw new RuntimeException("原价和折扣价都要大于0");
        }
        if (busServiceItem.getDiscountPrice().compareTo(busServiceItem.getOriginalPrice()) >= 0) {
            throw new RuntimeException("折扣价不能大于原价");
        }

        // 4.要求传入的对象和老对象的  套餐、审批状态、上下架状态都必须一致。因为这三组数据禁止修改
        BusServiceItem oldObj = this.selectBusServiceItemById(busServiceItem.getId());
        if (!oldObj.getCarPackage().equals(busServiceItem.getCarPackage()) ||
                !oldObj.getAuditStatus().equals(busServiceItem.getAuditStatus()) ||
                !oldObj.getSaleStatus().equals(busServiceItem.getSaleStatus())) {
            throw new RuntimeException("非法参数");
        }

        // 5.上架服务禁止修改
        if (oldObj.getSaleStatus().equals(BusServiceItem.SALESTATUS_ON)) {
            throw new RuntimeException("已上架服务禁止修改");
        }

        // 6. 审核中的服务禁止修改
        if (oldObj.getAuditStatus().equals(BusServiceItem.AUDITSTATUS_AUDITING)) {
            throw new RuntimeException("审核中的服务禁止修改");
        }
        // 7. 审核通过/拒绝，修改后状态回归初始化
        if (oldObj.getAuditStatus().equals(BusServiceItem.AUDITSTATUS_APPROVED) ||
                oldObj.getAuditStatus().equals(BusServiceItem.AUDITSTATUS_REPLY)) {
            busServiceItem.setAuditStatus(BusServiceItem.AUDITSTATUS_INIT);
        }
        return busServiceItemMapper.updateBusServiceItem(busServiceItem);
    }

    /**
     * 删除服务项信息
     *
     * @param id 服务项主键
     * @return 结果
     */
    @Override
    public int deleteBusServiceItemById(Long id) {

        // 参数合理化验证
        // 1.id验空
        if (id == null) {
            throw new RuntimeException("非法操作");
        }
        // 2.对象验空
        BusServiceItem oldObj = this.selectBusServiceItemById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        // 3.已上架服务禁止删除
        if (oldObj.getSaleStatus().equals(BusServiceItem.SALESTATUS_ON)) {
            throw new RuntimeException("已上架服务禁止删除");
        }
        // 4.审核中的服务禁止删除
        if (oldObj.getAuditStatus().equals(BusServiceItem.AUDITSTATUS_AUDITING)) {
            throw new RuntimeException("审核中的服务禁止删除");
        }
        return busServiceItemMapper.deleteBusServiceItemById(id);
    }

    /**
     * 上架功能
     *
     * @param id id
     * @return 结果
     */
    @Override
    public int saleOn(Long id) {

        // 合理化验证
        // 1.id验空
        if (id == null) {
            throw new RuntimeException("非法操作");
        }
        // 2.对象验空
        BusServiceItem oldObj = this.selectBusServiceItemById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        // 3.是套餐需要审核通过才能上架
        if (BusServiceItem.CARPACKAGE_YES.longValue() == oldObj.getCarPackage() &&
                !BusServiceItem.AUDITSTATUS_APPROVED.equals(oldObj.getAuditStatus())) {
            throw new RuntimeException("套餐服务需要通过审核才能上架");
        }
        // 4.修改状态 未上架-->上架
        return busServiceItemMapper.saleOnServiceItemById(BusServiceItem.SALESTATUS_ON, id);
    }

    /**
     * 下架功能
     *
     * @param id id
     * @return 结果
     */
    @Override
    public int saleOff(Long id) {

        // 合理化验证
        // 1.id验空
        if (id == null) {
            throw new RuntimeException("非法操作");
        }
        // 2.对象验空
        BusServiceItem oldObj = this.selectBusServiceItemById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        // 3.修改状态 上架-->下架
        return busServiceItemMapper.saleOffServiceItemById(BusServiceItem.SALESTATUS_OFF, id);
    }

    /**
     * // 将已上架服务项加载到结算明细表的服务项部分
     *
     * @param busServiceItem 已上架服务项
     * @return
     */
    @Override
    public List<BusServiceItem> selectBusServiceItemListToStatementItem(BusServiceItem busServiceItem) {

        return busServiceItemMapper.selectBusServiceItemListToStatementItem(busServiceItem, BusServiceItem.SALESTATUS_ON);
    }

    /**
     * 获取审核信息
     *
     * @param id 服务项id
     * @return 结果
     */
    @Override
    public AuditInfoVO getAuditInfo(Long id) {

        // 1.参数合理化验证
        if (id == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.服务项对象验空
        BusServiceItem busServiceItem = this.selectBusServiceItemById(id);
        if (busServiceItem == null) {
            throw new RuntimeException("非法参数");
        }

        // 创建返回对象
        AuditInfoVO auditInfoVO = new AuditInfoVO();
        auditInfoVO.setBusServiceItem(busServiceItem);

        // 3.获取店长列表
        List<SysUser> shopOwners = sysUserService.selectUserListByRoleKey("shopOwner");
        auditInfoVO.setShopOwners(shopOwners);

        // 获取打折价限制并判断是否大于限制, 若大于则获取财务列表
        String discountPriceLimitStr = sysConfigService.selectConfigByKey("discountPriceLimit");
        // 转换为BigDecimal,因为字符串类型不能直接比较
        BigDecimal discountPriceLimit = new BigDecimal(discountPriceLimitStr);
        if (busServiceItem.getDiscountPrice().compareTo(discountPriceLimit) >= 0) {
            List<SysUser> finances = sysUserService.selectUserListByRoleKey("finance");
            auditInfoVO.setFinances(finances);
        }
        // 4.返回
        return auditInfoVO;
    }

    /**
     * 提交审核
     *
     * @param auditDTO
     * @return
     */
    @Override
    public int submitAudit(AuditDTO auditDTO) {

        // 1.参数合理化验证
        if (auditDTO == null || auditDTO.getServiceItemId() == null || auditDTO.getShopOwnerId() == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.服务项对象验空
        BusServiceItem busServiceItem = this.selectBusServiceItemById(auditDTO.getServiceItemId());
        if (busServiceItem == null) {
            throw new RuntimeException("非法参数");
        }
        // 3.审核状态验证
        if (!BusServiceItem.AUDITSTATUS_INIT.equals(busServiceItem.getAuditStatus())) {
            throw new RuntimeException("非初始化服务禁止提交审核");
        }
        if (!BusServiceItem.CARPACKAGE_YES.equals(busServiceItem.getCarPackage())) {
            throw new RuntimeException("非套餐服务禁止提交审核");
        }
        if (!BusServiceItem.SALESTATUS_OFF.equals(busServiceItem.getSaleStatus())) {
            throw new RuntimeException("非下架服务禁止提交审核");
        }

        // 4.向bus_car_package_audit表插入审核记录数据
        BusCarPackageAudit busCarPackageAudit = new BusCarPackageAudit();
        // 服务项id -->从前端参数DTO中获取
        busCarPackageAudit.setServiceItemId(auditDTO.getServiceItemId());
        // 服务项名称 -->从服务项对象busServiceItem中获取
        busCarPackageAudit.setServiceItemName(busServiceItem.getName());
        // 套餐备注 -->从服务项对象busServiceItem中获取
        busCarPackageAudit.setServiceItemInfo(busServiceItem.getInfo());
        // 服务项价格 -->从服务项对象busServiceItem中获取
        busCarPackageAudit.setServiceItemPrice(busServiceItem.getDiscountPrice());
        // 流程实例id -->从activiti中获取

        // 创建者id -->从SecurityUtils中获取
        Long userId = SecurityUtils.getUserId();
        busCarPackageAudit.setCreatorId(userId.toString());
        // 审核结果 -->从前端参数DTO中获取,审核状态 -->审核中
        busCarPackageAudit.setStatus(BusCarPackageAudit.STATUS_IN_PROGRESS);
        // 创建时间 -->当前时间
        busCarPackageAudit.setCreateTime(new Date());
        // 5.插入数据
        busCarPackageAuditMapper.insertBusCarPackageAudit(busCarPackageAudit);


        // 6.activiti发起流程实例
        // 定义HashMap对象 -->存储DTO中前端传递的参数(店长id和财务id)
        HashMap<String, Object> variables = new HashMap<>();
        variables.put("shopOwnerId", auditDTO.getShopOwnerId());
        // 财务id -->从前端参数DTO中获取(如果能取到,说明存在,需要财务审批)
        if (auditDTO.getFinanceId() != null) {
            variables.put("financeId", auditDTO.getFinanceId());
        }
        // 折扣价 -->从服务项对象busServiceItem中获取(折扣价)转换为Double类型，确保EL表达式可以正确比较
        variables.put("discountPrice", busServiceItem.getDiscountPrice().doubleValue());

        // 使用busBpmnInfo对象获取流程对象key
        BusBpmnInfo busBpmnInfo = busBpmnInfoMapper.selectBusBpmnInfoByBpmnType(BusCarPackageAudit.FLOW_AUDIT_TYPE);
        String processDefinitionKey = busBpmnInfo.getProcessDefinitionKey();

        // 根据processDefinitionKey使用runTimeService启动流程实例
        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                processDefinitionKey,   // 参数1:流程定义 key(告诉 Activiti 启动哪个流程定义)
                busCarPackageAudit.getId().toString(), // 参数2:流程实例id(将流程实例与业务数据关联起来)
                variables);             // 参数3:流程变量(传递业务动态数据到流程中，供 BPMN 表达式使用)

        // 为表bus_car_package_audit插入流程实例id并将busCarparkageAudit对象插入数据库更新数据
        busCarPackageAudit.setInstanceId(instance.getProcessInstanceId());
        busCarPackageAuditMapper.updateBusCarPackageAudit(busCarPackageAudit);

        // 7.更新服务项审核状态 -->初始化-->审核中并将busServiceItem对象插入数据库更新数据
        busServiceItem.setAuditStatus(BusServiceItem.AUDITSTATUS_AUDITING);
        busServiceItemMapper.updateBusServiceItem(busServiceItem);

        return 1;
    }
}