package com.sunyard.woopay.exchange.manager.market;

import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.market.dto.req.customer.*;
import com.kuye.chydan.service.market.dto.resp.customer.FindRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.GetBestRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.ReceiveRedPacketResDto;
import com.kuye.chydan.service.market.feign.ChydanMarketFeign;
import com.kuye.chydan.service.order.dto.req.QueryMchDisReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.exchange.dto.market.AdjustResultReqParam;
import com.sunyard.woopay.exchange.dto.market.FindRedPacketParam;
import com.sunyard.woopay.exchange.dto.market.OrderRedPacketParam;
import com.sunyard.woopay.exchange.dto.market.ReceiveRedPacketParam;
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

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;


	/**
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<ReceiveRedPacketResDto> receiveRedPacket(ReceiveRedPacketParam reqDto) {

		ReceiveRedPacketReqDto packetReqDto = BeanUtils.copyProperties(reqDto, ReceiveRedPacketReqDto.class);
		log.info("开始向营销中心领取红包入参：{}", reqDto);
		try {
			Rresult<ReceiveRedPacketResDto> response = chydanMarketFeign.receiveRedPacket(packetReqDto, SecurityConstants.FROM_IN);
			log.info("开始向营销中心领取红包出参：{}", response);
			if (response.isSuccess()) {
				return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
			} else {
				return NewApiRespDto.fail(response.getCode(), response.getMsg());
			}
		} catch (Exception e) {
			log.error("营销中心领取红包 error:{}", e.getMessage());
			return NewApiRespDto.fail(ResultCode.FAIL.getCode(), e.getMessage());
		}
	}

	/**
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<FindRedPacketRespDto> findRedPacket(FindRedPacketParam reqDto) {

		try {
			FindRedPacketReqDto packetReqDto = BeanUtils.copyProperties(reqDto, FindRedPacketReqDto.class);
			log.info("开始向营销中心查询（我的券包）用户红包入参：{}", reqDto);
			Rresult<FindRedPacketRespDto> response = chydanMarketFeign.findRedPacket(packetReqDto, SecurityConstants.FROM_IN);
			log.info("开始向营销中心查询（我的券包）用户红包出参：{}", response);
			if (response.isSuccess()) {
				return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
			}
		} catch (Exception e) {
			log.error("查询（我的券包）用户红包 error:{}", e.getMessage());
		}
		return NewApiRespDto.success();
	}

	/**
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto adjustResult(AdjustResultReqParam reqDto) {

		AdjustResultReqDto packetReqDto = BeanUtils.copyProperties(reqDto, AdjustResultReqDto.class);
		log.info("开始向营销中心登记用户红包入参：{}", reqDto);
		try {
			Rresult response = chydanMarketFeign.adjustResult(packetReqDto, SecurityConstants.FROM_IN);
			log.info("开始向营销中心登记用户红包出参：{}", response);
		} catch (Exception e) {
			log.error("营销中心登记用户红包 error:{}", e.getMessage());
		}

		return NewApiRespDto.success();
	}

	/**
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<GetBestRedPacketRespDto> getBestRedPacket(OrderRedPacketParam reqDto) {


		GetBestRedPacketReqDto packetReqDto = BeanUtils.copyProperties(reqDto, GetBestRedPacketReqDto.class);
		log.info("开始向营销中心获取用户红包入参：{}", reqDto);
		try {
			Rresult<GetBestRedPacketRespDto> response = chydanMarketFeign.getBestRedPacket(packetReqDto, SecurityConstants.FROM_IN);
			log.info("开始向营销中心获取用户红包出参：{}", response);
			if (response.isSuccess()) {
				return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
			}
		} catch (Exception e) {
			log.error("营销中心获取用户红包 error:{}", e.getMessage());
		}
		return NewApiRespDto.success();
	}


	/**
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<Integer> isChydanNewCust(FindRedPacketParam reqDto) {

		log.info("开始向营销中心获取查询用户下单次数入参：{}", reqDto);
		try {
			QueryMchDisReqDto queryMchDisReqDto = BeanUtils.copyProperties(reqDto, QueryMchDisReqDto.class);
			SingleResponse<Integer> response = orderFeign.isChydanNewCust(queryMchDisReqDto, SecurityConstants.FROM_IN);
			log.info("开始向营销中心获取查询用户下单次数出参：{}", response);
			if (response.isSuccess()) {
				return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
			}
		} catch (Exception e) {
			log.error("营销中心获取用户红包 error:{}", e.getMessage());
		}
		return NewApiRespDto.success();
	}

}
