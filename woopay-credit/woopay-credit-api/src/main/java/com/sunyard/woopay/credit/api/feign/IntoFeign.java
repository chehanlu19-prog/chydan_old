package com.sunyard.woopay.credit.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.*;
import com.sunyard.woopay.credit.entity.CrSubscribeRegInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author li.xiang
 * @date 2021-11-26 15:21:53
 */
@FeignClient(value = "woopay-credit-biz", contextId = "3")
public interface IntoFeign {
	/**
	 * 客户额度授信
	 *
	 * @return
	 */
	@PostMapping("/cr/customer/credit/quota")
	R customerCreditQuota(@RequestBody CustomerCreditQuotaReqDto req);

	/**
	 * 商户额度授信
	 *
	 * @return
	 */
	@PostMapping("/cr/merchant/credit/quota")
	R merchantCreditQuota(@RequestBody MerchantCreditQuotaReqDto req);

	/**
	 * 用户授信信息查询
	 *
	 * @return
	 */
	@PostMapping("/cr/user/quota/query")
	R userCreditQuotaQuery(@RequestBody ApiReqDto<CreditQuotaQueryReqDto> req);

	/**
	 * 借据还款计划查询(外部）
	 *
	 * @return
	 */
	@PostMapping("/credit/repayment/plan/query")
	R repaymentPlanQuery(@RequestBody ApiReqDto<RepaymentPlanReqDto> req);

	/**
	 * 借据还款计划查询(内部）
	 *
	 * @return
	 */
	@PostMapping("/credit/repayment/plan/query/inner")
	ResponseDto repaymentPlanQueryInner(@RequestBody RepaymentPlanReqDto req);

