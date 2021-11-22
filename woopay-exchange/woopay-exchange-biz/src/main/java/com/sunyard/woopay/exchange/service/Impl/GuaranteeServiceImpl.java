package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.dto.GuaranteeReqDto;
import com.sunyard.woopay.exchange.dto.GuaranteeRespDto;
import com.sunyard.woopay.exchange.dto.PublicOrderDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.GuaranteeConfirmLog;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 担保交易确认
 * @date 2021-03-16 16:40:47
 * @Version 1.0
 */
@Slf4j
@Service("guaranteeService")
public class GuaranteeServiceImpl  extends AbstractCommonReqService<GuaranteeReqDto> {

	@Autowired
	private WoopayOrderFeign orderServiceFeign;

	@Autowired
	private ApplicationApi applicationApi;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public void bizValidate(ApiReqDto request, GuaranteeReqDto reqContentDto, Map<String, Object> context) {
		//1. 校验确认结算请求流水号是否已存在
		ResponseDto<GuaranteeConfirmLog> guaranteeConfirmLogResponseDto = orderServiceFeign.selectGuaranteeLogByReq(reqContentDto.getReqConfirmId());
		if(guaranteeConfirmLogResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		GuaranteeConfirmLog guaranteeConfirmLog = guaranteeConfirmLogResponseDto.getBizContent();
		if(guaranteeConfirmLog!=null){
			throw new OrderPayDealException(OrderPayDealError.REQ_CONFIRM_ID_REPEAT_ERROR);
		}
		//1. 通过商户订单号或商户支付订单号查询其商户订单和商户线上支付订单，商户线上支付渠道订单，主订单等
		PublicOrderDto publicOrderDto = queryOrders(request,reqContentDto);
		//3. 校验订单信息及状态
		validateOrders(publicOrderDto,reqContentDto);
		//将订单信息暂存到context中
		context.put("publicOrderDto",publicOrderDto);
	}

	private void validateOrders(PublicOrderDto publicOrderDto , GuaranteeReqDto reqContentDto) {
		//1.校验商户线上支付订单是否存在
		MchOrdOnlinePayLog mchOrdOnlinePayLog = publicOrderDto.getMchOrdOnlinePayLog();
		MchOrdLog mchOrdLog = publicOrderDto.getMchOrdLog();
		OrdLog ordLog = publicOrderDto.getOrdLog();
		//校验主订单类型是不是担保交易
		if(!AcctTypeEnum.GUARANTEE.getCode().equals(ordLog.getSettleType())){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SETTLE_TYPE_ERROR);
		}
		//校验主订单支付状态
		if(!TradeStatusEnum.SUCCESS.getCode().equals(ordLog.getTxnStatus())){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_TXN_STATUS_ERROR);
		}
		//校验商户订单交易状态 交易状态：S – 交易成功
		if(!TradeStatusEnum.SUCCESS.getCode().equals(mchOrdLog.getTxnStatus())){
			throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_TXN_STATUS_ERROR);
		}
		//校验商户订单记账状态 记账状态：S – 记账成功
		if(!AcctStatusEnum.SUCCESS.getCode().equals(mchOrdLog.getAcctStatus())){
			throw new OrderPayDealException(OrderPayDealError.MCH_ORDER_ACCT_STATUS_ERROR);
		}
		//校验商户线上支付流水交易状态 交易状态：S – 交易成功
		if(!TradeStatusEnum.SUCCESS.getCode().equals(mchOrdOnlinePayLog.getTxnStatus())){
			throw new OrderPayDealException(OrderPayDealError.MCH_PAY_ORDER_TXN_STATUS_ERROR);
		}
	}

	/**
	 * 查询订单信息
	 * @param request
	 * @param reqContentDto
	 */
	private PublicOrderDto queryOrders(ApiReqDto request, GuaranteeReqDto reqContentDto) {
		PublicOrderDto publicOrderDto = new PublicOrderDto();
		//根据商户请求订单号或商户支付订单号查询商户线上支付订单
		log.info("=================》请求订单服务查询商户线上支付订单信息：系统编号：{},收款方用户号：{},商户请求订单号：{},商户支付订单号：{}" ,
				request.getSourceId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId());
		MchOrdOnlinePayLog mchOrdOnlinePayLog = orderServiceFeign.selectMchOrdOnlinePayLogByReqOrPay(
				request.getSourceId(),reqContentDto.getSellerId(),reqContentDto.getMchOrdId(),reqContentDto.getMchPayOrdId()).getBizContent();
		publicOrderDto.setMchOrdOnlinePayLog(mchOrdOnlinePayLog);
		//根据商户订单号查询商户订单流水
		if(null==mchOrdOnlinePayLog){
			return publicOrderDto;
		}
		MchOrdLog mchOrdLog = orderServiceFeign.selectMchOrdLog(
				request.getSourceId(),mchOrdOnlinePayLog.getMchOrdId(),reqContentDto.getSellerId()).getBizContent();
		publicOrderDto.setMchOrdLog(mchOrdLog);
		if(mchOrdLog == null){
			return publicOrderDto;
		}
		OrdLog ordLog = orderServiceFeign.findOneByReq(request.getSourceId(),mchOrdLog.getMasterReqOrdId()).getBizContent();
		publicOrderDto.setOrdLog(ordLog);
		return publicOrderDto;
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, GuaranteeReqDto reqContentDto, Map<String, Object> context) {
		PublicOrderDto publicOrderDto = (PublicOrderDto) context.get("publicOrderDto");
		log.info("担保交易确认业务正在处理==============================================");
		//1. 发送账务系统进行担保交易确认
		log.info("开始调用账户服务进行担保交易确认！");
		//组装担保交易确认请求参数
		GuaranteeConfirmIssueReqDto guaranteeConfirmIssueReqDto = pageGuaranteeConfirmIssueReqDto(publicOrderDto.getMchOrdLog(),reqContentDto);
        log.info("==============发送账户系统进行担保交易确认的请求参数：{}",JSONUtil.toJsonStr(guaranteeConfirmIssueReqDto));
		ResponseDto responseDto = applicationApi.guaranteeConfirm(guaranteeConfirmIssueReqDto);
		log.info("==============收到账户系统进行担保交易确认的响应结果：{}",JSONUtil.toJsonStr(responseDto));
		if(!responseDto.isSuccess()){
			throw new OrderPayDealException(responseDto.getSubCode(),responseDto.getSubMsg());
		}
		GuaranteeConfirmIssueRespDto guaranteeConfirmIssueRespDto = JSONUtil.toBean(JSONUtil.parseObj(responseDto.getBizContent()), GuaranteeConfirmIssueRespDto.class);
		GuaranteeConfirmLog guaranteeConfirmLog = pageGuaranteeConfirmLog(guaranteeConfirmIssueRespDto,publicOrderDto);
		ResponseDto saveResponse = orderServiceFeign.saveGuaranteeConfirmLog(guaranteeConfirmLog);
		if(saveResponse == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		boolean saveResult = (boolean) saveResponse.getBizContent();
		if(!saveResult){
			throw new OrderPayDealException(OrderPayDealError.REQ_CONFIRM_LOG_CREATE_ERROR);
		}
		//2. 封装担保交易响应结果
		GuaranteeRespDto guaranteeRespDto = pageGuaranteeRespDto(publicOrderDto,reqContentDto);
		return ApiRespDto.success(ResponseDto.successResp(guaranteeRespDto));
	}

	private GuaranteeConfirmLog pageGuaranteeConfirmLog(GuaranteeConfirmIssueRespDto guaranteeConfirmIssueRespDto, PublicOrderDto publicOrderDto) {
		GuaranteeConfirmLog guaranteeConfirmLog = new GuaranteeConfirmLog();
		guaranteeConfirmLog.setId(sequence.nextNo());
		guaranteeConfirmLog.setReqConfirmId(guaranteeConfirmIssueRespDto.getReqConfirmId());
		guaranteeConfirmLog.setConfirmId(guaranteeConfirmIssueRespDto.getConfirmId());
		guaranteeConfirmLog.setBizSysId(publicOrderDto.getOrdLog().getBizSysId());
		guaranteeConfirmLog.setSellerId(publicOrderDto.getMchOrdLog().getMerchantId());
		guaranteeConfirmLog.setReqOrdId(publicOrderDto.getOrdLog().getReqOrdId());
		guaranteeConfirmLog.setMchOrdId(publicOrderDto.getMchOrdLog().getMchOrdId());
		LocalDateTime localDateTime = LocalDateTime.now();
		guaranteeConfirmLog.setCreateTime(localDateTime);
		guaranteeConfirmLog.setUpdateTime(localDateTime);
		guaranteeConfirmLog.setAmount(guaranteeConfirmIssueRespDto.getAmount());
		guaranteeConfirmLog.setAcctStatus(guaranteeConfirmIssueRespDto.getStatus());
		return guaranteeConfirmLog;
	}

	private GuaranteeConfirmIssueReqDto pageGuaranteeConfirmIssueReqDto(MchOrdLog mchOrdLog,GuaranteeReqDto reqContentDto) {
		GuaranteeConfirmIssueReqDto guaranteeConfirmIssueReqDto = new GuaranteeConfirmIssueReqDto();
		guaranteeConfirmIssueReqDto.setBizSysId(mchOrdLog.getBizSysId());//系统编号
		guaranteeConfirmIssueReqDto.setBizUsrId(mchOrdLog.getMerchantId());//收款方用户号（二级商户号）
		guaranteeConfirmIssueReqDto.setConfirmOrderId(reqContentDto.getMchOrdId());//担保交易确认订单号
		guaranteeConfirmIssueReqDto.setReqConfirmId(reqContentDto.getReqConfirmId());//担保交易确认请求订单号
		return guaranteeConfirmIssueReqDto;
	}

	private GuaranteeRespDto pageGuaranteeRespDto(PublicOrderDto publicOrderDto,GuaranteeReqDto reqContentDto) {
		GuaranteeRespDto guaranteeRespDto = new GuaranteeRespDto();
		MchOrdOnlinePayLog mchOrdOnlinePayLog = publicOrderDto.getMchOrdOnlinePayLog();
		MchOrdLog mchOrdLog = publicOrderDto.getMchOrdLog();
		OrdLog ordLog = publicOrderDto.getOrdLog();
		guaranteeRespDto.setMchOrdId(mchOrdLog.getMchOrdId());//商户请求订单号
		guaranteeRespDto.setMchPayOrdId(mchOrdOnlinePayLog.getMchPayOrdId());//商户支付订单号
		guaranteeRespDto.setPayOrdId(ordLog.getPayOrdId());//支付订单号
		guaranteeRespDto.setReqConfirmId(reqContentDto.getReqConfirmId());//确认结算请求流水号
		guaranteeRespDto.setReqOrdId(ordLog.getReqOrdId());//请求订单号
		guaranteeRespDto.setSettleAmt(mchOrdLog.getOrdAmt());//结算金额
		return guaranteeRespDto;
	}

}
