package com.sunyard.woopay.exchange.controller.outer;

import cn.hutool.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.market.dto.resp.customer.FindRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.GetBestRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.ReceiveRedPacketResDto;
import com.kuye.chydan.service.market.dto.resp.settle.FreePayCommRespDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.market.AdjustResultReqParam;
import com.sunyard.woopay.exchange.dto.market.FindRedPacketParam;
import com.sunyard.woopay.exchange.dto.market.OrderRedPacketParam;
import com.sunyard.woopay.exchange.dto.market.ReceiveRedPacketParam;
import com.sunyard.woopay.exchange.manager.market.RedPacketManager;
import com.sunyard.woopay.exchange.manager.market.SettleManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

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

	@Autowired
	private SettleManager settleManager;

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "market/redpacket/receive")
	public NewApiRespDto<ReceiveRedPacketResDto> receiveRedPacket(@RequestBody NewApiReqDto<ReceiveRedPacketParam> reqDto) {
		log.info("领取用户红包入参:{}", JSON.toJSON(reqDto));
		reqDto.validateParam();
		return packetManager.receiveRedPacket(reqDto.getContent());
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "market/redpacket/getbest")
	public NewApiRespDto<GetBestRedPacketRespDto> getbest(@RequestBody NewApiReqDto<OrderRedPacketParam> reqDto) {
		log.info("使用用户红包入参:{}", JSON.toJSON(reqDto));
		reqDto.validateParam();
		return packetManager.getBestRedPacket(reqDto.getContent());
	}


	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/market/redpacket/adjust/result")
	public NewApiRespDto adjustResult(@RequestBody NewApiReqDto<AdjustResultReqParam> reqDto) {
		log.info("用户使用红包结果入参:{}", JSON.toJSON(reqDto));
		reqDto.validateParam();
		return packetManager.adjustResult(reqDto.getContent());
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "market/redpacket/find")
	public NewApiRespDto<FindRedPacketRespDto> findRedPacket(@RequestBody NewApiReqDto<FindRedPacketParam> reqDto) {
		log.info("我的券包查询红包入参:{}", JSON.toJSON(reqDto));
		reqDto.validateParam();
		return packetManager.findRedPacket(reqDto.getContent());
	}

	@Inner(value = false)
	@PostMapping(value = "market/settle/pay/notify")
	public String settlePayNotify(HttpServletRequest request, @RequestBody FreePayCommRespDto reqDto) {
		log.info("结算支付结果通知入参:{}", reqDto);
		return settleManager.settlePayNotify(reqDto);
	}

	@Inner(value = false)
	@PostMapping(value = "market/settle/refund/notify")
	public String settleRefundNotify(HttpServletRequest request, @RequestBody FreePayCommRespDto reqDto) {
		log.info("结算退款结果通知入参:{}", reqDto);
		return settleManager.settleRefundNotify(reqDto);
	}

}
