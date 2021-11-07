package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsDeleteProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.SettleAcctsQueryUserProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.settleAccts.res.SettleAcctRes;
import com.sunyard.woopay.service.merchant.manager.service.SettleAcctsService;
import com.unionpay.upyzt.resp.SettleAcctDeleteResp;
import com.unionpay.upyzt.resp.SettleAcctListResp;
import com.unionpay.upyzt.resp.SettleAcctResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 15:57
 */
@Slf4j
public class SettleAcctsController {
	@Autowired
	private SettleAcctsService settleAcctsService;

	//	新增绑定账户
	@Inner(false)
	@PostMapping("/settleAccts")
	public ResponseDto<SettleAcctRes> settleAccts(@RequestBody SettleAcctsProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return settleAcctsService.settleAccts(req);
	}

	//	绑定账户查询（绑定账户编号）
	@Inner(false)
	@PostMapping("/settleAcctsSysQuery")
	public ResponseDto<SettleAcctResp> settleAcctsSysQuery(@RequestBody SettleAcctsQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return settleAcctsService.settleAcctsSysQuery(req);
	}
	//	绑定账户查询（平台订单号）
//	@Inner(false)
//	@PostMapping("/settleAcctsOutQuery")
//	public ResponseDto<SettleAcctResp> settleAcctsOutQuery(@RequestBody SettleAcctsQueryReq req){
//		return settleAcctsService.settleAcctsOutQuery(req);
//	}

	//	绑定账户查询（绑定账户编号）
	@Inner(false)
	@PostMapping("/settleAcctsUserIdQuery")
	public ResponseDto<SettleAcctListResp> settleAcctsUserIdQuery(@RequestBody SettleAcctsQueryUserProvideReqDto req){
		return settleAcctsService.settleAcctsUserIdQuery(req);
	}
	//	删除绑定账户
	@Inner(false)
	@PostMapping("/settleAcctsDelete")
	public ResponseDto<SettleAcctDeleteResp> settleAcctsDelete(@RequestBody SettleAcctsDeleteProvideReqDto req){
		return settleAcctsService.settleAcctsDelete(req);
	}
}
