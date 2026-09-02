package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusSickLeave;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BusSickLeaveMapper extends BaseMapper<BusSickLeave> {

    /**
     * 批量逻辑删除病假单
     *
     * @param ids 病假单id集合
     * @return 删除数量
     */
    int deleteSickLeaveByIds(@Param("ids") Long[] ids);

    /**
     * 根据审批人昵称查询我的已办病假单列表
     *
     * @param userNickName 用户昵称
     * @return 病假单列表
     */
    List<BusSickLeave> selectSickLeaveDoneListByNickName(@Param("userNickName") String userNickName);
}
