package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.common.core.constant.enums.AsyncFunctionFlagEnum;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.enums.ParamValidateError;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author wd
 * @program: woopay
 * @description: 订单状态处理
 * @date 2021-04-06 16:18:43
 * @Version 1.0
 */
@Data
public class OrderStatusDealDto implements Serializable {
	/**
	 * 系统编号
	 */
	private String bizSysId;
	/**
	 * 付款人用户号
	 */
	private String bizUsrId;
	/**
	 * 主单支付订单号
	 */
	private String payOrdId;
	/**
	 * 主单请求订单号
	 */
	private String reqOrdId;
	/**
	 * 商户请求订单号
	 */
	private String mchOrdId;
	/**
	 * 商户支付订单号
	 */
	private String mchPayOrdId;
	/**
	 * 交易结果状态
	 */
	private String txnStatus;
	/**
	 * 上游返回时间
	 */
	private String backTime;
	/**
	 * 上游返回流水号
	 */
	private String backSeqId;
	/**
	 * 功能流程   pay-支付结果处理   refund-退款处理  详见 AsyncFunctionFlagEnum 枚举类
	 */
	private String functionFlag;
	/**
	 * 收款方用户号
	 */
	private String merChantId;
	/**
	 * 请求退款单号
	 */
	private String reqRefOrdId;
	/**
	 * 退款业务流水号
	 */
	private String refOrdId;
	/**
	 * 退款金额
	 */
	private BigDecimal refAmt;
	/***
	 * 退款流水交易状态
	 */
	private String refTxnStatus;
	/**
	 * 重新放回队列的次数
	 */
	private int count;

	/**
	 * 记账结果状态
	 */
	private String acctStatus;

	/**
	 * 记账结果失败，错误原因
	 */
	private String acctErrMsg;

	/**
	 * 记账日期
	 */
	private String acctDate;

	/**
	 * 退款流水json串
	 */
	private String refOrdLog;
	/**
	 * 退款下账流水号
	 */
	private String acctSeqId;

	/**
	 * 是否更新退款次数金额标志
	 */
	private Boolean updateRefCntFlag;

	/**
	 * 渠道请求支付订单号
	 */
	private String chnReqPayOrdId;



	public void validateParam() {
		if(AsyncFunctionFlagEnum.get(functionFlag)==null){
			throw new ParamValidateMissException(ParamValidateError.FUNCTION_FLAG_MISS_ERROR);
		}
		if(StringUtils.isEmpty(bizSysId)){
			throw new ParamValidateMissException(ParamValidateError.BIZ_SYS_ID_MISS_ERROR);
		}
		if(AsyncFunctionFlagEnum.PAY.getCode().equals(functionFlag)){
			if(StringUtils.isEmpty(reqOrdId) && StringUtils.isEmpty(payOrdId)){
				throw new ParamValidateMissException(ParamValidateError.REQ_AND_PAY_ID_ALL_MISS_ERROR);
			}
			if(StringUtils.isEmpty(txnStatus)){
				throw new ParamValidateMissException(ParamValidateError.TXN_STATUS_MISS_ERROR);
			}
//			if(StringUtils.isEmpty(backTime)){
//				throw new ParamValidateMissException(ParamValidateError.BACK_TIME_MISS_ERROR);
//			}
//			if(StringUtils.isEmpty(backSeqId)){
//				throw new ParamValidateMissException(ParamValidateError.BACK_SEQ_ID_MISS_ERROR);
//			}
		}else if(AsyncFunctionFlagEnum.REFUND.getCode().equals(functionFlag)){
			if(StringUtils.isEmpty(refAmt.toString())){
				throw new ParamValidateMissException(ParamValidateError.REF_AMT_MISS_ERROR);
			}
			if(StringUtils.isEmpty(txnStatus)){
				throw new ParamValidateMissException(ParamValidateError.TXN_STATUS_MISS_ERROR);
			}
			if(StringUtils.isEmpty(mchOrdId)){
				throw new ParamValidateMissException(ParamValidateError.MCH_ORD_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(mchPayOrdId)){
				throw new ParamValidateMissException(ParamValidateError.MCH_PAY_ORDER_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(merChantId)){
				throw new ParamValidateMissException(ParamValidateError.MERCHANT_ID_MISS_ERROR);
			}
		}else if(AsyncFunctionFlagEnum.PAYACCT.getCode().equals(functionFlag)){
			if(StringUtils.isEmpty(reqOrdId)){
				throw new ParamValidateMissException(ParamValidateError.REQ_ORD_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(mchOrdId)){
				throw new ParamValidateMissException(ParamValidateError.MCH_ORD_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(merChantId)){
				throw new ParamValidateMissException(ParamValidateError.MERCHANT_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(acctStatus)){
				throw new ParamValidateMissException(ParamValidateError.ACCT_STATUS_MISS_ERROR);
			}
			if(StringUtils.isEmpty(acctDate)){
				throw new ParamValidateMissException(ParamValidateError.ACCT_DATE_MISS_ERROR);
			}
		}else if(AsyncFunctionFlagEnum.REFUNDACCT.getCode().equals(functionFlag)){
			if(StringUtils.isEmpty(reqOrdId)){
				throw new ParamValidateMissException(ParamValidateError.REQ_ORD_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(mchOrdId)){
				throw new ParamValidateMissException(ParamValidateError.MCH_ORD_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(merChantId)){
				throw new ParamValidateMissException(ParamValidateError.MERCHANT_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(acctStatus)){
				throw new ParamValidateMissException(ParamValidateError.ACCT_STATUS_MISS_ERROR);
			}
			if(StringUtils.isEmpty(refOrdId)){
				throw new ParamValidateMissException(ParamValidateError.REF_ORD_ID_MISS_ERROR);
			}
			if(StringUtils.isEmpty(refAmt.toString())){
				throw new ParamValidateMissException(ParamValidateError.REF_AMT_MISS_ERROR);
			}
		}

	}
}
