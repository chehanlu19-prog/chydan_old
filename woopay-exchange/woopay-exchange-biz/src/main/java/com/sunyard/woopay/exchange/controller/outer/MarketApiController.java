package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.market.dto.req.user.PageReq;
import com.kuye.chydan.service.market.dto.req.user.UserAuthReq;
import com.kuye.chydan.service.market.dto.req.user.UserBindRedReq;
import com.kuye.chydan.service.market.dto.req.user.UserIncomeDetailReq;
import com.kuye.chydan.service.market.dto.req.user.UserIncomeReq;
import com.kuye.chydan.service.market.dto.req.user.UserPhoneReq;
import com.kuye.chydan.service.market.dto.req.user.UserScanReq;
import com.kuye.chydan.service.market.dto.req.user.WechatUserLoginReq;
import com.kuye.chydan.service.market.dto.resp.customer.FindRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.GetBestRedPacketRespDto;
import com.kuye.chydan.service.market.dto.resp.customer.ReceiveRedPacketResDto;
import com.kuye.chydan.service.market.dto.resp.settle.FreePayCommRespDto;
import com.kuye.chydan.service.market.dto.resp.user.UserLoginResp;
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
import com.sunyard.woopay.exchange.manager.market.WechatServerManager;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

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

	@Autowired
	private WechatServerManager wechatServerManager;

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

	@NewApiSign
	@PostMapping("order/query/isChydanNewCust")
	@Inner(value = false)
	public NewApiRespDto isChydanNewCust(@RequestBody NewApiReqDto<FindRedPacketParam> req) {
		log.info("查询用户下单次数入参:{}", JSON.toJSON(req));
		return packetManager.isChydanNewCust(req.getContent());
	}

	@Inner(value = false)
	@PostMapping(value = "market/settle/pay/notify")
	public void settlePayNotify(HttpServletResponse response, @RequestBody FreePayCommRespDto reqDto) {
		log.info("结算结果通知入参:{}", reqDto);
		 settleManager.settlePayNotify(response,reqDto);
	}

	@PostMapping("market/wxservercode/login")
	@ApiOperation("推广员静默")
	@Inner(value = false)
	public Rresult<UserLoginResp> userLogin(@RequestBody WechatUserLoginReq wxLoginReq) {
		log.info("推广员静默登录入参:{}", JSON.toJSON(wxLoginReq));
		return wechatServerManager.userLogin(wxLoginReq);

	}

	@PostMapping("market/wxservercode/query")
	@ApiOperation("查询推广员信息")
	@Inner(value = false)
	public Rresult userQuery(HttpServletRequest request) {
		log.info("查询推广员信息请求头信息:{}",JSON.toJSON(request.getHeader("chydanToken")));
		return wechatServerManager.getOne();

	}

	@PostMapping("market/wxservercode/getVerifyCode")
	@ApiOperation("获取手机验证码")
	@Inner(value = false)
	public Rresult getVerifyCode(@RequestBody UserPhoneReq req) {
		log.info("获取手机验证码:{}", JSON.toJSON(req));
		return wechatServerManager.sendSms(req);

	}

	@PostMapping("market/wxservercode/agreement")
	@ApiOperation("协议查询")
	@Inner(value = false)
	public Rresult agreement() {
		return wechatServerManager.getUserAgree();

	}

	@PostMapping("market/wxservercode/auth")
	@ApiOperation("灵活用工认证")
	@Inner(value = false)
	public Rresult auth(@RequestBody UserAuthReq req) {
		log.info("推广员灵活用工认证入参:{}", JSON.toJSON(req));
		return wechatServerManager.auth(req);

	}


	@PostMapping("market/wxservercode/bind")
	@ApiOperation("绑定空白红包码")
	@Inner(value = false)
	public Rresult bind(@RequestBody UserBindRedReq req) {
		log.info("推广员绑定空白红包码入参:{}", JSON.toJSON(req));
		return wechatServerManager.bindRedCode(req);
	}


	@PostMapping("market/wxservercode/get")
	@ApiOperation("领取红包码")
	@Inner(value = false)
	public Rresult get() {
		log.info("推广员领取生成码");
		return wechatServerManager.getRedCode();
	}


	@PostMapping("market/wxservercode/query/income")
	@ApiOperation("查看收益")
	@Inner(value = false)
	public Rresult queryIncome(@RequestBody UserIncomeReq req) {
		log.info("推广员查看收益入参:{}", JSON.toJSON(req));
		return wechatServerManager.getIncome(req);
	}

	@PostMapping("market/wxservercode/settle/list")
	@ApiOperation("结算明细查询")
	@Inner(value = false)
	public Rresult settleList(@RequestBody PageReq req) {
		log.info("结算明细查询入参:{}",JSON.toJSON(req));
		return wechatServerManager.settleList(req);
	}


	@PostMapping("market/wxservercode/wxconfig")
	@ApiOperation("微信配置信息获取")
	@Inner(value = false)
	public Rresult wxconfig(@RequestBody UserScanReq req) {
		log.info("微信配置信息获取入参:{}", JSON.toJSON(req));
		return wechatServerManager.wxconfig(req);
	}

	@PostMapping("market/wxservercode/query/income/detail")
	@ApiOperation("查看每天具体收益")
	@Inner(value = false)
	public Rresult incomeDetail(@RequestBody UserIncomeDetailReq req) {
		log.info("查看每天具体收益入参:{}", JSON.toJSON(req));
		return wechatServerManager.incomeDetail(req);
	}


}
