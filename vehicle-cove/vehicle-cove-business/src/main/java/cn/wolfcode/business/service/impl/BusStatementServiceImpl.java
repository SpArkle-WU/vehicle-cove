package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusAppointment;
import cn.wolfcode.business.domain.BusCustomer;
import cn.wolfcode.business.domain.BusStatement;
import cn.wolfcode.business.mapper.BusAppointmentMapper;
import cn.wolfcode.business.mapper.BusStatementMapper;
import cn.wolfcode.business.service.IBusCustomerService;
import cn.wolfcode.business.service.IBusStatementService;
import cn.wolfcode.business.util.DateUtil;
import cn.wolfcode.business.util.RegexUtil;
import cn.wolfcode.business.util.VehiclePlateNoUtil;
import cn.wolfcode.common.exception.ServiceException;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 结算单Service业务层处理
 *
 * @author wolfcode
 * @date 2026-07-16
 */
@Service
public class BusStatementServiceImpl implements IBusStatementService {
    @Autowired
    private BusStatementMapper busStatementMapper;
    @Autowired
    private BusAppointmentMapper busAppointmentMapper;
    @Autowired
    private IBusCustomerService busCustomerService;

    /**
     * 查询结算单
     *
     * @param id 结算单主键
     * @return 结算单
     */
    @Override
    public BusStatement selectBusStatementById(Long id) {
        return busStatementMapper.selectBusStatementById(id);
    }

    /**
     * 查询结算单列表
     *
     * @param busStatement 结算单
     * @return 结算单
     */
    @Override
    public List<BusStatement> selectBusStatementList(BusStatement busStatement) {
        // 高级时间搜索(是在查询列表)
        // 1.获取前端时间数据(endActualArrivalTime 为键值)
        String endTime = (String) busStatement.getParams().get("endActualArrivalTime");
        String regex = "yyyy-MM-dd HH:mm:ss";
        // 2.利用工具类转换
        Date date = DateUtil.parseDate(endTime, regex);
        // 3.如果时间不为空,利用Calendar对象进行运算:加一天减一秒
        if (date != null) {
            Calendar instance = Calendar.getInstance();
            instance.setTime(date);
            instance.add(Calendar.DATE, 1);
            instance.add(Calendar.SECOND, -1);
            Date endActualTime = instance.getTime();
            // 4.转换回String类型并设置回参数
            busStatement.getParams().put("endActualArrivalTime", DateUtil.parseString(endActualTime, regex));
        }
        return busStatementMapper.selectBusStatementList(busStatement);
    }

    /**
     * 新增结算单
     * 非预约用户新增结算单时同步创建客户记录，客户初始状态为"服务中"
     *
     * @param busStatement 结算单
     * @return 结果
     */
    @Override
    @Transactional
    public int insertBusStatement(BusStatement busStatement) {
        // 参数合理化验证
        // 1.对象验证
        if (busStatement == null) {
            throw new RuntimeException("非法参数");
        }
        // 2.属性验空
        if (StringUtils.isEmpty(busStatement.getCustomerName()) ||
                StringUtils.isEmpty(busStatement.getCustomerPhone()) ||
                StringUtils.isEmpty(busStatement.getLicensePlate()) ||
                StringUtils.isEmpty(busStatement.getCarSeries())) {
            throw new RuntimeException("输入数据有误");
        }
        // 3.手机号和车牌验证
        if (!RegexUtil.isPhoneLegal(busStatement.getCustomerPhone())) {
            throw new ServiceException("联系方法有误,请重新输入");
        }
        if (!VehiclePlateNoUtil.isValidPlateNo(busStatement.getLicensePlate())) {
            throw new ServiceException("车牌号码有误,请重新输入");
        }
        // 4.到店时间验证(小于系统时间)
        if (!busStatement.getActualArrivalTime().before(new Date())) {
            throw new ServiceException("到店时间不能大于当前系统时间");
        }
        // 5.默认值设置
        busStatement.setCreateTime(new Date());
        busStatement.setIsDelete(BusStatement.IS_NOT_DELETE);
        busStatement.setStatus(BusStatement.STATUS_CONSUME);
        int rows = busStatementMapper.insertBusStatement(busStatement);

        // 6. 非预约用户：同步创建客户记录，初始状态为"服务中"
        if (rows > 0 && busStatement.getAppointmentId() == null) {
            BusCustomer customer = new BusCustomer();
            customer.setCustomerName(busStatement.getCustomerName());
            customer.setPhone(busStatement.getCustomerPhone());
            customer.setGender(busStatement.getGender());
            customer.setLicensePlate(busStatement.getLicensePlate());
            customer.setCarSeries(busStatement.getCarSeries());
            customer.setServiceType(busStatement.getServiceType());
            customer.setActualArrivalTime(busStatement.getActualArrivalTime());
            customer.setStatementId(busStatement.getId());
            customer.setSource(BusCustomer.SOURCE_WALKIN);
            customer.setStatus(BusCustomer.STATUS_SERVING);
            customer.setPayStatus(0); // 未支付
            customer.setCreateBy(SecurityUtils.getUsername());
            customer.setCreateTime(new Date());
            busCustomerService.save(customer);
        }

        return rows;
    }

