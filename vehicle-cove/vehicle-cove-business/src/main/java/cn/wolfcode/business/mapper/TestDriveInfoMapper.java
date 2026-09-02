package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.TestDriveInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;


import java.util.List;


public interface TestDriveInfoMapper extends BaseMapper<TestDriveInfo> {
    /**
     *  查询列表
     * @param testDriveInfo 查询对象
     * @return 列表
     */
    /*List<TestDriveInfo> selectDriveInfoList(TestDriveInfo testDriveInfo);*/

    /**
     *  修改用户反馈
     * @param testDriveInfo 修改对象
     * @return 结果
     */
    int updateFeedback(TestDriveInfo testDriveInfo);
}
