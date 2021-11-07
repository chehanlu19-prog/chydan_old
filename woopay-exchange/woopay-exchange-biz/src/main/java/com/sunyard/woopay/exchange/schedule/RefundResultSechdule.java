package com.sunyard.woopay.exchange.schedule;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CommonException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.channel.dto.OrdRefQueryReqDto;
import com.sunyard.woopay.service.channel.dto.OrdRfdQueryRespDto;
import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import com.sunyard.woopay.service.channel.feign.AlipayServiceFeign;
import com.sunyard.woopay.service.channel.feign.ChannelFeign;
import com.sunyard.woopay.service.channel.feign.WechatServiceFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.order.dto.AllOrderSDto;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.OrdLog;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author wd
 * @program: woopay
 * @description: 退款结果补偿任务
 * @date 2021-04-29 09:56:26
 * @Version 1.0
 */
@Slf4j
@Service
public class RefundResultSechdule {

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired
	private AlipayServiceFeign alipayServiceFeign;

	@Autowired
	private WechatServiceFeign wechatServiceFeign;

	@Autowired
	private ChannelFeignFactory channelFeignFactory;

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Value("${order.direct3.exchange.name}")
	private String exchangeName;

	@Value("${order.direct3.report.key}")
	private String routeKey;


	public void refundResultDeal(){
		try{
//			log.info("===============退款轮询任务开始");
			//1.查询退款状态为渠道退款中状态，记账状态为成功的退款流水
			ResponseDto<List<RefOrdLog>> refOrderListResponse =  woopayOrderFeign.queryRefOrdersByAcctStatus(AcctStatusEnum.SUCCESS.getCode(), SecurityConstants.FROM_IN);
			//2.根据查询的退款流水
			List<RefOrdLog> refOrdLogList = refOrderListResponse.getBizContent();
			if(refOrdLogList == null || refOrdLogList.size() == 0){
				log.info("不存在退款记账成功的流水！");
				return;
			}
			ResponseDto<OrdRfdQueryRespDto> ordRfdQueryRespDtoResponseDto = null;
			for(RefOrdLog refOrdLog: refOrdLogList) {
				//退款失败的退款订单和需要再次放回退款下账结果队列继续进行退款(组装退款下账成功结果信息到退款下账结果队列中)
				OrderStatusDealDto orderStatusDealDto = pageOrderStatusDealDto(refOrdLog);
				ResponseDto<AllOrderSDto> allOrderSDtoResponseDto = woopayOrderFeign.searchPublicOrders(orderStatusDealDto, SecurityConstants.FROM_IN);
				if (!allOrderSDtoResponseDto.isSuccess()) {
					log.error("请求订单服务查询订单信息集失败，失败原因：{}", allOrderSDtoResponseDto.getSubMsg());
					throw new CommonException(allOrderSDtoResponseDto.getSubCode(), allOrderSDtoResponseDto.getSubMsg());
				}
				AllOrderSDto allOrderSDto = allOrderSDtoResponseDto.getBizContent();
				if (allOrderSDto == null) {
					log.error("查询订单信息集失败！");
					throw new CommonException("PAY_ORDER_QUERY_NULL", "支付订单集查询不存在！");
				}
				if (RefStatusEnum.SUCCESS.getCode().equals(refOrdLog.getTxnStatus()) || RefStatusEnum.INIT.getCode().equals(refOrdLog.getTxnStatus())) {
					//退款成功的和系统已受理的退款订单信息不做处理
					continue;
				} else if (RefStatusEnum.FAIL.getCode().equals(refOrdLog.getTxnStatus()) || RefStatusEnum.WAIT.getCode().equals(refOrdLog.getTxnStatus())) {
					//模拟放进账户系统下账结果队列中
					sendRefAcctResultMsgToMq(allOrderSDto, refOrdLog);
				} else if (RefStatusEnum.REFING.getCode().equals(refOrdLog.getTxnStatus())) {
					//通道退款中状态的退款订单处理(主要时中金支付退款订单：查询中金通道查询接口，并更新结果状态)
					OrdRefQueryReqDto ordRefQueryReqDto = pageOrdRefQueryReqDto(refOrdLog);
					ChannelFeign channelFeign = channelFeignFactory.getFeign(refOrdLog.getGateChnId());
					ordRfdQueryRespDtoResponseDto = channelFeign.orderRfdQuery(ordRefQueryReqDto, SecurityConstants.FROM_IN);
					if (ordRfdQueryRespDtoResponseDto == null) {
						log.error("渠道{}服务异常！", refOrdLog.getGateChnId());
						continue;
					}
					OrdRfdQueryRespDto ordRfdQueryRespDto = ordRfdQueryRespDtoResponseDto.getBizContent();
					if(ordRfdQueryRespDto == null){
						//模拟放进账户系统下账结果队列中
						sendRefAcctResultMsgToMq(allOrderSDto, refOrdLog);
						continue;
					}
					//退款失败的退款订单和需要再次放回退款下账结果队列继续进行退款(组装退款下账成功结果信息到退款下账结果队列中)
					if (RefStatusEnum.SUCCESS.getCode().equals(ordRfdQueryRespDto.getRefStatus()) || RefStatusEnum.FAIL.getCode().equals(ordRfdQueryRespDto.getRefStatus())) {
						updateRefOrdersAndOriOrders(refOrdLog, orderStatusDealDto, allOrderSDto, ordRfdQueryRespDto.getRefStatus());
					} else {
						updateRefOrdersAndOriOrders(refOrdLog, orderStatusDealDto, allOrderSDto, ordRfdQueryRespDto.getRefStatus());
					}
				}
			}
//			log.info("===============退款轮询任务结束===========================================");
		}catch (Exception e){
			log.error("退款补偿流程出现异常！异常原因：{}",e);
		}

	}

