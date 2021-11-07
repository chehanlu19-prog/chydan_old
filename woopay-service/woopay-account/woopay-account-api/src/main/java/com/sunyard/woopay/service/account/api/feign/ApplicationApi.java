package com.sunyard.woopay.service.account.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.account.dto.issue.open.*;
import com.sunyard.woopay.service.account.dto.issue.trade.*;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceAcctsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceAcctsQuerySysProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceAcctsQueryUserProvideReqDto;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(value = "woopay-account-biz")
public interface ApplicationApi {

	/**
	 * 手机号码验证
	 * @param userApplySmsCodeIssueReqDto
	 * @return
	 */
	@PostMapping("/account/apply/smscode")
	ResponseDto userApplySmsCode(@RequestBody UserApplySmsCodeIssueReqDto userApplySmsCodeIssueReqDto);

	/**
     * 用户进件申请
     * @param userApplyIssueReqDto
     * @return
     */
    @PostMapping("/account/apply/create")
    ResponseDto<UserApplyIssueRespDto> userApplication(@RequestBody UserApplyIssueReqDto userApplyIssueReqDto);


    /**
     * 进件结果查询
     * @param userApplyQueryIssueReqDto
     * @return
     */
    @PostMapping("/account/apply/query")
    ResponseDto queryUserApplication(@RequestBody UserApplyQueryIssueReqDto userApplyQueryIssueReqDto);

	/**
	 * 创建电子账簿
	 * @param balanceAcctsProvideReqDto
	 * @return
	 */
	@PostMapping("/balanceAccts")
	ResponseDto balanceAcctsCreate(@RequestBody BalanceAcctsProvideReqDto balanceAcctsProvideReqDto);

	/**
	 * 电子账簿查询(电子账簿 ID)
	 * @param balanceAcctsQuerySysProvideReqDto
	 * @return
	 */
	@PostMapping("/balanceAcctsSysQuery")
	ResponseDto balanceAcctsSysQuery(@RequestBody BalanceAcctsQuerySysProvideReqDto balanceAcctsQuerySysProvideReqDto);

	/**
	 * 电子账簿查询(用户 ID)
	 * @param balanceAcctsQueryUserProvideReqDto
	 * @return
	 */
	@PostMapping("/balanceAcctsOutQuery")
	ResponseDto balanceAcctsOutQuery(@RequestBody BalanceAcctsQueryUserProvideReqDto balanceAcctsQueryUserProvideReqDto);