	/**
	 * 额度变更
	 *
	 * @return
	 */
	@PostMapping("/cr/change/quota")
	R quotaChange(@RequestBody QuotaChangeReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 用户授信信息查询(内部)
	 *
	 * @return
	 */
	@PostMapping("/cr/inner/user/quota/query")
	ResponseDto<CreditQuotaQueryRespDto> userCreditQuotaQuery(@RequestBody CreditQuotaQueryReqDto req);

	/**
	 * 客户借款申请
	 *
	 * @return
	 */
	@PostMapping("/cr/customer/borrow/apply")
	R borrowApply(@RequestBody CustBorrowApplyReqDto req);

	/**
	 * 支付结果通知
	 *
	 * @return
	 */
	@PostMapping("/cr/pay/result/notify")
	R payNotify(@RequestBody PayNotifyReqDto req);

	/**
	 * 放款通知
	 *
	 * @return
	 */
	@PostMapping("/cr/loan/notify")
	R loanNotify(@RequestBody CustLoanNotifyReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 客户退款申请
	 *
	 * @return
	 */
	@PostMapping("/cr/customer/refund/apply")
	R custRefundApply(@RequestBody CustRefundApplyReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 客户退款通知
	 *
	 * @return
	 */
	@PostMapping("/cr/customer/refund/notify")
	R custRefundNotify(@RequestBody CustRefundNotifyReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 客户还款通知
	 *
	 * @return
	 */
	@PostMapping("/cr/customer/repay/notify")
	R custRepaymentNotify(@RequestBody CustRepaymentNotifyReqDto req);

	/**
	 * 商户退款通知
	 *
	 * @return
	 */
	@PostMapping("/cr/merchant/refund/notify")
	R mchRefundNotify(@RequestBody MchRefundNotifyReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据还款计划编号查询还款计划
	 *
	 * @return
	 */
	@PostMapping("/credit/repayment/query/repayPlanId")
	R queryRepaymentById(@RequestParam("repayPlanId") String repayPlanId);


	/**
	 * 获取分期明细规则
	 *
	 * @return
	 */
	@PostMapping("/credit/getRuleContent")
	R getRuleContent();

	/**
	 * 计算分期规则
	 */
	@PostMapping("/credit/stage/cacl")
	R<CaclStageRuleRespDto> caclStageRule(@RequestBody CaclStageRuleReqDto req);

	/**
	 * 生成借据及还款计划
	 */
	@PostMapping("/credit/repayment/plan/create")
	R planCreat(@RequestBody RepaymentPlanCreateReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 还款更新借据及还款计划
	 */
	@PostMapping("/cr/repayment/plan/update")
	R repaymentPlanUpdate(@RequestBody UpdatePaymentPlanReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 还款通知资方
	 */
	@PostMapping("/cr/repayment/notify")
	R repayNotifyFunder(@RequestBody UpdatePaymentPlanReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 订阅通知
	 */
	@PostMapping("/cr/subscribe")
	R subscribe(@RequestBody SubscribeReqDto reqDto);

	/**
	 * 查询14天内的待还款还款计划
	 */
	@PostMapping("/credit/repayment/within/14days")
	R repayPlanQueryWithin14Days();

	/**
	 * 退款成功
	 */
	@PostMapping("/credit/repayment/refund")
	R refund(@RequestBody RefundReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 判断额度是否足够
	 */
	@PostMapping("/cr/quato/is/enough")
	ResponseDto<QuatoIsEnoughRespDto> quatoIsEnough(@RequestBody QuatoIsEnoughReqDto reqDto);


	/**
	 * 可支付时更新订单信息
	 */
	@PostMapping("/cr/update/orderInfo/before/pay")
	R<UpdateOrderInfoBeforePayRespDto> updateOrderInfoBeforePay(@RequestBody UpdateOrderInfoBeforePayReqDto reqDto);

	/**
	 * 风控支用接口
	 */
	@PostMapping("/credit/risk/spend")
	R<RiskSpendRespDto> riskSpend(@RequestBody RiskSpendReqDto reqDto);

	/**
	 * 借款申请取消通知
	 *
	 * @return
	 */
	@PostMapping("/cr/customer/borrow/cancel")
	R borrowCancel(@RequestBody CustBorrowCancelReqDto req, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 风控支用接口
	 */
	@PostMapping("/credit/risk")
	R<RiskInterfaceRespDto> risk(@RequestBody RiskInterfaceReqDto reqDto);

	/**
	 * 客户授信查询--提供给客户信息查询接口
	 *
	 * @return
	 */
	@PostMapping("/cr/inner/user/customer/query")
	ResponseDto<CreditQuotaQueryRespDto> customerCreditQuery(@RequestBody CreditQuotaQueryReqDto req);

	/**
	 * 新增客户操作流水日志
	 *
	 * @return
	 */
	@PostMapping("/credit/risk/customer/operate")
	R custOperate(@RequestBody CustOperateLogReqDto req);

	/**
	 * 查询订阅通知
	 */
	@PostMapping("/cr/subscribe/query")
	R<List<CrSubscribeRegInfo>> subscribeQuery(@RequestBody SubscribeQueryReqDto reqDto);

	/**
	 * 查询客户操作流水日志
	 *
	 * @return
	 */
	@PostMapping("/credit/risk/customer/operate/query")
	R<List> queryOperate(@RequestBody CustOperateLogReqDto req);

	/**
	 * 查询用户授信信息
	 */
	@PostMapping("/cr/user/credit/query")
	R<UserCreditQueryRespDto> userCreditQuery(@RequestBody UserCreditQueryReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询订单/还款计划是否提前还款
	 */
	@PostMapping("/credit/repayment/early/repay")
	R<EarlyRepayRespDto> earlyRepay(@RequestBody EarlyRepayReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 获取小程序跳转链接
	 *
	 * @return
	 */
	@PostMapping("/wechat/linkUrl")
	R<String> getLinkUrl(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 保证金变动通知
	 *
	 * @return
	 */
	@PostMapping(value = "/funder/deposit/notify/inner")
	R<ResultRespDto> depositChangeNotify(@RequestBody ApiReqDto<DepositNotifyReqDto> reqDto,
										 @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 保证金-资方收买撤销通知
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping(value = "/funder/deposit/cancel/notify/inner")
	R<ResultRespDto> depositCancelNotify(@RequestBody ApiReqDto<DepositCancelNotifyReqDto> reqDto,
										 @RequestHeader(SecurityConstants.FROM) String from);
}
