package com.sunyard.woopay.service.merchant.manager.controller.v1;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.*;
import com.sunyard.woopay.service.merchant.manager.service.TransactionService;
import com.unionpay.upyzt.resp.DepositResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Deprecated
@Slf4j
@RestController
public class TransactionController {
	@Autowired
	private TransactionService transactionService;
//	支付充值
	@RequestMapping("/deposits")
	public ResponseDto<DepositResp> deposits(@RequestBody DepositsReq depositsReq){
		return transactionService.deposits(depositsReq);
	}
//	支付充值订单查询（系统订单号）
	@RequestMapping("/depositsSysQuery")
	public ResponseDto<DepositResp> depositsSysQuery(@RequestBody DepositsSysQueryReq depositsSysQueryReq){
		return transactionService.depositsSysQuery(depositsSysQueryReq);
	}
//	支付充值订单查询（平台订单号）
	@RequestMapping("/depositsOutQuery")
	public ResponseDto<DepositResp> depositsOutQuery(@RequestBody DepositsOutQueryReq depositsOutQueryReq){
		return transactionService.depositsOutQuery(depositsOutQueryReq);
	}

//	提现创建
	@RequestMapping("/withdrawals")
	public ResponseDto<DepositResp> withdrawals(@RequestBody WithdrawalsReq withdrawalsReq){
		return transactionService.withdrawals(withdrawalsReq);
	}
//	提现订单查询（系统订单号）
	@RequestMapping("/withdrawalsSysQuery")
	public ResponseDto<DepositResp> withdrawalsSysQuery(@RequestBody WithdrawalsSysQueryReq withdrawalsSysQueryReq){
		return transactionService.withdrawalsSysQuery(withdrawalsSysQueryReq);
	}
//	提现订单查询（平台订单号）
	@RequestMapping("/withdrawalsOutQuery")
	public ResponseDto<DepositResp> withdrawalOutQuer(@RequestBody WithdrawalsOutQueryReq withdrawalsOutQueryReq){
		return transactionService.withdrawalOutQuer(withdrawalsOutQueryReq);
	}

	//	消费（转账）
	@RequestMapping("/payments")
	public ResponseDto<DepositResp> payments(@RequestBody PaymentsReq paymentsReq){
		return transactionService.payments(paymentsReq);
	}
	//	消费订单查询（系统订单号）
	@RequestMapping("/paymentsSysQuery")
	public ResponseDto<DepositResp> paymentsSysQuery(@RequestBody PaymentsSysQueryReq paymentsSysQueryReq){
		return transactionService.paymentsSysQuery(paymentsSysQueryReq);
	}
	//	消费订单查询（平台订单号）
	@RequestMapping("/paymentsOutQuer")
	public ResponseDto<DepositResp> paymentsOutQuer(@RequestBody PaymentsOutQueryReq paymentsOutQueryReq){
		return transactionService.paymentsOutQuer(paymentsOutQueryReq);
	}

	//	担保下单
	@RequestMapping("/guaranteePayments")
	public ResponseDto<DepositResp> guaranteePayments(@RequestBody GuaranteePaymentsReq guaranteePaymentsReq){
		return transactionService.guaranteePayments(guaranteePaymentsReq);
	}
	//	担保下单订单查询（系统订单号）
	@RequestMapping("/guaranteePaymentsSysQuery")
	public ResponseDto<DepositResp> guaranteePaymentsSysQuery(@RequestBody GuaranteePaymentsSysQueryReq guaranteePaymentsSysQueryReq){
		return transactionService.guaranteePaymentsSysQuery(guaranteePaymentsSysQueryReq);
	}
	//	担保下单订单查询（平台订单号）
	@RequestMapping("/guaranteePaymentsOutQuery")
	public ResponseDto<DepositResp> guaranteePaymentsOutQuer(@RequestBody GuaranteePaymentsOutQueryReq guaranteePaymentsOutQueryReq){
		return transactionService.guaranteePaymentsOutQuer(guaranteePaymentsOutQueryReq);
	}

	//	担保确认
	@RequestMapping("/guaranteeConfirms")
	public ResponseDto<DepositResp> guaranteeConfirms(@RequestBody GuaranteeConfirmsReq guaranteeConfirmsReq){
		return transactionService.guaranteeConfirms(guaranteeConfirmsReq);
	}
	//	担保确认查询（系统订单号）
	@RequestMapping("/guaranteeConfirmsSysQuery")
	public ResponseDto<DepositResp> guaranteeConfirmsSysQuery(@RequestBody GuaranteeConfirmsSysQueryReq guaranteeConfirmsSysQueryReq){
		return transactionService.guaranteeConfirmsSysQuery(guaranteeConfirmsSysQueryReq);
	}
	//	担保确认查询（平台订单号）
	@RequestMapping("/guaranteeConfirmsOutQuery")
	public ResponseDto<DepositResp> guaranteeConfirmsOutQuer(@RequestBody GuaranteeConfirmsOutQueryReq guaranteeConfirmsOutQueryReq){
		return transactionService.guaranteeConfirmsOutQuer(guaranteeConfirmsOutQueryReq);
	}

