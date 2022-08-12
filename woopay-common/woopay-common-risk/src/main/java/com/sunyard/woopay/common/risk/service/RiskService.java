package com.sunyard.woopay.common.risk.service;


import com.sunyard.woopay.common.risk.dto.req.RiskInterfaceReqDto;
import com.sunyard.woopay.common.risk.dto.resp.RiskInterfaceRespDto;

/**
 * @Description 风控
 * @Author ali.lv
 * @Date 2022/07/05 16:44
 * @Version 1.0
 */
public interface RiskService {

    /**
     * 风控
     * @return
     */
	RiskInterfaceRespDto risk(RiskInterfaceReqDto riskReqDto);

}
