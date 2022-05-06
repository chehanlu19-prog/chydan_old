package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.entity.CrSubscribeRegInfo;
import com.sunyard.woopay.credit.manager.*;
import com.sunyard.woopay.credit.service.CrSubscribeRegInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description:授信额度管理Controller
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/cr")
@Api(value = "cr", tags = " 授信额度管理")
public class CreditQuotaController {

	@Autowired
    private CreditQuotaManager creditQuotaManager;

	@Autowired
    private RiskManager riskManager;

    @Autowired
	private NotifyManager notifyManager;

	@Autowired
	private RepaymentPlanManage repaymentPlanManage;

	@Autowired
	private SubscribeManager subscribeManager;

	@Autowired
	private CrSubscribeRegInfoService crSubscribeRegInfoService;

    /**
     * 用户授信信息查询
     *
     * @param req
     * @return
     */
    @ApiSign
    @Inner(value = false)
    @ApiOperation(value = "用户授信信息查询", notes = "用户授信信息查询")
    @PostMapping(value = "/user/quota/query")
    public ApiRespDto<CreditQuotaQueryRespDto> userCreditQuotaQuery(@RequestBody ApiReqDto<CreditQuotaQueryReqDto> req) {
        log.info("用户授信信息查询请求参数:{}", JSON.toJSON(req));
        return ApiRespDto.ok(creditQuotaManager.userCreditQuotaQuery(req.getContent()));
    }

    /**
     * 用户授信信息查询(内部)
     *
     * @param req
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "用户授信信息查询", notes = "用户授信信息查询")
    @PostMapping(value = "/inner/user/quota/query")
    public ResponseDto userCreditQuotaQuery(@RequestBody CreditQuotaQueryReqDto req) {
        log.info("用户授信信息查询请求参数:{}", JSON.toJSON(req));
		ResponseDto result = creditQuotaManager.userCreditQuotaQuery(req);
		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(result));
        return result;
    }

    /**
     * 客户订单风控
     *
     * @param req
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "客户订单风控", notes = "客户订单风控")
    @PostMapping(value = "/customer/order/risk")
    public ApiRespDto<CreditQuotaQueryRespDto> customerOrderRisk(@RequestBody ApiReqDto<CustomerOrderRiskReqDto> req) {
        log.info("客户订单风控请求参数:{}", JSON.toJSON(req));
        return ApiRespDto.ok(riskManager.customerOrderRisk(req.getContent()));
    }

    /**
     * 客户额度授信
     *
     * @param req
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "客户额度授信", notes = "客户额度授信")
    @PostMapping(value = "/customer/credit/quota")
    public R customerCreditQuota(@RequestBody CustomerCreditQuotaReqDto req) {
        log.info("客户额度授信请求参数:{}", JSON.toJSON(req));
        return creditQuotaManager.customerCreditQuota(req);
    }

    /**
     * 商户额度授信
     *
     * @param req
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "商户额度授信", notes = "商户额度授信")
    @PostMapping(value = "/merchant/credit/quota")
    public R merchantCreditQuota(@RequestBody MerchantCreditQuotaReqDto req) {
        log.info("商户额度授信请求参数:{}", JSON.toJSON(req));
        return creditQuotaManager.merchantCreditQuota(req);
    }

    /**
     * 额度变更
     * @param req
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "额度变更", notes = "额度变更")
    @PostMapping(value = "/change/quota")
    public R quotaChange(@RequestBody QuotaChangeReqDto req) {
        log.info("额度变更请求参数:{}", JSON.toJSON(req));
        return creditQuotaManager.quotaChange(req);
    }

	/**
	 * 客户借款申请
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户借款申请", notes = "客户借款申请")
	@PostMapping(value = "/customer/borrow/apply")
	public R borrowApply(@RequestBody CustBorrowApplyReqDto req) {
		log.info("客户借款申请请求参数:{}", JSON.toJSON(req));
		return creditQuotaManager.borrowApply(req);
	}

	/**
	 * 放款通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "放款通知", notes = "放款通知")
	@PostMapping(value = "/loan/notify")
	public R loanNotify(@RequestBody CustLoanNotifyReqDto req) {
		log.info("放款通知请求参数:{}", JSON.toJSON(req));
		return notifyManager.loanNotify(req);
	}

	/**
	 * 客户退款申请
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户退款申请", notes = "客户退款申请")
	@PostMapping(value = "/customer/refund/apply")
	public R custRefundApply(@RequestBody CustRefundApplyReqDto req) {
		log.info("商户退款通知请求参数:{}", JSON.toJSON(req));
		return notifyManager.custRefundApply(req);
	}

	/**
	 * 客户退款通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户退款通知", notes = "客户退款通知")
	@PostMapping(value = "/customer/refund/notify")
	public R custRefundNotify(@RequestBody CustRefundNotifyReqDto req) {
		log.info("客户退款通知请求参数:{}", JSON.toJSON(req));
		return notifyManager.custRefundNotify(req);
	}

	/**
	 * 商户退款通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户退款通知", notes = "商户退款通知")
	@PostMapping(value = "/merchant/refund/notify")
	public R mchRefundNotify(@RequestBody MchRefundNotifyReqDto req) {
		log.info("商户退款通知请求参数:{}", JSON.toJSON(req));
		return notifyManager.mchRefundNotify(req);
	}

	/**
	 * 还款时更新还款计划
	 */
	@Inner(value = false)
	@ApiOperation(value = "还款时更新还款计划", notes = "还款时更新还款计划")
	@PostMapping(value = "/repayment/plan/update")
	public R repaymentPlanUpdate(@RequestBody UpdatePaymentPlanReqDto reqDto) {
		log.info("还款时更新还款计划请求参数:{}", JSON.toJSON(reqDto));
		return notifyManager.repaymentPlanUpdate(reqDto);
	}

