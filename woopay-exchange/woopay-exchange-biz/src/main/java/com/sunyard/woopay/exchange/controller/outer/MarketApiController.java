package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.market.dto.resp.customer.QueryRedPacketRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.exchange.dto.market.OrderRedPacketParam;
import com.sunyard.woopay.exchange.manager.market.RedPacketManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @version 1.0
 * @Description 营销中心
 * @Author lvzhen
 * @Date 2023/02/22 11:19:11
 */
@Slf4j
@RequestMapping(value = "/exchange/")
@RestController
public class MarketApiController {

	@Resource
	RedPacketManager packetManager;


	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "market/getRedPacket")
	public ApiRespDto<QueryRedPacketRespDto> getRedPacket(@RequestBody ApiReqDto<OrderRedPacketParam> reqDto) {
		log.info("获取用户红包入参:{}", JSON.toJSON(reqDto));
		return packetManager.queryRedPacket(reqDto.getContent());
	}

	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "market/findRedPacket")
	public ApiRespDto<QueryRedPacketRespDto> findRedPacket(@RequestBody ApiReqDto<OrderRedPacketParam> reqDto) {
		log.info("我的券包查询红包入参:{}", JSON.toJSON(reqDto));
		return packetManager.findRedPacket(reqDto.getContent());
	}


}
