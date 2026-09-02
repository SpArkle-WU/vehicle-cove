package cn.wolfcode.business.service;

import cn.wolfcode.business.domain.TestDriveInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ITestDriveInfoService extends IService<TestDriveInfo> {

    /**
     *  查询列表 自定义列表查询（支持日期范围筛选）,需要自己写接口(service)
     * @param testDriveInfo 查询对象
     * @return 结果
     */
    List<TestDriveInfo> selectDriveInfoList(TestDriveInfo testDriveInfo);

    /**
     *  添加用户反馈 自定义反馈更新（只更新部分字段）,需要自己写接口(service + mapper)
     * @param testDriveInfo 修改对象
     * @return 结果
     */
    int updateFeedback(TestDriveInfo testDriveInfo);
}