    /**
     * 修改结算单
     *
     * @param busStatement 结算单
     * @return 结果
     */
    @Override
    public int updateBusStatement(BusStatement busStatement) {

        // 参数合理化验证
        // 1.对象验证
        if (busStatement == null) {
            throw new RuntimeException("非法参数");
        }
        // 2.属性验空,用数据库数据验证
        BusStatement oldObj = this.selectBusStatementById(busStatement.getId());
        if (StringUtils.isEmpty(oldObj.getCustomerName()) ||
                StringUtils.isEmpty(oldObj.getCustomerPhone()) ||
                StringUtils.isEmpty(oldObj.getLicensePlate()) ||
                StringUtils.isEmpty(oldObj.getCarSeries()) ||
                StringUtils.isNull(oldObj.getStatus())) {
            throw new RuntimeException("数据有误");
        }
        // 3.到店时间验证(小于系统时间)
        if (!busStatement.getActualArrivalTime().before(new Date())) {
            throw new ServiceException("到店时间不能大于当前系统时间");
        }
        // 4.已支付不能修改
        if (oldObj.getStatus().equals(BusStatement.STATUS_PAID)) {
            throw new ServiceException("已支付订单不能修改");
        }
        // 5.无效用户不能修改
        if (oldObj.getIsDelete().equals(BusStatement.IS_DELETE)) {
            throw new ServiceException("无效用户不能修改");
        }
        return busStatementMapper.updateBusStatement(busStatement);
    }


    /**
     * 软删除结算单信息
     *
     * @param id 结算单主键
     * @return 结果
     */
    @Override
    public int deleteBusStatementById(Long id) {
        // 参数合理化验证
        // 1.id验证
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        // 2.对象验证
        BusStatement oldObj = this.selectBusStatementById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        // 3.已支付的订单禁止删除
        if (oldObj.getStatus().equals(BusStatement.STATUS_PAID)) {
            throw new RuntimeException("已支付的订单禁止删除");
        }
        // 4.无效用户禁止删除
        if (oldObj.getIsDelete().equals(BusStatement.IS_DELETE)) {
            throw new RuntimeException("无效用户禁止删除");
        }
        // 5.判断如果是预约用户,状态回退 已结算 --> 已到店
        if (oldObj.getAppointmentId() != null) {
            busAppointmentMapper.transStatusToArrival(BusAppointment.STATUS_ARRIVED, oldObj.getAppointmentId());
        }
        // 6.软删除结算单
        return busStatementMapper.deleteBusStatementById(BusStatement.IS_DELETE, id);

    }

