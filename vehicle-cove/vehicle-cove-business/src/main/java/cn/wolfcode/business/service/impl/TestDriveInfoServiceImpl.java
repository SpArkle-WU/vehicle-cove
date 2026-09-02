package cn.wolfcode.business.service.impl;

import cn.wolfcode.business.domain.TestDriveInfo;
import cn.wolfcode.business.mapper.TestDriveInfoMapper;
import cn.wolfcode.business.service.ITestDriveInfoService;
import cn.wolfcode.business.util.DateUtil;
import cn.wolfcode.business.util.RegexUtil;
import cn.wolfcode.business.util.VehiclePlateNoUtil;
import cn.wolfcode.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class TestDriveInfoServiceImpl extends ServiceImpl<TestDriveInfoMapper, TestDriveInfo> implements ITestDriveInfoService {

    /**
     * 查询列表（MyBatis-Plus LambdaQueryWrapper 优化版）
     *
     * @param testDriveInfo 查询对象
     * @return 结果
     */
    @Override
    public List<TestDriveInfo> selectDriveInfoList(TestDriveInfo testDriveInfo) {

        // 参数判断
        if (testDriveInfo ==null) {
            throw new RuntimeException("非法参数");
        }

        // 1. 创建查询条件
        LambdaQueryWrapper<TestDriveInfo> wrapper = new LambdaQueryWrapper<>();

        // 2. 高级添加查询条件 --> 按车型搜索
        if (testDriveInfo.getAppointmentModel() != null) {
            wrapper.eq(TestDriveInfo::getAppointmentModel, testDriveInfo.getAppointmentModel());
        }

        // 3. 时间范围查询
        if (testDriveInfo.getParams() != null) {
            String beginDate = (String) testDriveInfo.getParams().get("beginAppointmentDate");
            String endDate = (String) testDriveInfo.getParams().get("endAppointmentDate");

            // 验证开始日期：如果有值则必须格式正确
            if (StringUtils.isNotEmpty(beginDate) && !DateUtil.isValidDate(beginDate, "yyyy-MM-dd")) {
                throw new RuntimeException("起始时间格式不合法，必须为 yyyy-MM-dd");
            }

            // 验证结束日期：如果有值则必须格式正确
            if (StringUtils.isNotEmpty(endDate) && !DateUtil.isValidDate(endDate, "yyyy-MM-dd")) {
                throw new RuntimeException("结束时间格式不合法，必须为 yyyy-MM-dd");
            }

            // 添加时间范围查询条件
            if (StringUtils.isNotEmpty(beginDate)) {
                wrapper.ge(TestDriveInfo::getAppointmentDate, beginDate);
            }
            if (StringUtils.isNotEmpty(endDate)) {
                wrapper.le(TestDriveInfo::getAppointmentDate, endDate);
            }
        }

        // 4. 执行查询（传入 wrapper）
        return list(wrapper);
    }

    /**
     * 新增预约（有复杂业务逻辑，需要重写 MP 的 save 方法）
     *
     * @param testDriveInfo 新增对象
     * @return 结果
     */
    @Override
    public boolean save(TestDriveInfo testDriveInfo) {
        // 1.参数验证
        if (testDriveInfo == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.必填字段验证
        if (StringUtils.isEmpty(testDriveInfo.getCustomerName()) ||
                StringUtils.isEmpty(testDriveInfo.getCustomerContact()) ||
                testDriveInfo.getAppointmentModel() == null ||
                testDriveInfo.getAppointmentDate() == null) {
            throw new RuntimeException("必填字段不能为空");
        }

        // 3.手机号验证
        if (!RegexUtil.isPhoneLegal(testDriveInfo.getCustomerContact())) {
            throw new RuntimeException("手机号有误");
        }

        // 4.预约时间验证 --> 当前时间30分钟之后可以预约
        Date sysTime = DateUtil.changeDate(new Date(), Calendar.MINUTE, 30);
        if (testDriveInfo.getAppointmentDate().before(sysTime)) {
            throw new RuntimeException("预约时间不合法");
        }

        // 5.相同联系方式和预约时间只能预约一次
        LambdaQueryWrapper<TestDriveInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TestDriveInfo::getCustomerContact, testDriveInfo.getCustomerContact())
                .eq(TestDriveInfo::getAppointmentDate, testDriveInfo.getAppointmentDate());

        if (count(wrapper) > 0) {
            throw new RuntimeException("相同联系方式和预约时间只能预约一次");
        }

        // 6.同一天 相同车型+联系方式 只能预约一次
        // 清空之前的查询条件
        wrapper.clear();
        wrapper.eq(TestDriveInfo::getCustomerContact, testDriveInfo.getCustomerContact())
                .eq(TestDriveInfo::getLicensePlate, testDriveInfo.getLicensePlate());

        List<TestDriveInfo> list = list(wrapper);
        for (TestDriveInfo test : list) {
            if (DateUtil.isSameDay(test.getAppointmentDate(), testDriveInfo.getAppointmentDate())) {
                throw new RuntimeException("同天相同联系方式和预约时间只能预约一次");
            }
        }

        return super.save(testDriveInfo);
    }

    /**
     * 编辑功能（有复杂业务逻辑，需要重写 MP 的 updateById 方法）
     *
     * @param testDriveInfo 修改对象
     * @return 结果
     */
    @Override
    public boolean updateById(TestDriveInfo testDriveInfo) {
        // 参数验证
        if (testDriveInfo == null) {
            throw new RuntimeException("非法参数");
        }

        // 必填字段验证
        if (StringUtils.isEmpty(testDriveInfo.getCustomerName()) ||
                StringUtils.isEmpty(testDriveInfo.getCustomerContact()) ||
                testDriveInfo.getAppointmentModel() == null ||
                testDriveInfo.getAppointmentDate() == null) {
            throw new RuntimeException("必填字段不能为空");
        }

        // 手机号验证
        if (!RegexUtil.isPhoneLegal(testDriveInfo.getCustomerContact())) {
            throw new RuntimeException("非法参数");
        }

        // 预约时间验证
        Date sysTime = DateUtil.changeDate(new Date(), Calendar.MINUTE, 30);
        if (testDriveInfo.getAppointmentDate().before(sysTime)) {
            throw new RuntimeException("预约时间不合法");
        }

        // 相同联系方式和预约时间只能预约一次
        LambdaQueryWrapper<TestDriveInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TestDriveInfo::getCustomerContact, testDriveInfo.getCustomerContact())
                .eq(TestDriveInfo::getAppointmentDate, testDriveInfo.getAppointmentDate())
                // 排除当前记录
                .ne(TestDriveInfo::getId, testDriveInfo.getId());

        if (count(wrapper) > 0) {
            throw new RuntimeException("相同联系方式和预约时间只能预约一次");
        }

        // 同一天 相同车型+联系方式 只能预约一次
        wrapper.clear();
        wrapper.eq(TestDriveInfo::getCustomerContact, testDriveInfo.getCustomerContact())
                .eq(TestDriveInfo::getLicensePlate, testDriveInfo.getLicensePlate())
                // 排除当前记录
                .ne(TestDriveInfo::getId, testDriveInfo.getId());

        List<TestDriveInfo> list = list(wrapper);
        for (TestDriveInfo test : list) {
            if (DateUtil.isSameDay(test.getAppointmentDate(), testDriveInfo.getAppointmentDate())) {
                throw new RuntimeException("同天相同联系方式和预约时间只能预约一次");
            }
        }

        return super.updateById(testDriveInfo);
    }

    /**
     * 添加用户反馈（自定义接口，需要实现 Service 层对应方法）
     *
     * @param testDriveInfo 修改对象
     * @return 结果
     */
    @Override
    public int updateFeedback(TestDriveInfo testDriveInfo) {

        // 1.参数验证
        if (testDriveInfo == null) {
            throw new RuntimeException("非法参数");
        }

        // 2.必填字段验证
        if (StringUtils.isEmpty(testDriveInfo.getLicensePlate()) ||
                testDriveInfo.getActualStartTime() == null ||
                testDriveInfo.getActualEndTime() == null ||
                testDriveInfo.getCustomerRating() == null ||
                StringUtils.isEmpty(testDriveInfo.getCustomerFeedback())) {
            throw new RuntimeException("必填字段不能为空");
        }

        // 3.车牌验证
        if (!VehiclePlateNoUtil.isValidPlateNo(testDriveInfo.getLicensePlate())) {
            throw new RuntimeException("车牌有误");
        }

        // 4.评分合理化验证
        if (!(testDriveInfo.getCustomerRating() >= 1 && testDriveInfo.getCustomerRating() <= 10)) {
            throw new RuntimeException("分数要求在1到10之间");
        }

        // 5.开始时间校验：在预约时间后，在结束时间前，开始和结束时间间隔必须30分钟
        if (!testDriveInfo.getActualStartTime().after(testDriveInfo.getAppointmentDate())) {
            throw new RuntimeException("开始时间必须在预约时间之后");
        } else if (!testDriveInfo.getActualStartTime().before(testDriveInfo.getActualEndTime())) {
            throw new RuntimeException("结束时间必须在开始时间之后");
        } else if (!DateUtil.changeDate(testDriveInfo.getActualStartTime(), Calendar.MINUTE, 30)
                .before(testDriveInfo.getActualEndTime())) {
            throw new RuntimeException("试驾时间少于30分钟不能再次提交试驾反馈");
        }

        return baseMapper.updateFeedback(testDriveInfo);
    }
}
