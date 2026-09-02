package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.BusSensor;
import cn.wolfcode.business.mapper.BusSensorMapper;
import cn.wolfcode.business.service.IBusSensorService;
import cn.wolfcode.common.utils.SecurityUtils;
import cn.wolfcode.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BusSensorServiceImpl extends ServiceImpl<BusSensorMapper, BusSensor>
        implements IBusSensorService {

    @Override
    public List<BusSensor> selectSensorList(BusSensor sensor) {
        LambdaQueryWrapper<BusSensor> wrapper = new LambdaQueryWrapper<>();
        if (sensor.getGarageId() != null) {
            wrapper.eq(BusSensor::getGarageId, sensor.getGarageId());
        }
        if (sensor.getAreaId() != null) {
            wrapper.eq(BusSensor::getAreaId, sensor.getAreaId());
        }
        if (StringUtils.isNotEmpty(sensor.getSensorType())) {
            wrapper.eq(BusSensor::getSensorType, sensor.getSensorType());
        }
        if (StringUtils.isNotEmpty(sensor.getSensorName())) {
            wrapper.like(BusSensor::getSensorName, sensor.getSensorName());
        }
        if (StringUtils.isNotEmpty(sensor.getStatus())) {
            wrapper.eq(BusSensor::getStatus, sensor.getStatus());
        }
        if (StringUtils.isNotEmpty(sensor.getDeviceCode())) {
            wrapper.eq(BusSensor::getDeviceCode, sensor.getDeviceCode());
        }
        wrapper.orderByDesc(BusSensor::getCreateTime);
        return list(wrapper);
    }

    @Override
    public BusSensor selectByDeviceCode(String deviceCode) {
        LambdaQueryWrapper<BusSensor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusSensor::getDeviceCode, deviceCode);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public boolean save(BusSensor sensor) {
        if (sensor.getApiKey() == null || sensor.getApiKey().isEmpty()) {
            sensor.setApiKey(UUID.randomUUID().toString().replace("-", ""));
        }
        if (sensor.getStatus() == null) {
            sensor.setStatus(BusSensor.STATUS_ONLINE);
        }
        if (sensor.getCreateBy() == null) {
            sensor.setCreateBy(SecurityUtils.getUsername());
        }
        if (sensor.getCreateTime() == null) {
            sensor.setCreateTime(new Date());
        }
        return super.save(sensor);
    }

    @Override
    public boolean updateById(BusSensor sensor) {
        sensor.setUpdateBy(SecurityUtils.getUsername());
        sensor.setUpdateTime(new Date());
        return super.updateById(sensor);
    }
}
