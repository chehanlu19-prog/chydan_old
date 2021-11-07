package com.sunyard.woopay.exchange.async.pageUtil;

import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.detail.DepositReqParam;
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeReceiptIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.ImmediateReceiptIssueReqDto;
import com.sunyard.woopay.service.order.dto.AllOrderSDto;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 组装请求参数工具类
 * @date 2021-04-09 15:43:55
 * @Version 1.0
 */
@Slf4j
public class PageParamUtil {

	/**
	 * 组装担保交易下单请求参数
	 * @param allOrderSDto
	 * @return
	 */
	public static GuaranteeReceiptIssueReqDto pageGuaranteePaymentIssueReqDto(AllOrderSDto allOrderSDto){
		OrdLog ordLog = allOrderSDto.getOrdLog();
		List<MchOrdOnlinePayLog> mchOrdOnlinePayLogList = allOrderSDto.getMchOrdOnlinePayLogList();
		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = allOrderSDto.getMchOrdOnlinePayChnLogList();
		GuaranteeReceiptIssueReqDto guaranteePaymentIssueReqDto = new GuaranteeReceiptIssueReqDto();
		String reqAcctId = StringUtils.createId();//32位
		log.info("系统编号为：{},主单请求订单号为：{},主单支付订单号为：{}的订单流水生成的担保下单交易的请求记账订单号为：{}",ordLog.getBizSysId(),ordLog.getReqOrdId(),ordLog.getPayOrdId(),reqAcctId);
		guaranteePaymentIssueReqDto.setReqAcctId(reqAcctId);//请求记账订单号
		guaranteePaymentIssueReqDto.setBizSysId(ordLog.getBizSysId());//业务系统编号
		guaranteePaymentIssueReqDto.setBizUsrId(ordLog.getBizUsrId());//业务系统用户(付款方用户号)
		guaranteePaymentIssueReqDto.setBizType(ordLog.getBizType());//业务类型
		guaranteePaymentIssueReqDto.setAppType(ordLog.getAppType());//应用类型
//		BigDecimal amount = ordLog.getOrdAmt().subtract(ordLog.getChannelFeeAmt());
		guaranteePaymentIssueReqDto.setTotalAmount( ordLog.getOrdAmt());//交易总金额
		guaranteePaymentIssueReqDto.setFeeAmount(ordLog.getPlatFeeAmt());//平台总手续费
		guaranteePaymentIssueReqDto.setActualAmount(ordLog.getMchActualAmt());//商户实际到账金额
		guaranteePaymentIssueReqDto.setSrcTransId(ordLog.getReqOrdId());//平台交易流水号（主单请求订单号）
		guaranteePaymentIssueReqDto.setSrcTransDate(ordLog.getTxnDate());//平台交易日期
		guaranteePaymentIssueReqDto.setGateBankId(ordLog.getGateBankId());//网关银行编号
		guaranteePaymentIssueReqDto.setGateChnId(mchOrdOnlinePayLogList.get(0).getGateChnId());//支付渠道
		guaranteePaymentIssueReqDto.setBackSeqId(mchOrdOnlinePayChnLogList.get(0).getBankSeqId());//支付通道订单号
		guaranteePaymentIssueReqDto.setBackSeqTime(mchOrdOnlinePayChnLogList.get(0).getBankDate());//支付通道支付成功时间
		List<GuaranteePaymentParam> guaranteePaymentDetailList = pageGuaranteePaymentDetail(mchOrdOnlinePayChnLogList);
		guaranteePaymentIssueReqDto.setGuaranteePaymentParams(guaranteePaymentDetailList);//担保交易支付详情
		return guaranteePaymentIssueReqDto;
	}

