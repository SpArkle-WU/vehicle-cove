package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.*;
import cn.wolfcode.business.mapper.BusAppointmentMapper;
import cn.wolfcode.business.mapper.BusServiceItemMapper;
import cn.wolfcode.business.mapper.BusStatementItemMapper;
import cn.wolfcode.business.mapper.BusStatementMapper;
import cn.wolfcode.business.service.IBusCustomerService;
import cn.wolfcode.business.service.IBusStatementItemService;
import cn.wolfcode.business.vo.StatementItemVO;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 结算单明细Service业务层处理
 *
 * @author vehiclecove
 * @date 2026-07-17
 */
@Service
public class BusStatementItemServiceImpl implements IBusStatementItemService {
    @Autowired
    private BusStatementItemMapper busStatementItemMapper;
    @Autowired
    private BusStatementMapper busStatementMapper;
    @Autowired
    private BusServiceItemMapper busServiceItemMapper;
    @Autowired
    private BusAppointmentMapper busAppointmentMapper;
    @Autowired
    private IBusCustomerService busCustomerService;

    /**
     * 查询结算单明细
     *
     * @param id 结算单明细主键
     * @return 结算单明细
     */
    @Override
    public BusStatementItem selectBusStatementItemById(Long id) {
        return busStatementItemMapper.selectBusStatementItemById(id);
    }

    /**
     * 查询结算单明细列表
     *
     * @param busStatementItem 结算单明细
     * @return 结算单明细
     */
    @Override
    public List<BusStatementItem> selectBusStatementItemList(BusStatementItem busStatementItem) {
        return busStatementItemMapper.selectBusStatementItemList(busStatementItem);
    }

    /**
     * 新增结算单明细
     *
     * @param busStatementItem 结算单明细
     * @return 结果
     */
    @Override
    public int insertBusStatementItem(BusStatementItem busStatementItem) {
        return busStatementItemMapper.insertBusStatementItem(busStatementItem);
    }

    /**
     * 修改结算单明细
     *
     * @param busStatementItem 结算单明细
     * @return 结果
     */
    @Override
    public int updateBusStatementItem(BusStatementItem busStatementItem) {
        return busStatementItemMapper.updateBusStatementItem(busStatementItem);
    }

    /**
     * 删除结算单明细信息
     *
     * @param id 结算单明细主键
     * @return 结果
     */
    @Override
    public int deleteBusStatementItemById(Long id) {
        return busStatementItemMapper.deleteBusStatementItemById(id);
    }

    /**
     * 结算单明细列表保存功能
     *
     * @param statementItemVos vo
     * @return 结果
     */