	//	分账创建
	@RequestMapping("/allocations")
	public ResponseDto<DepositResp> allocations(@RequestBody AllocationsReq allocationsReq){
		return transactionService.allocations(allocationsReq);
	}
	//	分账订单查询（系统订单号）
	@RequestMapping("/allocationsSysQuery")
	public ResponseDto<DepositResp> allocationsSysQuery(@RequestBody AllocationsSysQueryReq allocationsSysQueryReq){
		return transactionService.allocationsSysQuery(allocationsSysQueryReq);
	}
	//	分账订单查询（平台订单号）
	@RequestMapping("/allocationsOutQuery")
	public ResponseDto<DepositResp> allocationsOutQuer(@RequestBody AllocationsOutQueryReq allocationsOutQueryReq){
		return transactionService.allocationsOutQuer(allocationsOutQueryReq);
	}
	//	分账子订单查询（系统订单号）
	@RequestMapping("/allocationsTransfersSysQuery")
	public ResponseDto<DepositResp> allocationsTransfersSysQuery(@RequestBody AllocationsTransfersSysQueryReq allocationsTransfersSysQueryReq){
		return transactionService.allocationsTransfersSysQuery(allocationsTransfersSysQueryReq);
	}

	//	分账创建
	@RequestMapping("/refunds")
	public ResponseDto<DepositResp> refunds(@RequestBody RefundsReq refundsReq){
		return transactionService.refunds(refundsReq);
	}
	//	分账订单查询（系统订单号）
	@RequestMapping("/refundsSysQuery")
	public ResponseDto<DepositResp> refundsSysQuery(@RequestBody RefundsSysQueryReq refundsSysQueryReq){
		return transactionService.refundsSysQuery(refundsSysQueryReq);
	}
	//	分账订单查询（平台订单号）
	@RequestMapping("/refundsOutQuery")
	public ResponseDto<DepositResp> refundsOutQuer(@RequestBody RefundsOutQueryReq refundsOutQueryReq){
		return transactionService.refundsOutQuer(refundsOutQueryReq);
	}

	//	电子账簿流水查询
	@RequestMapping("/balanceTransactions")
	public ResponseDto<DepositResp> balanceTransactions(@RequestBody BalanceTransactionsReq balanceTransactionsReq){
		return transactionService.balanceTransactions(balanceTransactionsReq);
	}

	//	合并支付充值
	@RequestMapping("/combinedDeposits")
	public ResponseDto<DepositResp> combinedDeposits(@RequestBody CombinedDepositsReq combinedDepositsReq){
		return transactionService.combinedDeposits(combinedDepositsReq);
	}
	//	合并支付充值查询（系统订单号）
	@RequestMapping("/combinedDepositsSysQuery")
	public ResponseDto<DepositResp> combinedDepositsSysQuery(@RequestBody CombinedDepositsSysQueryReq combinedDepositsSysQueryReq){
		return transactionService.combinedDepositsSysQuery(combinedDepositsSysQueryReq);
	}
	//	合并支付充值查询（平台订单号）
	@RequestMapping("/combinedDepositsOutQuery")
	public ResponseDto<DepositResp> combinedDepositsOutQuer(@RequestBody CombinedDepositsOutQueryReq combinedDepositsOutQueryReq){
		return transactionService.combinedDepositsOutQuery(combinedDepositsOutQueryReq);
	}

	//	合并支付担保下单
	@RequestMapping("/combinedGuaranteeDeposits")
	public ResponseDto<DepositResp> combinedGuaranteeDeposits(@RequestBody CombinedGuaranteeDepositsReq combinedGuaranteeDepositsReq){
		return transactionService.combinedGuaranteeDeposits(combinedGuaranteeDepositsReq);
	}
	//	合并支付担保下单查询（系统订单号）
	@RequestMapping("/combinedGuaranteeDepositsSysQuery")
	public ResponseDto<DepositResp> combinedGuaranteeDepositsSysQuery(@RequestBody CombinedGuaranteeDepositsSysQueryReq combinedGuaranteeDepositsSysQueryReq){
		return transactionService.combinedGuaranteeDepositsSysQuery(combinedGuaranteeDepositsSysQueryReq);
	}
	//	合并支付担保下单查询（平台订单号）
	@RequestMapping("/combinedGuaranteeDepositsOutQuery")
	public ResponseDto<DepositResp> combinedGuaranteeDepositsOutQuer(@RequestBody CombinedGuaranteeDepositsOutQueryReq combinedGuaranteeDepositsOutQueryReq){
		return transactionService.combinedGuaranteeDepositsOutQuery(combinedGuaranteeDepositsOutQueryReq);
	}
	//	合并支付担保下单子订单查询（系统订单号）
	@RequestMapping("/combinedGuaranteeDepositsGuaranteeDepositsQuery")
	public ResponseDto<DepositResp> combinedGuaranteeDepositsGuaranteeDepositsQuery(@RequestBody CombinedGuaranteeDepositsGuaranteeDepositsQueryReq combinedGuaranteeDepositsGuaranteeDepositsQueryReq){
		return transactionService.combinedGuaranteeDepositsGuaranteeDepositsQuery(combinedGuaranteeDepositsGuaranteeDepositsQueryReq);
	}

