package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusCustomer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 客户管理Mapper接口
 * 继承BaseMapper<BusCustomer>，自动获得CRUD方法
 */
public interface BusCustomerMapper extends BaseMapper<BusCustomer> {
    // 基础CRUD方法由BaseMapper自动提供
    // 复杂查询可在此扩展
}