package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.market.dto.resp.customer.QueryRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.ReceiveRedPacketResDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.market.DiscountReqParam;
import com.sunyard.woopay.exchange.dto.market.OrderRedPacketParam;
import com.sunyard.woopay.exchange.dto.market.ReceiveRedPacketParam;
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

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "market/receiveRedPacket")
	public NewApiRespDto<ReceiveRedPacketResDto> receiveRedPacket(@RequestBody NewApiReqDto<ReceiveRedPacketParam> reqDto) {
		log.info("领取用户红包入参:{}", JSON.toJSON(reqDto));
		return packetManager.receiveRedPacket(reqDto.getContent());
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "market/getRedPacket")
	public NewApiRespDto<QueryRedPacketRespDto> getRedPacket(@RequestBody NewApiReqDto<OrderRedPacketParam> reqDto) {
		log.info("使用用户红包入参:{}", JSON.toJSON(reqDto));
		return packetManager.queryRedPacket(reqDto.getContent());
	}


	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/market/usedAdjust")
	public NewApiRespDto usedRedPacket(@RequestBody NewApiReqDto<DiscountReqParam> reqDto) {
		log.info("用户使用红包结果入参:{}", JSON.toJSON(reqDto));
		return packetManager.usedRedPacket(reqDto.getContent());
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "market/findRedPacket")
	public NewApiRespDto<QueryRedPacketRespDto> findRedPacket(@RequestBody NewApiReqDto<OrderRedPacketParam> reqDto) {
		log.info("我的券包查询红包入参:{}", JSON.toJSON(reqDto));
		return packetManager.findRedPacket(reqDto.getContent());
	}


}