	//	合并支付担保确认
	@RequestMapping("/combinedDepositConfirms")
	public ResponseDto<DepositResp> combinedDepositConfirms(@RequestBody CombinedDepositConfirmsReq combinedGuaranteeDepositsReq){
		return transactionService.combinedDepositConfirms(combinedGuaranteeDepositsReq);
	}
	//	合并支付担保确认下单查询（系统订单号）
	@RequestMapping("/combinedDepositConfirmsSysQuery")
	public ResponseDto<DepositResp> combinedDepositConfirmsSysQuery(@RequestBody CombinedDepositConfirmsSysQueryReq combinedDepositConfirmsSysQueryReq){
		return transactionService.combinedDepositConfirmsSysQuery(combinedDepositConfirmsSysQueryReq);
	}
	//	合并支付担保确认下单查询（平台订单号）
	@RequestMapping("/combinedDepositConfirmsOutQuer")
	public ResponseDto<DepositResp> combinedDepositConfirmsOutQuer(@RequestBody CombinedDepositConfirmsOutQueryReq combinedDepositConfirmsOutQueryReq){
		return transactionService.combinedDepositConfirmsOutQuery(combinedDepositConfirmsOutQueryReq);
	}

	//	合并消费担保下单
	@RequestMapping("/combinedGuaranteePayments")
	public ResponseDto<DepositResp> combinedGuaranteePayments(@RequestBody CombinedGuaranteePaymentsReq combinedGuaranteePaymentsReq){
		return transactionService.combinedGuaranteePayments(combinedGuaranteePaymentsReq);
	}
	//	合并消费担保下单查询（系统订单号）
	@RequestMapping("/combinedGuaranteePaymentsSysQuery")
	public ResponseDto<DepositResp> combinedGuaranteePaymentsSysQuery(@RequestBody CombinedGuaranteePaymentsSysQueryReq combinedGuaranteePaymentsSysQueryReq){
		return transactionService.combinedGuaranteePaymentsSysQuery(combinedGuaranteePaymentsSysQueryReq);
	}
	//	合并消费担保下单查询（平台订单号）
	@RequestMapping("/combinedGuaranteePaymentsOutQuer")
	public ResponseDto<DepositResp> combinedGuaranteePaymentsOutQuer(@RequestBody CombinedGuaranteePaymentsOutQueryReq combinedGuaranteePaymentsOutQueryReq){
		return transactionService.combinedGuaranteePaymentsOutQuer(combinedGuaranteePaymentsOutQueryReq);
	}

	//	合并消费担保确认
	@RequestMapping("/combinedGuaranteeConfirms")
	public ResponseDto<DepositResp> combinedGuaranteeConfirms(@RequestBody CombinedGuaranteePaymentsReq combinedGuaranteePaymentsReq){
		return transactionService.combinedGuaranteeConfirms(combinedGuaranteePaymentsReq);
	}
	//	合并消费担保确认查询（系统订单号）
	@RequestMapping("/combinedGuaranteeConfirmsSysQuery")
	public ResponseDto<DepositResp> combinedGuaranteeConfirmsSysQuery(@RequestBody CombinedGuaranteeConfirmsSysQueryReq combinedGuaranteeConfirmsSysQueryReq){
		return transactionService.combinedGuaranteeConfirmsSysQuery(combinedGuaranteeConfirmsSysQueryReq);
	}
	//	合并消费担保确认查询（平台订单号）
	@RequestMapping("/combinedGuaranteeConfirmsOutQuery")
	public ResponseDto<DepositResp> combinedGuaranteeConfirmsOutQuer(@RequestBody CombinedGuaranteeConfirmsOutQueryReq combinedGuaranteeConfirmsOutQueryReq){
		return transactionService.combinedGuaranteeConfirmsOutQuer(combinedGuaranteeConfirmsOutQueryReq);
	}
}
