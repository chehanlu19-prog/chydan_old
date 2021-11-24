package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.manager.CreditQuotaManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**授信额度管理Controller
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/cr")
@Api(value = "cr", tags = " 授信额度管理")
public class CreditQuotaController {

	private CreditQuotaManager creditQuotaManager;
	/**
	 * 用户授信信息查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "用户授信信息查询", notes = "用户授信信息查询")
	@PostMapping( value = "/user/quota/query" )
	public ApiRespDto<CreditQuotaQueryRespDto> userCreditQuotaQuery(@RequestBody ApiReqDto<CreditQuotaQueryReqDto> req) {
		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(creditQuotaManager.userCreditQuotaQuery(req.getBizContent()));
	}
	/**
	 * 客户订单风控
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户订单风控", notes = "客户订单风控")
	@PostMapping( value = "/customer/order/risk" )
	public ApiRespDto<CreditQuotaQueryRespDto> customerOrderRisk(@RequestBody ApiReqDto<CustomerOrderRiskReqDto> req) {
		log.info("客户订单风控请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(creditQuotaManager.customerOrderRisk(req.getBizContent()));
	}
	/**
	 * 客户额度授信
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户额度授信", notes = "客户额度授信")
	@PostMapping( value = "/customer/credit/quota" )
	public R customerCreditQuota(@RequestBody CustomerCreditQuotaReqDto req) {
		log.info("客户额度授信请求参数:{}", JSON.toJSON(req));
		return R.ok(creditQuotaManager.customerCreditQuota(req));
	}

	/**
	 * 商户额度授信
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户额度授信", notes = "商户额度授信")
	@PostMapping( value = "/merchant/credit/quota" )
	public R merchantCreditQuota(@RequestBody MerchantCreditQuotaReqDto req) {
		log.info("商户额度授信请求参数:{}", JSON.toJSON(req));
		return R.ok(creditQuotaManager.merchantCreditQuota(req));
	}

	/**
	 * 授信额度通知资金方
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "授信额度通知资金方", notes = "授信额度通知资金方")
	@PostMapping( value = "/quota/notify/funder" )
	public R quotaNotifyFunder(@RequestBody QuotaNotifyFunderReqDto req) {
		log.info("授信额度通知资金方请求参数:{}", JSON.toJSON(req));
		return R.ok(creditQuotaManager.quotaNotifyFunder(req));
	}

	/**
	 * 额度变动通知资金方
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "额度变动通知资金方", notes = "额度变动通知资金方")
	@PostMapping( value = "/quota/change/notify" )
	public R quotaChangeNotifyFunder(@RequestBody QuotaChangeNotifyFunderReqDto req) {
		log.info("额度变动通知资金方请求参数:{}", JSON.toJSON(req));
		return R.ok(creditQuotaManager.quotaChangeNotifyFunder(req));
	}

	/**
	 * 额度变更
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "额度变更", notes = "额度变更")
	@PostMapping( value = "/change/quota" )
	public R merchantCreditQuota(@RequestBody QuotaChangeReqDto req) {
		log.info("额度变更请求参数:{}", JSON.toJSON(req));
		return R.ok(creditQuotaManager.quotaChange(req));
	}

}