	private void sendRefAcctResultMsgToMq(AllOrderSDto allOrderSDto, RefOrdLog refOrdLog) {
		// 组装消息内容
		MessageDto messageDto = new MessageDto();
		messageDto.setMessageId(String.valueOf(UUID.randomUUID()));

		// 退款详情
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		orderStatusDealDto.setBizSysId(allOrderSDto.getOrdLog().getBizSysId());
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUNDACCT.getCode());
		orderStatusDealDto.setMerChantId(allOrderSDto.getMchOrdLogList().get(0).getMerchantId());
		orderStatusDealDto.setMchOrdId(allOrderSDto.getMchOrdLogList().get(0).getMchOrdId());
		orderStatusDealDto.setReqRefOrdId(refOrdLog.getReqRefOrdId());
		orderStatusDealDto.setRefOrdId(refOrdLog.getRefOrdId());
		orderStatusDealDto.setReqOrdId(allOrderSDto.getOrdLog().getReqOrdId());
		orderStatusDealDto.setChnReqPayOrdId(allOrderSDto.getOrdLog().getChnReqPayOrdId());
		orderStatusDealDto.setAcctStatus(AcctStatusEnum.SUCCESS.getCode());
		orderStatusDealDto.setRefAmt(refOrdLog.getRefAmt());
		messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDto));
		messageDto.setNotifyCount(0);
		messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

		// 将消息数据，携带绑定键值，发送到交换机
		rabbitService.sendMsgDelay(
				exchangeName,
				routeKey, messageDto, 0);
		log.info("退款请求订单号为：{}的订单重新放回下账结果队列！",refOrdLog.getReqRefOrdId());
	}

	/**
	 * 更新退款订单信息状态及其原订单信息状态
	 * @param refOrdLog
	 * @param orderStatusDealDto
	 * @param allOrderSDto
	 * @param refStatus
	 */
	private void updateRefOrdersAndOriOrders(RefOrdLog refOrdLog,OrderStatusDealDto orderStatusDealDto,AllOrderSDto allOrderSDto,String refStatus) {
		//原退款订单已经下账成功，且查询到当前商户订单退款已经退款成功，所以只需要更新原退款订单的交易状态为成功，原商户订单及主订单信息更新
		if(RefStatusEnum.SUCCESS.equals(refStatus)){
			orderStatusDealDto.setUpdateRefCntFlag(true);
		}else{
			orderStatusDealDto.setUpdateRefCntFlag(false);
		}
		refOrdLog.setTxnStatus(RefStatusEnum.SUCCESS.getCode());
		updateOrdersPayResultStatus(refOrdLog,allOrderSDto,orderStatusDealDto);
	}

	private void updateOrdersPayResultStatus(RefOrdLog refOrdLog, AllOrderSDto allOrderSDto, OrderStatusDealDto orderStatusDealDto) {
		orderStatusDealDto.setRefOrdId(refOrdLog.getRefOrdId());
		orderStatusDealDto.setReqRefOrdId(refOrdLog.getReqRefOrdId());
		orderStatusDealDto.setRefTxnStatus(refOrdLog.getTxnStatus());
		orderStatusDealDto.setRefOrdLog(JsonUtils.toJsonString(refOrdLog));
		log.info("需要更新的订单信息：{}",JsonUtils.toJsonString(orderStatusDealDto));
		ResponseDto responseDto = woopayOrderFeign.dealPayResultStatus(orderStatusDealDto,SecurityConstants.FROM_IN);
		log.info("收到订单服务响应的更新结果为：{}",JsonUtils.toJsonString(responseDto));
		if(responseDto.isSuccess()){
			boolean result = (boolean) responseDto.getBizContent();
			if(result){
				//1.筛选当前退款的原商户订单
				MchOrdLog mchOrdLog = allOrderSDto.getMchOrdLogList().get(0);
				//发送退款异步通知
				sendNotifyToBizSysTem(refOrdLog,mchOrdLog,allOrderSDto.getOrdLog());
				log.info("退款订单流程： 订单更新完毕！.........");
				return;
			}
		}
		log.error("订单状态更新失败！");
		return;
	}

	/**
	 * 发送退款通知给对应业务系统
	 * @param refOrdLog
	 * @param mchOrdLog
	 * @param ordLog
	 */
	private void sendNotifyToBizSysTem(RefOrdLog refOrdLog,MchOrdLog mchOrdLog,OrdLog ordLog) {
		//如果订单已发送退款结果通知
		if(IsNotifyFlagEnum.YES.getCode().equals(mchOrdLog.getIsNotify())){
			if(mchOrdLog.getRefAmt().compareTo(mchOrdLog.getOrdAmt())>=0){
				log.info("商户请求订单号为{}的退款结果通知已发送！",mchOrdLog.getMchOrdId());
				return;
			}
		}
		MessageNotifyRequestDto messageNotifyRequestDto = pageMessageNotifyRequestDto(refOrdLog,mchOrdLog,ordLog);
		R<MessageNotifyResponseDto> responseDtoR = messageNotifyFeign.postMessage(messageNotifyRequestDto);
		if(responseDtoR == null || responseDtoR.getData() == null){
			log.error("发送交易结果通知到业务系统：{} 失败！",mchOrdLog.getBizSysId());
		}
		if(responseDtoR.getData()!=null){
			log.info("消息已经通知成功给了业务系统：{}，消息受理结果：{}(S-成功 F-失败)",mchOrdLog.getBizSysId(),responseDtoR.getData().getResult());
			//计算商户单待退金额
			BigDecimal refAmt = mchOrdLog.getRefAmt().add(refOrdLog.getRefAmt());
			if("S".equals(responseDtoR.getData().getResult()) && mchOrdLog.getOrdAmt().compareTo(refAmt)==0){
				mchOrdLog.setIsNotify(IsNotifyFlagEnum.YES.getCode());
				woopayOrderFeign.updateMchOrderSendMessageFlag(mchOrdLog,SecurityConstants.FROM_IN);
			}
		}
	}

	/**
	 * 组装消息通知请求参数
	 * @param refOrdLog
	 * @param mchOrdLog
	 * @param ordLog
	 * @return
	 */
	private MessageNotifyRequestDto pageMessageNotifyRequestDto(RefOrdLog refOrdLog,MchOrdLog mchOrdLog,OrdLog ordLog) {
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		//事件编号
		messageNotifyRequestDto.setEventId("202104090002");
		//系统编号
		messageNotifyRequestDto.setSystemId(mchOrdLog.getBizSysId());
		Map<String ,String> contentMap =  new HashMap<>();
//		contentMap.put("payChannelType",mchOrdLog.getGateChnId());
		contentMap.put("mchOrdId",mchOrdLog.getMchOrdId());
		contentMap.put("refOrdId",refOrdLog.getRefOrdId());
		contentMap.put("refundAmt",refOrdLog.getRefAmt().toString());
		contentMap.put("result",refOrdLog.getTxnStatus());
		String content = JsonUtils.toJsonString(contentMap);
		//消息内容
		messageNotifyRequestDto.setContent(content);
		//通知地址(后续如果增加了业务系统中的配置的通知地址，如果订单中为获取到通知地址，则从业务系统中获取)
		String refResultNotifyUrl = txnBaseFeign.selectNotifyUrlByBizAndType(ordLog.getBizSysId(), NotifyTypeEnum.REF_RESULT.getCode(), SecurityConstants.FROM_IN).getBizContent();
		messageNotifyRequestDto.setDestination(refResultNotifyUrl);
		return messageNotifyRequestDto;
	}


	/**
	 * @param refOrdLog
	 * @return
	 */
	private OrderStatusDealDto pageOrderStatusDealDto(RefOrdLog refOrdLog) {
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		orderStatusDealDto.setBizSysId(refOrdLog.getBizSysId());
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUNDACCT.getCode());
		orderStatusDealDto.setPayOrdId(refOrdLog.getOrgPayOrdId());
		orderStatusDealDto.setMchOrdId(refOrdLog.getOrgReqOrdId());
		orderStatusDealDto.setMerChantId(refOrdLog.getBizUsrId());
		return orderStatusDealDto;
	}

	/**
	 * 组装退款查询请求参数
	 * @param refOrdLog
	 * @return
	 */
	private OrdRefQueryReqDto pageOrdRefQueryReqDto(RefOrdLog refOrdLog) {
		//查询原交易主订单信息
		ResponseDto<OrdLog> ordLogResponseDto = woopayOrderFeign.selectOrdLog(refOrdLog.getBizSysId(),null,refOrdLog.getOrgPayOrdId());
		if(ordLogResponseDto == null){
			log.error("请求订单服务出现异常！");
		}
		OrdLog ordLog = ordLogResponseDto.getBizContent();
		if(ordLog == null){
			log.error("原支付主订单查询失败！");
		}
		OrdRefQueryReqDto ordRefQueryReqDto = new OrdRefQueryReqDto();
		ordRefQueryReqDto.setBizSysId(refOrdLog.getBizSysId());
		ordRefQueryReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());
		ordRefQueryReqDto.setRefOrdId(refOrdLog.getRefOrdId());
		ordRefQueryReqDto.setAppType(ordLog.getAppType());
		return ordRefQueryReqDto;
	}
}
