package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusAppointment;
import cn.wolfcode.business.domain.BusCustomer;
import cn.wolfcode.business.mapper.BusAppointmentMapper;
import cn.wolfcode.business.service.IBusAppointmentService;
import cn.wolfcode.business.service.IBusCustomerService;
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

@Service
public class BusAppointmentServiceImpl implements IBusAppointmentService {

    @Autowired
    private BusAppointmentMapper busAppointmentMapper;

    @Autowired
    private IBusCustomerService busCustomerService;

    @Override
    public List<BusAppointment> selectAll(BusAppointment busAppointment) {
        return busAppointmentMapper.selectBusAppointmentList(busAppointment);
    }

    @Override
    public BusAppointment selectAppointmentById(Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        return busAppointmentMapper.selectAppointmentById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertAppointment(BusAppointment busAppointment) {
        if (busAppointment == null) {
            throw new ServiceException("非法参数");
        }
        if (StringUtils.isEmpty(busAppointment.getCustomerName())) {
            throw new ServiceException("客户名称不合法");
        }
        if (StringUtils.isEmpty(busAppointment.getCustomerPhone())) {
            throw new ServiceException("联系方式不合法");
        }
        if (StringUtils.isEmpty(busAppointment.getLicensePlate())) {
            throw new ServiceException("车牌号码不合法");
        }
        if (StringUtils.isEmpty(busAppointment.getCarSeries())) {
            throw new ServiceException("汽车类型不合法");
        }
        if (busAppointment.getServiceType() == null) {
            throw new ServiceException("服务类型不合法");
        }
        if (!RegexUtil.isPhoneLegal(busAppointment.getCustomerPhone())) {
            throw new ServiceException("联系方法有误,请重新输入");
        }
        if (!VehiclePlateNoUtil.isValidPlateNo(busAppointment.getLicensePlate())) {
            throw new ServiceException("车牌号码有误,请重新输入");
        }
        Date system = new Date();
        Calendar instance = Calendar.getInstance();
        instance.setTime(system);
        instance.add(Calendar.HOUR, 1);
        Date reasonableTime = instance.getTime();
        if (busAppointment.getAppointmentTime().before(reasonableTime)) {
            throw new ServiceException("预约时间需要大于当前系统时间1小时");
        }
        busAppointment.setCreateTime(new Date());
        busAppointment.setStatus(BusAppointment.STATUS_BOOKING);
        int rows = busAppointmentMapper.insertAppointment(busAppointment);

        if (rows > 0) {
            BusCustomer customer = new BusCustomer();
            customer.setCustomerName(busAppointment.getCustomerName());
            customer.setPhone(busAppointment.getCustomerPhone());
            customer.setGender(busAppointment.getGender());
            customer.setLicensePlate(busAppointment.getLicensePlate());
            customer.setCarSeries(busAppointment.getCarSeries());
            customer.setServiceType(busAppointment.getServiceType());
            customer.setAppointmentTime(busAppointment.getAppointmentTime());
            customer.setAppointmentId(busAppointment.getId());
            // 销售人员默认未分配
            customer.setSource(BusCustomer.SOURCE_WEBSITE);
            customer.setStatus(BusCustomer.STATUS_RESERVED);
            customer.setCreateBy(SecurityUtils.getUsername());
            customer.setCreateTime(new Date());
            busCustomerService.save(customer);
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateAppointment(BusAppointment busAppointment) {
        if (busAppointment == null) {
            throw new RuntimeException("非法参数");
        }
        if (StringUtils.isEmpty(busAppointment.getCustomerName()) ||
                StringUtils.isEmpty(busAppointment.getCustomerPhone()) ||
                StringUtils.isEmpty(busAppointment.getLicensePlate()) ||
                StringUtils.isEmpty(busAppointment.getCarSeries()) ||
                StringUtils.isNull(busAppointment.getStatus())) {
            throw new RuntimeException("非法参数");
        }
        if (busAppointment.getStatus().equals(BusAppointment.STATUS_BOOKING)) {
            throw new RuntimeException("只有预约中才能修改");
        }
        int rows = busAppointmentMapper.updateAppointment(busAppointment);

        // 同步更新：修改养修预约时，同步基础信息到客户表
        if (rows > 0 && busAppointment.getId() != null) {
            BusCustomer customer = busCustomerService.getByAppointmentId(busAppointment.getId());
            if (customer != null) {
                if (busAppointment.getCustomerName() != null) {
                    customer.setCustomerName(busAppointment.getCustomerName());
                }
                if (busAppointment.getCustomerPhone() != null) {
                    customer.setPhone(busAppointment.getCustomerPhone());
                }
                if (busAppointment.getGender() != null) {
                    customer.setGender(busAppointment.getGender());
                }
                if (busAppointment.getLicensePlate() != null) {
                    customer.setLicensePlate(busAppointment.getLicensePlate());
                }
                if (busAppointment.getCarSeries() != null) {
                    customer.setCarSeries(busAppointment.getCarSeries());
                }
                if (busAppointment.getServiceType() != null) {
                    customer.setServiceType(busAppointment.getServiceType());
                }
                if (busAppointment.getAppointmentTime() != null) {
                    customer.setAppointmentTime(busAppointment.getAppointmentTime());
                }
                if (busAppointment.getActualArrivalTime() != null) {
                    customer.setActualArrivalTime(busAppointment.getActualArrivalTime());
                }
                customer.setUpdateBy(SecurityUtils.getUsername());
                customer.setUpdateTime(new Date());
                busCustomerService.updateById(customer);
            }
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteAppointmentById(Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        BusAppointment oldObj = this.selectAppointmentById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        if (oldObj.getStatus() != BusAppointment.STATUS_BOOKING) {
            throw new RuntimeException("只有预约中的用户能进行和删除操作");
        }
        int rows = busAppointmentMapper.deleteAppointment(id);
        if (rows > 0) {
            busCustomerService.removeByAppointmentId(id);
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int arrival(Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        BusAppointment oldObj = this.selectAppointmentById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        if (oldObj.getStatus() != BusAppointment.STATUS_BOOKING) {
            throw new RuntimeException("只有预约中的用户能进行到店操作");
        }
        // 校验：必须已分配销售人员才能到店
        BusCustomer customer = busCustomerService.getByAppointmentId(id);
        if (customer == null) {
            throw new RuntimeException("未找到关联客户记录");
        }
        if (customer.getSalesmanId() == null) {
            throw new RuntimeException("该客户尚未分配销售人员，无法进行到店操作");
        }
        Date now = new Date();
        int rows = busAppointmentMapper.arrival(BusAppointment.STATUS_ARRIVED, id, now);
        if (rows > 0) {
            customer.setActualArrivalTime(now);
            customer.setStatus(BusCustomer.STATUS_ARRIVED);
            customer.setUpdateBy(SecurityUtils.getUsername());
            customer.setUpdateTime(now);
            busCustomerService.updateById(customer);
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelAppointment(Long id) {
        if (id == null) {
            throw new RuntimeException("非法参数");
        }
        BusAppointment oldObj = this.selectAppointmentById(id);
        if (oldObj == null) {
            throw new RuntimeException("非法参数");
        }
        if (oldObj.getStatus() != BusAppointment.STATUS_BOOKING) {
            throw new RuntimeException("只有预约中的用户能进行到店操作");
        }
        int rows = busAppointmentMapper.cancel(BusAppointment.STATUS_USER_CANCELLED, id);
        if (rows > 0) {
            BusCustomer customer = busCustomerService.getByAppointmentId(id);
            if (customer != null) {
                customer.setStatus(BusCustomer.STATUS_USER_CANCELLED);
                customer.setUpdateBy(SecurityUtils.getUsername());
                customer.setUpdateTime(new Date());
                busCustomerService.updateById(customer);
            }
        }
        return rows;
    }
}
