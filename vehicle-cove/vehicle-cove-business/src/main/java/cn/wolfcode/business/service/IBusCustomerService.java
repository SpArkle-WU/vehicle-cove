package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.BusCustomer;
import cn.wolfcode.business.dto.CustomerAssignDTO;
import cn.wolfcode.common.core.domain.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 客户管理Service接口
 * 继承IService<BusCustomer>，自动获得MP的CRUD方法
 */
public interface IBusCustomerService extends IService<BusCustomer> {

    /**
     * 查询客户列表（带权限过滤）
     */
    List<BusCustomer> selectCustomerList(BusCustomer busCustomer);

    /**
     * 调整销售人员
     */
    int assignSalesman(CustomerAssignDTO dto);

    /**
     * 更新客户状态
     */
    int updateStatus(Long id, String status);

    /**
     * 根据养修预约ID查询客户
     */
    BusCustomer getByAppointmentId(Long appointmentId);

    /**
     * 根据养修预约ID逻辑删除客户
     */
    int removeByAppointmentId(Long appointmentId);

    /**
     * 批量删除客户（只有预约中状态才能删除）
     */
    int deleteCustomers(Long[] ids);

    /**
     * 查询当前用户可分配的销售人员列表（店长只看本店，管理员看全部）
     */
    List<SysUser> listAssignableSalesmen();
}