    @Override
    @Transactional
    public int addStatementItemByStatementId(StatementItemVO statementItemVos) {
        // 1. 参数验证
        if (statementItemVos.getStatementId() == null) {
            throw new RuntimeException("非法参数");
        }

        // 2. 查询结算单对象
        BusStatement busStatement = busStatementMapper.selectBusStatementById(statementItemVos.getStatementId());
        if (busStatement == null) {
            throw new RuntimeException("非法参数");
        }

        // 3. 安全验证：必须是消费中状态
        if (!BusStatement.STATUS_CONSUME.equals(busStatement.getStatus())) {
            throw new RuntimeException("结算单状态不正确，无法保存");
        }
        //  4. 循环遍历结算单明细。
        //     - 单价数量验证不能为 Null 且 验证单价 与 服务项数据库中的单价一致。
        //     - 验证数量必须不能为Null 且 > 0
        //     - 计算总金额
        //     - 计算总数量。
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        List<BusStatementItem> items = statementItemVos.getItems();
        if (items == null || StringUtils.isEmpty(items)) {
            throw new RuntimeException("结算单明细列表不能为空");
        }
        for (BusStatementItem item : items) {

            // 设置结算单ID
            item.setStatementId(statementItemVos.getStatementId());
            // 验证数量
            if (item.getItemQuantity() == null || item.getItemQuantity().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("服务项数量必须大于0");
            }
            // 查询数据库中的单价
            BusServiceItem busServiceItem = busServiceItemMapper.selectBusServiceItemById(item.getItemId());
            if (busServiceItem == null) {
                throw new RuntimeException("服务项不存在");
            }
            if (item.getItemPrice() == null || item.getItemPrice().compareTo(busServiceItem.getDiscountPrice())!=0) {
                throw new RuntimeException("单价不一致");
            }
            // 计算总结额
            // 计算总金额和总数量
            totalAmount = totalAmount.add(busServiceItem.getDiscountPrice().multiply(item.getItemQuantity()));
            totalQuantity = totalQuantity.add(item.getItemQuantity());
        }

        //  5. 对金额合理化验证
        //     - 总金额 >= 0
        //     - 传递的优惠价格 >= 0  && <= 总金额
        //     - 总数量 > 0

        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("总金额必须大于等于0");
        }
        BigDecimal discount = statementItemVos.getDiscountAmount() != null ? statementItemVos.getDiscountAmount() : BigDecimal.ZERO;
        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("优惠价格必须大于等于0");
        }
        if (discount.compareTo(totalAmount) > 0) {
            throw new RuntimeException("优惠价格不能大于总金额");
        }
        //  6. 先将之前结算单明细列表都删除（防止二次保存出现重复问题）。
        busStatementItemMapper.deleteStatementItemByStatementId(statementItemVos.getStatementId());
        //  7. 批量插入结算单明细列表
        busStatementItemMapper.batchInsertStatementItem(items);
        //  8. 更新结算单的 总金额、总数量、优惠价。
        busStatement.setTotalAmount(totalAmount);
        busStatement.setTotalQuantity(totalQuantity);
        busStatement.setDiscountAmount(statementItemVos.getDiscountAmount());
        busStatementMapper.updateBusStatement(busStatement);

       // 9. 如果是预约用户，更新预约单状态
        if (busStatement.getAppointmentId() != null) {
            busAppointmentMapper.transStatusToSettled(BusAppointment.STATUS_SETTLED, busStatement.getAppointmentId());
        }
        return items.size();
        //  10. 保证数据的准确性。 添加事务 @Transactional
    }

    /**
     * 支付功能
     * @param statementItemVos 结算单明细数据
     * @return 结果
     */
    @Override
    @Transactional
    public int payStatementItemByStatementId(StatementItemVO statementItemVos) {

        // 1. 参数验证
        if (statementItemVos == null || statementItemVos.getStatementId() == null) {
            throw new RuntimeException("非法参数");
        }
        Long statementId = statementItemVos.getStatementId();

        // 2. 查询结算单对象
        BusStatement busStatement = busStatementMapper.selectBusStatementById(statementId);
        if (busStatement == null) {
            throw new RuntimeException("没有结算单无法支付");
        }

        // 3.不能重复支付
        if (busStatement.getStatus().equals(BusStatement.STATUS_PAID)) {
            throw new RuntimeException("您已支付成功,请不要重复支付");
        }

        // 4. 先保存结算单明细
        this.addStatementItemByStatementId(statementItemVos);

        // 5. 更新结算单状态为已支付
        busStatement.setStatus(BusStatement.STATUS_PAID);
        busStatement.setPayTime(new Date());
        busStatement.setPayeeId(SecurityUtils.getUserId());
        busStatementMapper.updateBusStatement(busStatement);

        // 6. 更新结算单明细状态为已支付
        busStatementItemMapper.transStatusToPaid(BusStatement.STATUS_PAID, statementId);

        // 7. 如果是预约用户，更新预约单状态
        if (busStatement.getAppointmentId() != null) {
            busAppointmentMapper.transStatusToPaid(BusAppointment.STATUS_PAID, busStatement.getAppointmentId());
        }

        // 8. 更新客户表的支付状态为已支付
        BusCustomer customer = null;
        if (busStatement.getAppointmentId() != null) {
            // 预约用户：通过预约ID查找客户
            customer = busCustomerService.getByAppointmentId(busStatement.getAppointmentId());
        } else {
            // 非预约用户：通过结算单ID查找客户
            LambdaQueryWrapper<BusCustomer> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusCustomer::getStatementId, statementId);
            wrapper.last("LIMIT 1");
            customer = busCustomerService.getOne(wrapper);
        }
        if (customer != null) {
            customer.setPayStatus(1); // 已支付
            // 支付后自动将客户状态改为"服务完成"
            customer.setStatus(BusCustomer.STATUS_COMPLETED);
            customer.setUpdateBy(SecurityUtils.getUsername());
            customer.setUpdateTime(new Date());
            busCustomerService.updateById(customer);
        }

        return statementItemVos.getItems() != null ? statementItemVos.getItems().size() : 0;
    }
}
