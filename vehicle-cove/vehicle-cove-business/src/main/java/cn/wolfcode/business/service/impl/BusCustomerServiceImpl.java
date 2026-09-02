package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusAppointment;
import cn.wolfcode.business.domain.BusCustomer;
import cn.wolfcode.business.dto.CustomerAssignDTO;
import cn.wolfcode.business.mapper.BusAppointmentMapper;
import cn.wolfcode.business.mapper.BusCustomerMapper;
import cn.wolfcode.business.service.IBusCustomerService;
import cn.wolfcode.common.core.domain.entity.SysRole;
import cn.wolfcode.common.core.domain.entity.SysUser;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.system.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BusCustomerServiceImpl extends ServiceImpl<BusCustomerMapper, BusCustomer>
        implements IBusCustomerService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BusAppointmentMapper busAppointmentMapper;

    /**
     * 查询客户列表（带权限过滤）
     */
    @Override
    public List<BusCustomer> selectCustomerList(BusCustomer busCustomer) {
        Long userId = SecurityUtils.getUserId();
        SysUser currentUser = sysUserMapper.selectUserById(userId);
        List<SysRole> roles = SecurityUtils.getLoginUser().getUser().getRoles();

        LambdaQueryWrapper<BusCustomer> wrapper = new LambdaQueryWrapper<>();

        boolean isAdmin = roles.stream().anyMatch(r -> "admin".equals(r.getRoleKey()));
        boolean isShopOwner = roles.stream().anyMatch(r -> "shopOwner".equals(r.getRoleKey()));
        boolean isSalesman = roles.stream().anyMatch(r -> "salesman".equals(r.getRoleKey()));

        if (isAdmin) {
            // 管理员：查看所有
        } else if (isShopOwner) {
            // 店长：查看本店销售人员的客户 + 未分配销售的客户
            if (currentUser != null && currentUser.getDeptId() != null) {
                // 查询本店所有销售人员ID
                SysUser query = new SysUser();
                query.setDeptId(currentUser.getDeptId());
                List<SysUser> deptUsers = sysUserMapper.selectUserList(query);
                // 过滤 salesman 角色的用户ID
                List<Long> salesmanIds = deptUsers.stream()
                        .filter(u -> u.getRoles() != null && u.getRoles().stream()
                                .anyMatch(r -> "salesman".equals(r.getRoleKey())))
                        .map(SysUser::getUserId)
                        .collect(Collectors.toList());
                // 店长可见：分配给本店销售的客户 OR 未分配销售的客户
                wrapper.and(w -> {
                    if (!salesmanIds.isEmpty()) {
                        w.in(BusCustomer::getSalesmanId, salesmanIds)
                                .or()
                                .isNull(BusCustomer::getSalesmanId);
                    } else {
                        // 本店还没有销售，只看未分配的
                        w.isNull(BusCustomer::getSalesmanId);
                    }
                });
            }
        } else if (isSalesman) {
            // 销售人员：查看自己负责的所有客户（包括已完成、已取消的）
            // 这样销售人员可以查看自己的历史业绩记录
            wrapper.eq(BusCustomer::getSalesmanId, userId);
        }

        if (StringUtils.hasText(busCustomer.getCustomerName())) {
            wrapper.like(BusCustomer::getCustomerName, busCustomer.getCustomerName());
        }
        if (StringUtils.hasText(busCustomer.getPhone())) {
            wrapper.like(BusCustomer::getPhone, busCustomer.getPhone());
        }
        if (StringUtils.hasText(busCustomer.getStatus())) {
            wrapper.eq(BusCustomer::getStatus, busCustomer.getStatus());
        }
        if (StringUtils.hasText(busCustomer.getSource())) {
            wrapper.eq(BusCustomer::getSource, busCustomer.getSource());
        }

        wrapper.orderByDesc(BusCustomer::getCreateTime);
        return list(wrapper);
    }

    /**
     * 新增客户
     */
    @Override
    public boolean save(BusCustomer busCustomer) {
        if (!StringUtils.hasText(busCustomer.getCustomerName())) {
            throw new RuntimeException("客户姓名不能为空");
        }
        if (!StringUtils.hasText(busCustomer.getPhone())) {
            throw new RuntimeException("联系电话不能为空");
        }

        // 设置销售人员冗余信息（可空）
        resolveSalesmanInfo(busCustomer);

        if (!StringUtils.hasText(busCustomer.getStatus())) {
            busCustomer.setStatus(BusCustomer.STATUS_RESERVED);
        }
        if (!StringUtils.hasText(busCustomer.getSource())) {
            busCustomer.setSource(BusCustomer.SOURCE_WALKIN);
        }

        busCustomer.setCreateBy(SecurityUtils.getUsername());
        busCustomer.setCreateTime(new Date());

        return super.save(busCustomer);
    }

    /**
     * 修改客户：双向同步关联的养修预约
     */
    @Override
    public boolean updateById(BusCustomer busCustomer) {
        if (busCustomer.getId() == null) {
            throw new RuntimeException("客户ID不能为空");
        }

        // 销售人员变更时更新冗余信息
        resolveSalesmanInfo(busCustomer);

        busCustomer.setUpdateBy(SecurityUtils.getUsername());
        busCustomer.setUpdateTime(new Date());

        boolean result = super.updateById(busCustomer);

        // 双向同步：如果客户有关联的预约表记录，也同步更新基础信息
        if (result && busCustomer.getAppointmentId() != null) {
            BusAppointment appointment = busAppointmentMapper.selectAppointmentById(busCustomer.getAppointmentId());
            if (appointment != null) {
                if (busCustomer.getCustomerName() != null) {
                    appointment.setCustomerName(busCustomer.getCustomerName());
                }
                if (busCustomer.getPhone() != null) {
                    appointment.setCustomerPhone(busCustomer.getPhone());
                }
                if (busCustomer.getGender() != null) {
                    appointment.setGender(busCustomer.getGender());
                }
                if (busCustomer.getLicensePlate() != null) {
                    appointment.setLicensePlate(busCustomer.getLicensePlate());
                }
                if (busCustomer.getCarSeries() != null) {
                    appointment.setCarSeries(busCustomer.getCarSeries());
                }
                if (busCustomer.getServiceType() != null) {
                    appointment.setServiceType(busCustomer.getServiceType());
                }
                if (busCustomer.getAppointmentTime() != null) {
                    appointment.setAppointmentTime(busCustomer.getAppointmentTime());
                }
                busAppointmentMapper.updateAppointment(appointment);
            }
        }

        return result;
    }

    /**
     * 调整销售人员
     */
    @Override
    public int assignSalesman(CustomerAssignDTO dto) {
        if (dto.getCustomerId() == null) {
            throw new RuntimeException("客户ID不能为空");
        }
        if (dto.getSalesmanId() == null) {
            throw new RuntimeException("销售人员ID不能为空");
        }

        BusCustomer customer = getById(dto.getCustomerId());
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }

        SysUser salesman = sysUserMapper.selectUserById(dto.getSalesmanId());
        if (salesman == null) {
            throw new RuntimeException("销售人员不存在");
        }

        // 权限校验：店长只能调整本店客户，且只能分配给本店销售人员
        Long currentUserId = SecurityUtils.getUserId();
        SysUser currentUser = sysUserMapper.selectUserById(currentUserId);
        List<SysRole> roles = SecurityUtils.getLoginUser().getUser().getRoles();
        boolean isAdmin = roles.stream().anyMatch(r -> "admin".equals(r.getRoleKey()));
        boolean isShopOwner = roles.stream().anyMatch(r -> "shopOwner".equals(r.getRoleKey()));

        if (isShopOwner && !isAdmin) {
            // 1. 校验客户是否属于本店（分配给本店销售 OR 未分配销售）
            if (currentUser != null && currentUser.getDeptId() != null) {
                SysUser deptQuery = new SysUser();
                deptQuery.setDeptId(currentUser.getDeptId());
                List<SysUser> deptUsers = sysUserMapper.selectUserList(deptQuery);
                List<Long> shopSalesmanIds = deptUsers.stream()
                        .filter(u -> u.getRoles() != null && u.getRoles().stream()
                                .anyMatch(r -> "salesman".equals(r.getRoleKey())))
                        .map(SysUser::getUserId)
                        .collect(Collectors.toList());

                boolean customerBelongsToShop = (customer.getSalesmanId() == null)
                        || shopSalesmanIds.contains(customer.getSalesmanId());
                if (!customerBelongsToShop) {
                    throw new RuntimeException("该客户不属于您的门店，无权调整销售人员");
                }

                // 2. 校验目标销售人员是否属于本店
                if (!shopSalesmanIds.contains(dto.getSalesmanId())) {
                    throw new RuntimeException("目标销售人员不属于您的门店，无权分配");
                }
            }
        } else if (!isAdmin) {
            // 非管理员、非店长的角色（如普通销售）无权调整销售
            throw new RuntimeException("您没有权限调整销售人员");
        }

        customer.setSalesmanId(dto.getSalesmanId());
        customer.setSalesmanName(salesman.getNickName());
        customer.setUpdateBy(SecurityUtils.getUsername());
        customer.setUpdateTime(new Date());

        updateById(customer);

        return 1;
    }

    /**
     * 更新客户状态（带业务校验）
     */
    @Override
    public int updateStatus(Long id, String status) {
        if (id == null) {
            throw new RuntimeException("客户ID不能为空");
        }
        if (!StringUtils.hasText(status)) {
            throw new RuntimeException("状态不能为空");
        }

        BusCustomer customer = getById(id);
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }

        // Bug2：到店/开始服务前必须分配销售人员
        if (BusCustomer.STATUS_ARRIVED.equals(status)) {
            // 状态从"预约"(0) 转 "到店"(1)：必须分配销售人员
            if (customer.getSalesmanId() == null) {
                throw new RuntimeException("该客户尚未分配销售人员，无法执行到店操作");
            }
        }
        if (BusCustomer.STATUS_SERVING.equals(status)) {
            // 状态从"到店"(1) 转 "服务中"(2)：必须分配销售人员
            // （防前端绕过：从其他状态跳过来也校验）
            if (customer.getSalesmanId() == null) {
                throw new RuntimeException("该客户尚未分配销售人员，无法开始服务");
            }
        }
        if (BusCustomer.STATUS_COMPLETED.equals(status)) {
            // 完成 service 前，必须已支付
            if (customer.getPayStatus() == null || customer.getPayStatus() != 1) {
                throw new RuntimeException("该客户尚未支付，无法完成服务");
            }
        }

        customer.setStatus(status);
        customer.setUpdateBy(SecurityUtils.getUsername());
        customer.setUpdateTime(new Date());

        updateById(customer);

        // 同步关联的养修预约：到店时间/取消状态
        if (customer.getAppointmentId() != null) {
            BusAppointment appointment = busAppointmentMapper.selectAppointmentById(customer.getAppointmentId());
            if (appointment != null) {
                if (BusCustomer.STATUS_ARRIVED.equals(status)) {
                    appointment.setStatus(BusAppointment.STATUS_ARRIVED);
                    appointment.setActualArrivalTime(new Date());
                    busAppointmentMapper.updateAppointment(appointment);
                } else if (BusCustomer.STATUS_USER_CANCELLED.equals(status)) {
                    appointment.setStatus(BusAppointment.STATUS_USER_CANCELLED);
                    busAppointmentMapper.updateAppointment(appointment);
                }
            }
        }

        return 1;
    }

    /**
     * 根据养修预约ID查询客户
     */
    @Override
    public BusCustomer getByAppointmentId(Long appointmentId) {
        if (appointmentId == null) {
            return null;
        }
        LambdaQueryWrapper<BusCustomer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusCustomer::getAppointmentId, appointmentId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    /**
     * 根据养修预约ID逻辑删除客户
     */
    @Override
    public int removeByAppointmentId(Long appointmentId) {
        if (appointmentId == null) {
            return 0;
        }
        LambdaQueryWrapper<BusCustomer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusCustomer::getAppointmentId, appointmentId);
        return baseMapper.delete(wrapper);
    }

    /**
     * 解析销售人员的冗余信息（如果设置了 salesmanId 就回填 salesmanName）
     */
    private void resolveSalesmanInfo(BusCustomer busCustomer) {
        if (busCustomer.getSalesmanId() != null) {
            SysUser salesman = sysUserMapper.selectUserById(busCustomer.getSalesmanId());
            if (salesman == null) {
                throw new RuntimeException("销售人员不存在");
            }
            busCustomer.setSalesmanName(salesman.getNickName());
        }
    }

    /**
     * 批量删除客户（只有预约中状态才能删除）
     */
    @Override
    public int deleteCustomers(Long[] ids) {
        if (ids == null || ids.length == 0) {
            throw new RuntimeException("客户ID不能为空");
        }

        int count = 0;
        for (Long id : ids) {
            BusCustomer customer = getById(id);
            if (customer == null) {
                continue;
            }

            // 只有"预约中"状态才能删除
            if (!BusCustomer.STATUS_RESERVED.equals(customer.getStatus())) {
                throw new RuntimeException("客户【" + customer.getCustomerName() + "】不是预约中状态，无法删除");
            }

            if (removeById(id)) {
                count++;
            }
        }

        return count;
    }

    /**
     * 查询当前用户可分配的销售人员列表（店长只看本店，管理员看全部）
     */
    @Override
    public List<SysUser> listAssignableSalesmen() {
        Long currentUserId = SecurityUtils.getUserId();
        SysUser currentUser = sysUserMapper.selectUserById(currentUserId);
        List<SysRole> roles = SecurityUtils.getLoginUser().getUser().getRoles();
        boolean isAdmin = roles.stream().anyMatch(r -> "admin".equals(r.getRoleKey()));
        boolean isShopOwner = roles.stream().anyMatch(r -> "shopOwner".equals(r.getRoleKey()));

        // 使用 selectUserListByRoleKey 直接查询 salesman 角色用户（自带角色联表）
        List<SysUser> salesmen = sysUserMapper.selectUserListByRoleKey("salesman");

        // 店长：只返回本店部门的销售人员
        if (isShopOwner && !isAdmin) {
            if (currentUser != null && currentUser.getDeptId() != null) {
                Long deptId = currentUser.getDeptId();
                salesmen = salesmen.stream()
                        .filter(u -> deptId.equals(u.getDeptId()))
                        .collect(Collectors.toList());
            }
        }
        // 管理员和销售人员：返回所有销售人员

        return salesmen;
    }
}
