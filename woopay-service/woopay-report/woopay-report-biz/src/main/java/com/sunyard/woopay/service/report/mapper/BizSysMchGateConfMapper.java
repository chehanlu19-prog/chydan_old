package com.sunyard.woopay.service.report.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.report.entity.BizSysMchGateConf;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BizSysMchGateConfMapper extends WoopayBaseMapper<BizSysMchGateConf> {

    @Select("select DISTINCT b.chn_type,a.gate_bank_id from biz_sys_mch_gate_conf a left join biz_sys_gate_bank_info b " +
            "on a.gate_bank_id = b.gate_bank_id " +
            "where a.biz_sys_id=#{bizSysId} and b.biz_type=#{bizType} and a.app_type=#{appType} and b.status='N' and a.status = 'N' ORDER BY gate_bank_id ASC")
    List<Map<String,String>> getBizSysMchGateConf(@Param("bizSysId") String bizSysId, @Param("bizType") String bizType, @Param("appType") String appType);

}