	/**
	 * 组装担保交易支付详情
	 * @param mchOrdOnlinePayChnLogList
	 * @return
	 */
	private static List<GuaranteePaymentParam> pageGuaranteePaymentDetail(List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList) {
		List<GuaranteePaymentParam> guaranteePaymentDetailList = new ArrayList<>();
		for(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog : mchOrdOnlinePayChnLogList){
			GuaranteePaymentParam guaranteePaymentDetail = new GuaranteePaymentParam();
			guaranteePaymentDetail.setBizUsrId(mchOrdOnlinePayChnLog.getMerchantId());//收款方用户号
			guaranteePaymentDetail.setSrcMchTransId(mchOrdOnlinePayChnLog.getMchOrdId());//商户请求订单号
//			BigDecimal amount = mchOrdOnlinePayChnLog.getOrdAmt().subtract(mchOrdOnlinePayChnLog.getChannelFeeAmt());
			guaranteePaymentDetail.setAmount(mchOrdOnlinePayChnLog.getOrdAmt());//商户子单交易金额
			guaranteePaymentDetail.setFeeAmount(mchOrdOnlinePayChnLog.getPlatFeeAmt());//平台手续费
			guaranteePaymentDetail.setActualAmount(mchOrdOnlinePayChnLog.getMchActualAmt());//商户实际到账金额
			guaranteePaymentDetail.setGateBankId(mchOrdOnlinePayChnLog.getGateBankId());//网关银行编号
			guaranteePaymentDetail.setBackSeqId(mchOrdOnlinePayChnLog.getBankSeqId());//支付通道订单号
			guaranteePaymentDetail.setBackSeqTime(mchOrdOnlinePayChnLog.getBankDate());//支付通道支付成功时间
			guaranteePaymentDetail.setRemark(mchOrdOnlinePayChnLog.getRemark());//备注
//			guaranteePaymentDetail.setMetadata();//自定义数据
			Extra extra = pageExtra(mchOrdOnlinePayChnLog);
			guaranteePaymentDetail.setExtra(extra);//扩展参数
//			guaranteePaymentDetail.setBalanceAcctId();//电子账簿号
//			guaranteePaymentDetail.setStatus(mchOrdOnlinePayChnLog.getTxnStatus());//子单交易状态
//			guaranteePaymentDetail.setGuaranteeDepositId();//云直通返回，合并支付担保下单子订单系统订单号
//			guaranteePaymentDetail.setReason();//云直通返回，失败原因
			guaranteePaymentDetailList.add(guaranteePaymentDetail);
		}
		return guaranteePaymentDetailList;
	}

	private static Extra pageExtra(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog) {
		Extra extra = new Extra();
		List<ProductInfo> productInfos = new ArrayList<>();
		ProductInfo productInfo = new ProductInfo();
		productInfo.setOrderAmount(mchOrdOnlinePayChnLog.getPlatFeeAmt().add(mchOrdOnlinePayChnLog.getMchActualAmt()));
		productInfo.setOrderNo(mchOrdOnlinePayChnLog.getMchOrdId());
		productInfo.setProductCount("1");
		productInfo.setProductName(mchOrdOnlinePayChnLog.getMchPayOrdId());
		productInfos.add(productInfo);
		extra.setProductInfos(productInfos);
		return extra;
	}


