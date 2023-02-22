package com.sunyard.woopay.exchange.manager.market;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.market.dto.req.customer.QueryRedPacketReqDto;
import com.kuye.chydan.service.market.dto.resp.customer.QueryRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.RedPacketRespDto;
import com.kuye.chydan.service.market.feign.ChydanMarketFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.exchange.dto.market.OrderRedPacketParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/8/23 9:12
 */
@Slf4j
@Service
public class RedPacketManager {


	@Autowired(required = false)
	private ChydanMarketFeign chydanMarketFeign;


	/**
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto<QueryRedPacketRespDto> findRedPacket(OrderRedPacketParam reqDto) {

		QueryRedPacketReqDto packetReqDto = new QueryRedPacketReqDto();
		packetReqDto.setCustomerId(reqDto.getCustomerId());
		log.info("开始向营销中心查询（我的券包）用户红包入参：{}", reqDto);
		SingleResponse<RedPacketRespDto> response = chydanMarketFeign.findRedPacket(packetReqDto, SecurityConstants.FROM_IN);
		log.info("开始向营销中心查询（我的券包）用户红包出参：{}", response);
		if (response.isSuccess()) {
			return ApiRespDto.success(ResponseDto.successResp(response.getData()));
		}
		return ApiRespDto.success();
	}

	/**
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto<QueryRedPacketRespDto> queryRedPacket(OrderRedPacketParam reqDto) {

		QueryRedPacketReqDto packetReqDto = BeanUtils.copyProperties(reqDto, QueryRedPacketReqDto.class);
		log.info("开始向营销中心获取用户红包入参：{}", reqDto);
		SingleResponse<QueryRedPacketRespDto> response = chydanMarketFeign.queryRedPacket(packetReqDto, SecurityConstants.FROM_IN);
		log.info("开始向营销中心获取用户红包出参：{}", response);
		if (response.isSuccess()) {
			return ApiRespDto.success(ResponseDto.successResp(response.getData()));
		}
		return ApiRespDto.success();
	}


}
