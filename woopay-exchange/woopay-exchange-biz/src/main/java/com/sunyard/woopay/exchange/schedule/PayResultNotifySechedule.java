package com.sunyard.woopay.exchange.schedule;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AsyncFunctionFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.GateChnTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.util.JsonUtils;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.service.channel.dto.OrderQueryReqDto;
import com.sunyard.woopay.service.channel.dto.OrderQueryRespDto;
import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import com.sunyard.woopay.service.channel.feign.AlipayServiceFeign;
import com.sunyard.woopay.service.channel.feign.ChannelFeign;
import com.sunyard.woopay.service.channel.feign.WechatServiceFeign;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * @author wd
 * @program: woopay
 * @description: 支付结果通知补偿任务
 * @date 2021-04-28 10:49:27
 * @Version 1.0
 */
@Slf4j
@Service
public class PayResultNotifySechedule {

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

	@Value("${order.direct2.exchange.name}")
	private String exchangeName;

	@Value("${order.direct2.report.key}")
	private String routeKey;


	public void payResultTxnStautsFlush(){
		try {
			//1.查询支付状态为等待支付的订单
			ResponseDto<List<OrdLog>> listReseponse = woopayOrderFeign.selectOrdLogsByTxnStatus(TradeStatusEnum.WAIT.getCode());
			if(listReseponse == null){
				log.error("订单服务访问失败！");
				return;
			}
			List<OrdLog> ordLogList = listReseponse.getBizContent();
			if(ordLogList == null || ordLogList.size()==0){
				log.debug("不存在待支付的订单");
				return;
			}

			//2.根据其订单流水号查询对应渠道的支付结果
			for(OrdLog ordLog : ordLogList){
				//查询商户订单中的上次支付过的网关渠道
				log.info("发送到订单服务的请求参数：【业务系统：{} ，支付订单号：{}】", ordLog.getBizSysId(), ordLog.getPayOrdId());
				String gateChnId = woopayOrderFeign.selectMchOrdLogGateChnIdByMasterOrdId(ordLog.getBizSysId(), ordLog.getPayOrdId()).getBizContent();
				if (gateChnId == null) {
					continue;
				}
				OrderQueryReqDto orderQueryReqDto = pageOrderQueryReqDto(ordLog);
				ChannelFeign channelFeign = channelFeignFactory.getFeign(gateChnId);
				ResponseDto<OrderQueryRespDto> orderQueryRespDtoResponseDto = channelFeign.orderQuery(orderQueryReqDto);
				if(orderQueryRespDtoResponseDto == null){
					log.error("{}渠道服务不可用！",gateChnId);
					continue;
				}
				OrderQueryRespDto orderQueryRespDto = orderQueryRespDtoResponseDto.getBizContent();
				log.info("收到渠道{}返回的订单信息查询结果{}",gateChnId,JsonUtils.toJsonString(orderQueryRespDto));
				if(orderQueryRespDto == null){
					log.info("访问渠道查询原支付订单号payOrdId{}未在渠道{}进行支付！",ordLog.getPayOrdId(), GateChnTypeEnum.get(gateChnId).getMsg());
					continue;
				}
				//中金渠道，如果未返回渠道流水号和 时间 暂时不做处理   ============
				if((GateChnTypeEnum.ZJB2B.getCode().equals(gateChnId) ||
						GateChnTypeEnum.ZJB2C.getCode().equals(gateChnId)) &&
						(StringUtils.isEmpty(orderQueryRespDto.getChnOrdId()) ||
								StringUtils.isEmpty(orderQueryRespDto.getChnDate())) ){
					continue;
				}
				//3.根据其渠道查询到的支付结果，将其放到支付结果队列中;
				log.info("开始将需要更新的订单信息存放到队列中............");
				//组装订单信息更新内容
				OrderStatusDealDto orderStatusDealDto = pageOrderStatusDealDto(ordLog,orderQueryRespDto);
				// 放到队列中
				String message = JsonUtils.toJsonString(orderStatusDealDto);
				log.info("放入到队列中的订单结果信息【{}】：", JSONObject.toJSON(orderStatusDealDto));
				//将支付成功的订单放入队列中
				MessageDto messageDto = pageMessageDto(message);
				rabbitService.sendMsgDelay(
						exchangeName,
						routeKey, messageDto, 0);
				log.info("支付结果补偿任务=======业务系统{}，支付订单号为{}的订单信息已放到渠道支付结果队列中！",ordLog.getBizSysId(),ordLog.getPayOrdId());
			}
		}catch(Exception e){
			log.error("支付结果通知补偿任务出现失败，失败原因：{}",e.getMessage());
		}
	}

	/**
	 * 组装队列消息
	 * @param message
	 * @return
	 */
	private MessageDto pageMessageDto(String message) {
		MessageDto messageDto = new MessageDto();
		messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
		messageDto.setNotifyCount(0);
		messageDto.setCreateTime(DateUtils.getDateTime());
		messageDto.setMessageData(message);
		return messageDto;
	}

	private OrderStatusDealDto pageOrderStatusDealDto(OrdLog ordLog, OrderQueryRespDto orderQueryRespDto) {
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		//系统编号
		orderStatusDealDto.setBizSysId(ordLog.getBizSysId());
		//付款方用户号
		orderStatusDealDto.setBizUsrId(ordLog.getBizUsrId());
		//请求订单号
		orderStatusDealDto.setReqOrdId(ordLog.getReqOrdId());
		//支付订单号
		orderStatusDealDto.setPayOrdId(ordLog.getPayOrdId());
		//渠道请求支付流水号
		orderStatusDealDto.setChnReqPayOrdId(ordLog.getChnReqPayOrdId());
		//流程类型
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.PAY.getCode());
		//交易结果状态
		orderStatusDealDto.setTxnStatus(orderQueryRespDto.getTxnStatus());
		//渠道返回流水号
		orderStatusDealDto.setBackSeqId(orderQueryRespDto.getChnOrdId());
		//渠道支付时间 支付时间
		orderStatusDealDto.setBackTime(orderQueryRespDto.getChnDate());
		//初始化重回队列次数
		orderStatusDealDto.setCount(0);
		return orderStatusDealDto;
	}

	/**
	 * 组装支付宝渠道订单查询请求参数
	 * @param ordLog
	 * @return
	 */
	private OrderQueryReqDto pageOrderQueryReqDto(OrdLog ordLog) {
		OrderQueryReqDto orderQueryReqDto = new OrderQueryReqDto();
		orderQueryReqDto.setPayOrdId(ordLog.getChnReqPayOrdId());
		orderQueryReqDto.setAppType(ordLog.getAppType());
		return orderQueryReqDto;
	}
}
