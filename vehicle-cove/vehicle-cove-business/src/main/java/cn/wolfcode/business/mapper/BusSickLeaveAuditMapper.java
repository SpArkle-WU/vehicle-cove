package cn.wolfcode.business.mapper;

import cn.wolfcode.business.domain.BusSickLeaveAudit;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BusSickLeaveAuditMapper extends BaseMapper<BusSickLeaveAudit> {

    /**
     * 根据病假单id查询审核记录
     *
     * @param sickLeaveId 病假单id
     * @return 审核记录
     */
    BusSickLeaveAudit selectBySickLeaveId(Long sickLeaveId);
}