	/**
	 * 组装即时到账交易请求参数
	 * @param allOrderSDto
	 * @return
	 */
	public static ImmediateReceiptIssueReqDto pageImmediateReceiptIssueReqDto(AllOrderSDto allOrderSDto){
		OrdLog ordLog = allOrderSDto.getOrdLog();
		List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList = allOrderSDto.getMchOrdOnlinePayChnLogList();
		ImmediateReceiptIssueReqDto immediateReceiptIssueReqDto = new ImmediateReceiptIssueReqDto();
		//32位
		String reqAcctId = StringUtils.createId();
		log.info("系统编号为：{},主单请求订单号为：{},主单支付订单号为：{}的订单流水生成的即时到账交易的请求记账订单号为：{}",ordLog.getBizSysId(),ordLog.getReqOrdId(),ordLog.getPayOrdId(),reqAcctId);
		//请求记账订单号
		immediateReceiptIssueReqDto.setReqAcctId(reqAcctId);
		//业务系统编号
		immediateReceiptIssueReqDto.setBizSysId(ordLog.getBizSysId());
		//业务系统用户(商户号)
		immediateReceiptIssueReqDto.setBizUsrId(mchOrdOnlinePayChnLogList.get(0).getMerchantId());
		//业务类型
		immediateReceiptIssueReqDto.setBizType(ordLog.getBizType());
		//应用类型
		immediateReceiptIssueReqDto.setAppType(ordLog.getAppType());
//		BigDecimal amount = ordLog.getOrdAmt().divide(ordLog.getChannelFeeAmt());
		//交易金额
		immediateReceiptIssueReqDto.setTotalAmount(ordLog.getOrdAmt());
		//平台手续费
		immediateReceiptIssueReqDto.setFeeAmount(ordLog.getPlatFeeAmt());
		//商户实际到账总金额
		immediateReceiptIssueReqDto.setActualAmount(ordLog.getMchActualAmt());
		//平台交易流水号（主单请求订单号）
		immediateReceiptIssueReqDto.setSrcTransId(ordLog.getReqOrdId());
		//平台交易日期
		immediateReceiptIssueReqDto.setSrcTransDate(ordLog.getTxnDate());
		//支付通道订单号
		immediateReceiptIssueReqDto.setBackSeqId(mchOrdOnlinePayChnLogList.get(0).getBankSeqId());
		//支付通道支付成功时间
		immediateReceiptIssueReqDto.setBackSeqTime(mchOrdOnlinePayChnLogList.get(0).getBankDate());
		//网关银行编号
		immediateReceiptIssueReqDto.setGateBankId(mchOrdOnlinePayChnLogList.get(0).getGateBankId());
		//支付渠道
		immediateReceiptIssueReqDto.setGateChnId(mchOrdOnlinePayChnLogList.get(0).getGateChnId());
		//备注
		immediateReceiptIssueReqDto.setRemark(mchOrdOnlinePayChnLogList.get(0).getRemark());
		Extra extra = pageExtra(mchOrdOnlinePayChnLogList.get(0));
		//扩展参数
		immediateReceiptIssueReqDto.setExtra(extra);
		List<DepositReqParam> depositReqParamList = pageDepositReqParamList(mchOrdOnlinePayChnLogList);
		immediateReceiptIssueReqDto.setDepositReqParams(depositReqParamList);
		return immediateReceiptIssueReqDto;
	}

	private static List<DepositReqParam> pageDepositReqParamList(List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList) {
		List<DepositReqParam> depositReqParamList = new ArrayList<>();
		DepositReqParam depositReqParam = new DepositReqParam();
		for(MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog : mchOrdOnlinePayChnLogList){
			depositReqParam.setSrcMchTransId(mchOrdOnlinePayChnLog.getMchOrdId());
			depositReqParam.setAmount(mchOrdOnlinePayChnLog.getOrdAmt());
			depositReqParam.setFeeAmount(mchOrdOnlinePayChnLog.getPlatFeeAmt());
			depositReqParam.setActualAmount(mchOrdOnlinePayChnLog.getMchActualAmt());
			depositReqParam.setGateBankId(mchOrdOnlinePayChnLog.getGateBankId());
			depositReqParam.setBackSeqId(mchOrdOnlinePayChnLog.getBankSeqId());
			depositReqParam.setBackSeqTime(mchOrdOnlinePayChnLog.getBankDate());
			depositReqParam.setRemark(mchOrdOnlinePayChnLog.getRemark());
			Extra extra = pageExtra(mchOrdOnlinePayChnLog);
			depositReqParam.setExtra(extra);
			depositReqParamList.add(depositReqParam);
		}
		return depositReqParamList;
	}

}
