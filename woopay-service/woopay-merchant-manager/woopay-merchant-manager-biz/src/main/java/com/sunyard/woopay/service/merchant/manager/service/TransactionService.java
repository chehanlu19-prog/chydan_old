package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.*;
import com.unionpay.upyzt.resp.DepositResp;

@Deprecated
public interface TransactionService {

    ResponseDto<DepositResp> deposits(DepositsReq depositsReq);

	ResponseDto<DepositResp> depositsSysQuery(DepositsSysQueryReq depositsSysQueryReq);

	ResponseDto<DepositResp> depositsOutQuery(DepositsOutQueryReq depositsOutQueryReq);

	ResponseDto<DepositResp> withdrawals(WithdrawalsReq withdrawalsReq);

	ResponseDto<DepositResp> withdrawalsSysQuery(WithdrawalsSysQueryReq withdrawalsSysQueryReq);

	ResponseDto<DepositResp> withdrawalOutQuer(WithdrawalsOutQueryReq withdrawalsOutQueryReq);

	ResponseDto<DepositResp> payments(PaymentsReq paymentsReq);

	ResponseDto<DepositResp> paymentsSysQuery(PaymentsSysQueryReq paymentsSysQueryReq);

	ResponseDto<DepositResp> paymentsOutQuer(PaymentsOutQueryReq paymentsOutQueryReq);

	ResponseDto<DepositResp> guaranteePayments(GuaranteePaymentsReq guaranteePaymentsReq);

	ResponseDto<DepositResp> guaranteePaymentsSysQuery(GuaranteePaymentsSysQueryReq guaranteePaymentsSysQueryReq);

	ResponseDto<DepositResp> guaranteePaymentsOutQuer(GuaranteePaymentsOutQueryReq guaranteePaymentsOutQueryReq);

	ResponseDto<DepositResp> guaranteeConfirms(GuaranteeConfirmsReq guaranteeConfirmsReq);

	ResponseDto<DepositResp> guaranteeConfirmsSysQuery(GuaranteeConfirmsSysQueryReq guaranteeConfirmsSysQueryReq);

	ResponseDto<DepositResp> guaranteeConfirmsOutQuer(GuaranteeConfirmsOutQueryReq guaranteeConfirmsOutQueryReq);

	ResponseDto<DepositResp> allocations(AllocationsReq allocationsReq);

	ResponseDto<DepositResp> allocationsSysQuery(AllocationsSysQueryReq allocationsSysQueryReq);

	ResponseDto<DepositResp> allocationsOutQuer(AllocationsOutQueryReq allocationsOutQueryReq);

	ResponseDto<DepositResp> allocationsTransfersSysQuery(AllocationsTransfersSysQueryReq allocationsTransfersSysQueryReq);

	ResponseDto<DepositResp> refunds(RefundsReq refundsReq);

	ResponseDto<DepositResp> refundsSysQuery(RefundsSysQueryReq refundsSysQueryReq);

	ResponseDto<DepositResp> refundsOutQuer(RefundsOutQueryReq refundsOutQueryReq);

	ResponseDto<DepositResp> balanceTransactions(BalanceTransactionsReq balanceTransactionsReq);

	ResponseDto<DepositResp> combinedDeposits(CombinedDepositsReq combinedDepositsReq);

	ResponseDto<DepositResp> combinedDepositsSysQuery(CombinedDepositsSysQueryReq combinedDepositsSysQueryReq);

	ResponseDto<DepositResp> combinedDepositsOutQuery(CombinedDepositsOutQueryReq combinedDepositsOutQueryReq);

	ResponseDto<DepositResp> combinedGuaranteeDeposits(CombinedGuaranteeDepositsReq combinedGuaranteeDepositsReq);

	ResponseDto<DepositResp> combinedGuaranteeDepositsSysQuery(CombinedGuaranteeDepositsSysQueryReq combinedGuaranteeDepositsSysQueryReq);

	ResponseDto<DepositResp> combinedGuaranteeDepositsOutQuery(CombinedGuaranteeDepositsOutQueryReq combinedGuaranteeDepositsOutQueryReq);

	ResponseDto<DepositResp> combinedGuaranteeDepositsGuaranteeDepositsQuery(CombinedGuaranteeDepositsGuaranteeDepositsQueryReq combinedGuaranteeDepositsGuaranteeDepositsQueryReq);


	ResponseDto<DepositResp> combinedDepositConfirms(CombinedDepositConfirmsReq combinedGuaranteeDepositsReq);

	ResponseDto<DepositResp> combinedDepositConfirmsSysQuery(CombinedDepositConfirmsSysQueryReq combinedDepositConfirmsSysQueryReq);

	ResponseDto<DepositResp> combinedDepositConfirmsOutQuery(CombinedDepositConfirmsOutQueryReq combinedDepositConfirmsOutQueryReq);

	ResponseDto<DepositResp> combinedGuaranteePayments(CombinedGuaranteePaymentsReq combinedGuaranteePaymentsReq);

	ResponseDto<DepositResp> combinedGuaranteePaymentsSysQuery(CombinedGuaranteePaymentsSysQueryReq combinedGuaranteePaymentsSysQueryReq);

	ResponseDto<DepositResp> combinedGuaranteePaymentsOutQuer(CombinedGuaranteePaymentsOutQueryReq combinedGuaranteePaymentsOutQueryReq);

	ResponseDto<DepositResp> combinedGuaranteeConfirms(CombinedGuaranteePaymentsReq combinedGuaranteePaymentsReq);

	ResponseDto<DepositResp> combinedGuaranteeConfirmsSysQuery(CombinedGuaranteeConfirmsSysQueryReq combinedGuaranteeConfirmsSysQueryReq);

	ResponseDto<DepositResp> combinedGuaranteeConfirmsOutQuer(CombinedGuaranteeConfirmsOutQueryReq combinedGuaranteeConfirmsOutQueryReq);
}
