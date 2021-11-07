package com.sunyard.woopay.service.merchant.manager.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.merchant.manager.dto.ComResultDispose;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.*;
import com.sunyard.woopay.service.merchant.manager.service.TransactionService;
import com.unionpay.upyzt.model.*;
import com.unionpay.upyzt.resp.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@Deprecated
public class TransactionServiceImpl implements TransactionService {

	@Override
	public ResponseDto<DepositResp> deposits(DepositsReq req) {
		log.info("支付充值请求体【{}】", JSONObject.toJSON(req));
		try {
			DepositResp res = Deposit.create(BeanUtils.toMap(req));
			log.info("支付充值响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-支付充值接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> depositsSysQuery(DepositsSysQueryReq req) {
		log.info("支付充值订单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			DepositResp res = Deposit.retrieveById(req.getDepositId());
			log.info("支付充值订单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-支付充值订单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> depositsOutQuery(DepositsOutQueryReq req) {
		log.info("支付充值订单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			DepositResp res = Deposit.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("支付充值订单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-支付充值订单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> withdrawals(WithdrawalsReq req) {
		log.info("提现创建请求体【{}】", JSONObject.toJSON(req));
		try {
			WithdrawalResp res = Withdrawal.create(BeanUtils.toMap(req));
			log.info("提现创建响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-提现创建接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> withdrawalsSysQuery(WithdrawalsSysQueryReq req) {
		log.info("提现订单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			WithdrawalResp res = Withdrawal.retrieveById(req.getWithdrawalId());
			log.info("提现订单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-提现订单查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> withdrawalOutQuer(WithdrawalsOutQueryReq req) {
		log.info("提现订单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			WithdrawalResp res = Withdrawal.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("提现订单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-提现订单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> payments(PaymentsReq req) {
		log.info("消费请求体【{}】", JSONObject.toJSON(req));
		try {
			PaymentResp res = Payment.create(BeanUtils.toMap(req));
			log.info("消费响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-消费接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> paymentsSysQuery(PaymentsSysQueryReq req) {
		log.info("消费订单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			PaymentResp res = Payment.retrieveById(req.getPaymentId());
			log.info("消费订单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-消费订单查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> paymentsOutQuer(PaymentsOutQueryReq req) {
		log.info("消费订单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			PaymentResp res = Payment.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("消费订单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-消费订单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> guaranteePayments(GuaranteePaymentsReq req) {
		log.info("担保下单请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteePaymentResp res = GuaranteePayment.create(BeanUtils.toMap(req));
			log.info("担保下单响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-担保下单接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> guaranteePaymentsSysQuery(GuaranteePaymentsSysQueryReq req) {
		log.info("担保下单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteePaymentResp res = GuaranteePayment.retrieveById(req.getGuaranteePaymentId());
			log.info("担保下单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-担保下单查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> guaranteePaymentsOutQuer(GuaranteePaymentsOutQueryReq req) {
		log.info("担保下单询请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteePaymentResp res = GuaranteePayment.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("担保下单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-担保下单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> guaranteeConfirms(GuaranteeConfirmsReq req) {
		log.info("担保确认请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteePaymentResp res = GuaranteePayment.create(BeanUtils.toMap(req));
			log.info("担保确认响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-担保确认接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> guaranteeConfirmsSysQuery(GuaranteeConfirmsSysQueryReq req) {
		log.info("担保确认查询请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteePaymentResp res = GuaranteePayment.retrieveById(req.getGuaranteeConfirmId());
			log.info("担保确认查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-担保确认查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> guaranteeConfirmsOutQuer(GuaranteeConfirmsOutQueryReq req) {
		log.info("担保确认询请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteePaymentResp res = GuaranteePayment.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("担保确认查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-担保确认查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> allocations(AllocationsReq req) {
		log.info("分账创建请求体【{}】", JSONObject.toJSON(req));
		try {
			AllocationResp res = Allocation.create(BeanUtils.toMap(req));
			log.info("分账创建响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-分账创建接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> allocationsSysQuery(AllocationsSysQueryReq req) {
		log.info("分账创建查询请求体【{}】", JSONObject.toJSON(req));
		try {
			AllocationResp res = Allocation.retrieveById(req.getAllocationId());
			log.info("分账创建查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-分账创建查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> allocationsOutQuer(AllocationsOutQueryReq req) {
		log.info("分账创建查询请求体【{}】", JSONObject.toJSON(req));
		try {
			AllocationResp res = Allocation.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("分账创建查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-分账创建查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> allocationsTransfersSysQuery(AllocationsTransfersSysQueryReq allocationsTransfersSysQueryReq) {
		return null;
	}

	@Override
	public ResponseDto<DepositResp> refunds(RefundsReq req) {
		log.info("退款请求体【{}】", JSONObject.toJSON(req));
		try {
			RefundResp res = Refund.create(BeanUtils.toMap(req));
			log.info("退款响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-退款接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> refundsSysQuery(RefundsSysQueryReq req) {
		log.info("退款查询请求体【{}】", JSONObject.toJSON(req));
		try {
			RefundResp res = Refund.retrieveById(req.getRefundId());
			log.info("退款查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-退款查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> refundsOutQuer(RefundsOutQueryReq req) {
		log.info("退款查询请求体【{}】", JSONObject.toJSON(req));
		try {
			RefundResp res = Refund.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("退款查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-退款查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> balanceTransactions(BalanceTransactionsReq req) {
		log.info("电子账簿流水查询请求体【{}】", JSONObject.toJSON(req));
		try {
			BalanceTxnPaginationResp res = BalanceTransaction.page(BeanUtils.toMap(req));
			log.info("电子账簿流水查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-电子账簿流水查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedDeposits(CombinedDepositsReq req) {
		log.info("合并支付充值请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedDepositResp res = CombinedDeposit.create(BeanUtils.toMap(req));
			log.info("合并支付充值响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedDepositsSysQuery(CombinedDepositsSysQueryReq req) {
		log.info("合并支付充值查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedDepositResp res = CombinedDeposit.retrieveById(req.getCombinedDepositId());
			log.info("合并支付充值查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedDepositsOutQuery(CombinedDepositsOutQueryReq req) {
		log.info("合并支付充值查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedDepositResp res = CombinedDeposit.retrieveByOutOrderNo(req.getCombinedOutOrderNo());
			log.info("合并支付充值查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteeDeposits(CombinedGuaranteeDepositsReq req) {
		log.info("合并支付充值请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteeDepositResp res = CombinedGuaranteeDeposit.create(BeanUtils.toMap(req));
			log.info("合并支付充值响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}
	@Override
	public ResponseDto<DepositResp> combinedGuaranteeDepositsSysQuery(CombinedGuaranteeDepositsSysQueryReq req) {
		log.info("合并支付充值查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteeDepositResp res = CombinedGuaranteeDeposit.retrieveById(req.getCombinedGuaranteeDepositId());
			log.info("合并支付充值查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值查询查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}
	@Override
	public ResponseDto<DepositResp> combinedGuaranteeDepositsOutQuery(CombinedGuaranteeDepositsOutQueryReq req) {
		log.info("合并支付充值查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteeDepositResp res = CombinedGuaranteeDeposit.retrieveByOutOrderNo(req.getCombinedGuaranteeDepositId());
			log.info("合并支付充值查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteeDepositsGuaranteeDepositsQuery(CombinedGuaranteeDepositsGuaranteeDepositsQueryReq req) {
		log.info("合并支付充值查询请求体【{}】", JSONObject.toJSON(req));
		try {
			GuaranteeDepositResp res = CombinedGuaranteeDeposit.retrieveByGuaranteeDepositId(req.getGuaranteeDepositId());
			log.info("合并支付充值查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付充值查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedDepositConfirms(CombinedDepositConfirmsReq req) {
		log.info("合并支付担保确认请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedDepositConfirmResp res = CombinedDepositConfirm.create(BeanUtils.toMap(req));
			log.info("合并支付充值响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付担保确认接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedDepositConfirmsSysQuery(CombinedDepositConfirmsSysQueryReq req) {
		log.info("合并支付担保确认查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedDepositConfirmResp res = CombinedDepositConfirm.retrieveById(req.getCombinedDepositConfirmId());
			log.info("合并支付担保确认查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付担保确认查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedDepositConfirmsOutQuery(CombinedDepositConfirmsOutQueryReq req) {
		log.info("合并支付担保确认查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedDepositConfirmResp res = CombinedDepositConfirm.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("合并支付担保确认查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付担保确认查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteePayments(CombinedGuaranteePaymentsReq req) {
		log.info("合并消费担保下单请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteePaymentResp res = CombinedGuaranteePayment.create(BeanUtils.toMap(req));
			log.info("合并支付充值响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付担保确认接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteePaymentsSysQuery(CombinedGuaranteePaymentsSysQueryReq req) {
		log.info("合并消费担保下单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteePaymentResp res = CombinedGuaranteePayment.retrieveById(req.getCombinedGuaranteePaymentId());
			log.info("合并消费担保下单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并消费担保下单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteePaymentsOutQuer(CombinedGuaranteePaymentsOutQueryReq req) {
		log.info("合并消费担保下单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteePaymentResp res = CombinedGuaranteePayment.retrieveByOutOrderNo(req.getCombinedOutOrderNo());
			log.info("合并消费担保下单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并消费担保下单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteeConfirms(CombinedGuaranteePaymentsReq req) {
		log.info("合并消费担保下单请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteeConfirmResp res = CombinedGuaranteeConfirm.create(BeanUtils.toMap(req));
			log.info("合并支付充值响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并支付担保确认接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteeConfirmsSysQuery(CombinedGuaranteeConfirmsSysQueryReq req) {
		log.info("合并消费担保下单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteeConfirmResp res = CombinedGuaranteeConfirm.retrieveById(req.getCombinedGuaranteeConfirmId());
			log.info("合并消费担保下单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并消费担保下单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<DepositResp> combinedGuaranteeConfirmsOutQuer(CombinedGuaranteeConfirmsOutQueryReq req) {
		log.info("合并消费担保下单查询请求体【{}】", JSONObject.toJSON(req));
		try {
			CombinedGuaranteeConfirmResp res = CombinedGuaranteeConfirm.retrieveByOutOrderNo(req.getOutOrderNo());
			log.info("合并消费担保下单查询响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-合并消费担保下单查询接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}
}