    /**
     * 恢复用户状态
     *
     * @param id 结算单主键
     * @return 结果
     */
    @Override
    public int resetCustomerStatusById(Long id) {
        // 参数合理化验证
        // 1.id验证
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        // 2.对象验证
        BusStatement oldObj = this.selectBusStatementById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        // 3.已支付的订单禁止恢复
        if (oldObj.getStatus().equals(BusStatement.STATUS_PAID)) {
            throw new RuntimeException("已支付的订单禁止恢复");
        }
        // 4.有效用户禁止恢复
        if (oldObj.getIsDelete().equals(BusStatement.IS_NOT_DELETE)) {
            throw new RuntimeException("有效用户禁止恢复");
        }
        return busStatementMapper.resetCustomerStatusById(BusStatement.IS_NOT_DELETE, id);
    }

    /**
     * 根据预约单ID查找或生成结算单
     *
     * @param appointmentId 预约单ID
     * @return 结算单ID
     */
    @Override
    @Transactional
    public Long getOrCreateStatementByAppointmentId(Long appointmentId) {
        // 1. 参数验证
        if (appointmentId == null) {
            throw new RuntimeException("非法参数");
        }

        // 2. 查询预约单对象
        BusAppointment busAppointment = busAppointmentMapper.selectAppointmentById(appointmentId);
        if (busAppointment == null) {
            throw new RuntimeException("预约单不存在");
        }

        // 3. 判断预约单状态：已到店、已结算、已支付才可以查找或生成结算单
        Integer status = busAppointment.getStatus();
        if (!status.equals(BusAppointment.STATUS_ARRIVED) &&
                !status.equals(BusAppointment.STATUS_SETTLED) &&
                !status.equals(BusAppointment.STATUS_PAID)) {
            throw new RuntimeException("当前状态无法生成结算单");
        }

        // 4. 根据预约单ID查找结算单（包含已删除的）
        BusStatement busStatement = busStatementMapper.selectBusStatementByAppointmentId(appointmentId);
        if (busStatement != null) {
            // 判断是否为已删除的结算单，如果是则恢复为有效
            if (busStatement.getIsDelete().equals(BusStatement.IS_DELETE)) {
                // 恢复结算单为有效用户
                busStatementMapper.resetCustomerStatusById(BusStatement.IS_NOT_DELETE, busStatement.getId());
                // 恢复结算单状态为消费中
                busStatementMapper.resetBusStatementStatusById(BusStatement.STATUS_CONSUME,busStatement.getId());
                // 将预约单状态从已到店改回已结算
                busAppointmentMapper.transStatusToSettled(BusAppointment.STATUS_SETTLED, appointmentId);
            }
            // 找到了，直接返回结算单ID
            return busStatement.getId();
        }

        // 5. 没找到，生成新的结算单
        BusStatement newStatement = new BusStatement();
        newStatement.setCustomerName(busAppointment.getCustomerName());
        newStatement.setCustomerPhone(busAppointment.getCustomerPhone());
        newStatement.setGender(busAppointment.getGender());
        newStatement.setLicensePlate(busAppointment.getLicensePlate());
        newStatement.setCarSeries(busAppointment.getCarSeries());
        newStatement.setServiceType(busAppointment.getServiceType());
        newStatement.setAppointmentId(appointmentId);
        newStatement.setStatus(BusStatement.STATUS_CONSUME);
        newStatement.setIsDelete(BusStatement.IS_NOT_DELETE);
        newStatement.setCreateTime(new Date());
        newStatement.setActualArrivalTime(busAppointment.getActualArrivalTime());
        // 6. 插入结算单
        busStatementMapper.insertBusStatement(newStatement);


        // 7. 更新预约单状态：已到店 -> 已结算
        if (status.equals(BusAppointment.STATUS_ARRIVED)) {
            busAppointmentMapper.transStatusToSettled(BusAppointment.STATUS_SETTLED, appointmentId);
        }
        // 8. 返回新生成的结算单ID
        return newStatement.getId();
    }
}