	/**
	 * 订阅通知
	 */
	@Inner(value = false)
	@ApiOperation(value = "订阅通知", notes = "订阅通知")
	@PostMapping(value = "/subscribe")
	public R subscribe(@RequestBody SubscribeReqDto reqDto) {
		log.info("订阅通知请求参数:{}", JSON.toJSON(reqDto));
		return subscribeManager.subscribe(reqDto);
	}


	/**
	 * 判断额度是否足够
	 */
	@Inner(value = false)
	@ApiOperation(value = "判断额度是否足够", notes = "判断额度是否足够")
	@PostMapping(value = "/quato/is/enough")
	public ResponseDto quatoIsEnough(@RequestBody QuatoIsEnoughReqDto reqDto) {
		log.info("判断额度是否足够请求参数:{}", JSON.toJSON(reqDto));
		return creditQuotaManager.quatoIsEnough(reqDto);
	}


	/**
	 * 可支付时更新订单信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "可支付时更新订单信息", notes = "可支付时更新订单信息")
	@PostMapping(value = "/update/orderInfo/before/pay")
	public R updateOrderInfoBeforePay(@RequestBody UpdateOrderInfoBeforePayReqDto reqDto) {
		log.info("可支付时更新订单信息请求参数:{}", JSON.toJSON(reqDto));
		return creditQuotaManager.updateOrderInfoBeforePay(reqDto);
	}


	/**
	 * 借款申请取消通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "借款申请取消通知", notes = "借款申请取消通知")
	@PostMapping(value = "/customer/borrow/cancel")
	public R borrowCancel(@RequestBody CustBorrowCancelReqDto req) {
		log.info("借款申请取消通知请求参数:{}", JSON.toJSON(req));
		return creditQuotaManager.borrowCancel(req);
	}

	/**
	 * 客户授信查询--提供给客户信息查询接口
	 *
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户授信查询", notes = "客户授信查询")
	@PostMapping(value = "/inner/user/customer/query")
	public ResponseDto customerCreditQuery(@RequestBody CreditQuotaQueryReqDto req) {
		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(req));
		ResponseDto result = creditQuotaManager.customerCreditQuery(req);
		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(result));
		return result;
	}

	/**
	 * 订阅通知查询
	 */
	@Inner(value = false)
	@ApiOperation(value = "订阅通知查询", notes = "订阅通知查询")
	@PostMapping(value = "/subscribe/query")
	public R<List<CrSubscribeRegInfo>> subscribeQuery(@RequestBody SubscribeQueryReqDto reqDto) {
		log.info("订阅通知查询请求参数:{}", JSON.toJSON(reqDto));
		return R.ok(crSubscribeRegInfoService.subscribeQuery(reqDto));
	}

	/**
	 * 客户还款通知资方
	 */
	@Inner(value = false)
	@ApiOperation(value = "客户还款通知资方", notes = "客户还款通知资方")
	@PostMapping(value = "/repayment/notify")
	public R repayNotifyFunder(@RequestBody UpdatePaymentPlanReqDto reqDto) {
		log.info("客户还款通知资方请求参数:{}", JSON.toJSON(reqDto));
		return notifyManager.repaymentNotify(reqDto);
	}

	/**
	 * 查询用户授信信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询用户授信信息", notes = "查询用户授信信息")
	@PostMapping(value = "/user/credit/query")
	public R userCreditQuery(@RequestBody UserCreditQueryReqDto reqDto) {
		log.info("查询用户授信信息请求参数:{}", JSON.toJSON(reqDto));
		return creditQuotaManager.userCreditQuery(reqDto);
	}
}