	/**
	 * 担保下单交易
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/guarantee/receipt/combinedCreate")
	ResponseDto guaranteeOrderCreate(@RequestBody GuaranteeReceiptIssueReqDto issueReqDto, @RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 即时到账交易
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/immediate/receipt/combinedCreate")
	ResponseDto immediateOrderCreate(@RequestBody ImmediateReceiptIssueReqDto issueReqDto, @RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 担保交易确认
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/guarantee/confirm")
	ResponseDto guaranteeConfirm(@RequestBody GuaranteeConfirmIssueReqDto issueReqDto);


	/**
	 * 退款下账
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/refund/create")
	ResponseDto refundAccount(@RequestBody RefundIssueReqDto issueReqDto,@RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 下账状态查询
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/refund/query")
	ResponseDto queryAcctStatus(@RequestBody RefundQueryIssueReqDto issueReqDto, @RequestHeader(SecurityConstants.FROM_IN) String from);


	/**
	 * 用户进件结果轮询
	 * @return
	 */
	@PostMapping("/poll/account/apply/create")
	ResponseDto userApplication(@RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 支付记账结果轮询
	 * @return
	 */
	@PostMapping("/poll/acct/payment/query")
	ResponseDto acctPaymentQuery(@RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 退款下账结果轮询
	 * @return
	 */
	@PostMapping("/poll/acct/refund/query")
	ResponseDto acctRefundQuery(@RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 二级商户提现接口
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/withdrawals/create")
	ResponseDto create(@RequestBody WithdrawalsIssueReqDto issueReqDto);

	/**
	 * 提现查询
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/withdrawals/query")
	ResponseDto withdrawalsQuery(@RequestBody WithdrawalsQueryIssueReqDto issueReqDto);

	/**
	 * 二级商户提现统计
	 * @param date
	 * @return
	 */
	@PostMapping("/withdrawalsreport/tatistic")
	ResponseDto withdrawalStatistic(@RequestParam(value = "date") String date);

	/**
	 * 查询用户电子账簿
	 * @param issueReqDto
	 * @return
	 */
	@ApiOperation(value = "查询用户电子账簿", notes = "查询用户电子账簿")
	@PostMapping("/vbalanceacctinfo/queryBalance")
	R balanceQuery(@RequestBody BalanceQueryIssueReqDto issueReqDto);

	/**
	 * 用户进件结果轮询
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "用户进件结果轮询", notes = "用户进件结果轮询")
	@PostMapping("/poll/apply/query")
	R userApplyQueryJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 支付记账结果轮询
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "支付记账结果轮询", notes = "支付记账结果轮询")
	@PostMapping("/poll/acct/payment/query")
	R virtualAcctPayQueryJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 退款下账结果轮询
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "退款下账结果轮询", notes = "退款下账结果轮询")
	@PostMapping("/poll/acct/refund/query")
	R virtualAcctRefundQueryJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 手续费分账任务（及时到账交易）
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "手续费分账任务（及时到账交易）", notes = "手续费分账任务（及时到账交易）")
	@PostMapping("/poll/acct/allocation/immediate")
	R virtualAcctAllocationImmediateJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 手续费分账任务（担保下单交易）
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "手续费分账任务（担保下单交易）", notes = "手续费分账任务（担保下单交易）")
	@PostMapping("/poll/acct/allocation/guarantee")
	R virtualAcctAllocationGuaranteeJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 交易分账结果查询
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "交易分账结果查询", notes = "交易分账结果查询")
	@PostMapping("/poll/acct/allocation/query")
	R virtualAcctAllocationResultJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 资金到账定时划转任务（担保下单）
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "资金到账定时划转任务（担保下单）", notes = "资金到账定时划转任务（担保下单）")
	@PostMapping("/poll/acct/arrival/guarantee")
	R executeGuaranteeArrivalJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 资金到账定时划转任务（及时到账）
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "资金到账定时划转任务（及时到账）", notes = "资金到账定时划转任务（及时到账）")
	@PostMapping("/poll/acct/arrival/deposits")
	R executeDepositsArrivalJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 记账资金提现结果查询任务
	 * @param from
	 * @return
	 */
	@ApiOperation(value = "记账资金提现结果查询任务", notes = "记账资金提现结果查询任务")
	@PostMapping("/poll/acct/withdrawal/query")
	R withdrawalQueryJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据日期统计交易报表
	 * @param
	 * @return
	 */
	@ApiOperation(value = "担保结算统计任务", notes = "担保结算统计任务")
	@RequestMapping("/guaranteeconfirmstatistic/confirmStatictics")
	ResponseDto dealConfirmStatistics(@RequestHeader(SecurityConstants.FROM) String from,@RequestParam("lastDay") String lastDay);


	/**
	 * 交易授权码重置-验证码获取
	 * @param balanceSmsCodeIssueReqDto
	 * @return
	 */
	@PostMapping("/balance/resetPwd/smsCode")
	ResponseDto resetPwdSmsCode(@RequestBody BalanceSmsCodeIssueReqDto balanceSmsCodeIssueReqDto);

	/**
	 * 交易授权码重置
	 * @param balanceResetPwdIssueReqDto
	 * @return
	 */
	@PostMapping("/balance/resetPassword")
	ResponseDto resetPassword(@RequestBody BalanceResetPwdIssueReqDto balanceResetPwdIssueReqDto);

	/**
	 * 交易授权码修改
	 * @param balanceUpdatePwdIssueReqDto
	 * @return
	 */
	@PostMapping("/balance/updatePassword")
	ResponseDto updatePassword(@RequestBody BalanceUpdatePwdIssueReqDto balanceUpdatePwdIssueReqDto);

	/**
	 * 账户路由查询
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/account/route/query")
	ResponseDto accountRouteQuery(@RequestBody AcctRouteQueryIssueReqDto issueReqDto);

	/**
	 * 修改商户默认账户路由
	 * @param issueReqDto
	 * @return
	 */
	@PostMapping("/account/route/update")
	ResponseDto accountRouteUpdate(@RequestBody AcctRouteUpdateIssueReqDto issueReqDto);

	/**
	 * 轮询担保确认结果
	 * @param from
	 * @return
	 */
	@PostMapping("/poll/acct/guarantee/confirmQuery")
	R executeVirtualAcctConfirmQueryJob(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 电子账簿余额定时刷新
	 * @param from
	 * @return
	 */
	@PostMapping("/poll/acct/balance/query")
	R executeBalanceAmountUpdateJob(@RequestHeader(SecurityConstants.FROM) String from);
}
