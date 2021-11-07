package com.sunyard.woopay.exchange.async;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.BaseRespContentDto;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CommonException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.security.token.util.JsonUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.async.pageUtil.PageParamUtil;
import com.sunyard.woopay.exchange.rabbitmq.config.RabbitDelayConfig;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeReceiptIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.ImmediateReceiptIssueReqDto;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.calc.entity.QueueErrorLog;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.order.dto.AllOrderSDto;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author wd
 * @program: woopay
 * @description: 支付结果处理----渠道方
 * @date 2021-04-07 10:55:28
 * @Version 1.0
 */
@Slf4j
@Component
public class PayResultDealChannelMessage {

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired
	private ApplicationApi applicationApi;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private RabbitDelayConfig rabbitDelayConfig;

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${order.direct2.autoDelete}")
	private boolean autoDelete;

	@Value("${order.direct2.exchange.name}")
	private String exchangeName;

	@Value("${order.direct2.report.key}")
	private String routeKey;

	@Value("${order.direct4.exchange.name}")
	private String acctExchangeName;

	@Value("${order.direct4.report.key}")
	private String acctRouteKey;

	@Value("${order.direct2.queue.name}")
	private String queueName;

	@Value("${order.maxRetries}")
	private int maxRetries;

	@RabbitListener(queues="${order.direct2.queue.name}")
	@RabbitHandler
	public void dealPayResultStatusByChannel(MessageDto messageDto, Channel channel, Message message) throws IOException {
		OrderStatusDealDto orderStatusDealDto = JsonUtils.jsonStrToBean(messageDto.getMessageData(), OrderStatusDealDto.class);
		try {
			if(orderStatusDealDto == null){
				log.error("收到渠道服务处理支付成功结果队列中信息数据不存在！");
				throw new CommonException("GET_MESSAGE_IS_NULL","获取到的队列中的数据为空！");
			}
			log.info("收到渠道方支付结果队列中的消息:{}",JsonUtils.toJsonString(orderStatusDealDto));
			//消息参数校验
			orderStatusDealDto.validateParam();
			//根据支付结果信息去更新对应订单信息(更新订单状态)
			updateOrdersStatus(orderStatusDealDto);
			//根据队列中的消息查询订单服务该队列关联的订单信息集
			AllOrderSDto allOrderSDto = queryOrders(orderStatusDealDto);
			OrdLog ordLog = allOrderSDto.getOrdLog();
			//获取支付渠道
			String payChannelType = getPayChannelType(allOrderSDto);
			//发送支付结果通知给对应业务系统
			sendNotifyToBizSysTem(ordLog,payChannelType);
			//查询业务系统类型
			R response = txnBaseFeign.findOneBizSys(ordLog.getBizSysId(), SecurityConstants.FROM_IN);
			if (response.getData() == null) {
				log.error("请求基础交易服务[woopay-calc]查询业务系统信息失败,失败原因：{}",response.getMsg());
				throw new CommonException("TXN_BASE_SERVICE_ERROR","请求基础交易服务查询业务系统信息失败！");
			}
			//解析业务系统信息
			BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(response.getData()), BizSysInfo.class);
			//直连交易无需记账，模拟记账成功结果并放入记账结果队列
			if(BizSysTypeEnum.DirectLink.getCode().equals(bizSysInfo.getType())){
				//直接更新订单状态信息（因直营商户无需进行记账，故直接将放到记账结果队列中）
                sendAcctResultToMq(allOrderSDto);
			}else{
				//订单为待记账状态，方才需要发送到账户系统进行记账
				if(AcctStatusEnum.INIT.getCode().equals(ordLog.getAcctStatus())){
					log.info("开始发送账户服务进行相应记账");
					sendAccountService(allOrderSDto,ordLog,message,channel);
				}
			}
		} catch (CommonException e) {//测试出现异常时消息会不会重回队列
			log.error("处理第三方支付结果流程出现异常！异常原因：",e);
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			// 重新放入队列
			retryToMq(messageDto,e);
			log.info("该消息已返回退款信息队列.......................等待下次处理。");
		}catch (RuntimeException e){
			log.error("处理第三方支付结果流程出现运行超时异常！异常信息：",e.getMessage());
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			// 重新放入队列
			retryToMq(messageDto, e);
		} catch (Exception e){
			// 不可重试
			log.error("处理记账结果队列信息失败!失败原因：", e);
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
		}
		log.info("异步接收处理渠道支付结果队列消息完毕！");
	}

	private String getPayChannelType(AllOrderSDto allOrderSDto) {
		return allOrderSDto.getMchOrdLogList().get(0).getGateChnId();
	}

	/**
	 * 组装异常队列信息
	 * @param e
	 * @param messageDto
	 * @return
	 */
	private QueueErrorLog pageQueueErrorLog(Exception e, MessageDto messageDto,String queueName) {
		QueueErrorLog queueErrorLog = new QueueErrorLog();
		queueErrorLog.setId(sequence.nextNo());
		queueErrorLog.setQueueName(queueName);
		queueErrorLog.setErrorCode(e.toString().substring(0,120));
		queueErrorLog.setErrorMsg(e.getMessage());
		queueErrorLog.setCreateTime(LocalDateTime.now());
		queueErrorLog.setMessage(JsonUtils.toJsonString(messageDto));
		return queueErrorLog;
	}

	/**
	 * 模拟记账成功信息存放到成功的队列
	 * @param allOrderSDto
	 */
	private void sendAcctResultToMq(AllOrderSDto allOrderSDto) {
		// 组装消息内容
		MessageDto messageDto = new MessageDto();
		messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
		List<OrderStatusDealDto> orderStatusDealDtos = new ArrayList<>();
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.PAYACCT.getCode());
		orderStatusDealDto.setMchOrdId(allOrderSDto.getMchOrdLogList().get(0).getMchOrdId());
		orderStatusDealDto.setReqOrdId(allOrderSDto.getOrdLog().getReqOrdId());
		orderStatusDealDto.setChnReqPayOrdId(allOrderSDto.getOrdLog().getChnReqPayOrdId());
		orderStatusDealDto.setBizSysId(allOrderSDto.getOrdLog().getBizSysId());
		orderStatusDealDto.setMerChantId(allOrderSDto.getMchOrdLogList().get(0).getMerchantId());
		orderStatusDealDto.setAcctStatus(AcctStatusEnum.SUCCESS.getCode());
		orderStatusDealDto.setAcctDate(DateUtils.getDate());
		orderStatusDealDtos.add(orderStatusDealDto);
		messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDtos));
		messageDto.setNotifyCount(0);
		messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		log.info("直连交易开始模拟记账成功结果，并将其放入记账结果队列，放入队列的信息：{}",JSONObject.toJSONString(messageDto));
		rabbitService.sendMsgDelay(
				acctExchangeName,
				acctRouteKey, messageDto, 0);
	}

	/**
	 * 重新放入队列，延时模式
	 * @param messageDto
	 * @param e
	 */
	private void retryToMq(MessageDto messageDto, Exception e){
		// 存放队列（延迟处理）
		int notifyCount = messageDto.getNotifyCount();
		if(notifyCount>maxRetries){
			// 从队列移除
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
			return;
		}
		notifyCount ++;
		messageDto.setNotifyCount(notifyCount);
		// 延时时间
		Integer delayTime = rabbitDelayConfig.compensationRule().get(messageDto.getNotifyCount());
		if(delayTime ==null){
			delayTime = 10;
		}
		rabbitService.sendMsgDelay(
				exchangeName,
				routeKey, messageDto, delayTime);
	}

	/**
	 * 发送账户系统进行记账
	 * @param allOrderSDto
	 * @param ordLog
	 * @param message
	 * @param channel
	 */
	private void sendAccountService(AllOrderSDto allOrderSDto,OrdLog ordLog,Message message,Channel channel) throws IOException {
		ResponseDto responseDto = null;
		//担保交易
		if(AcctTypeEnum.GUARANTEE.getCode().equals(ordLog.getSettleType())){
			GuaranteeReceiptIssueReqDto guaranteePaymentIssueReqDto = PageParamUtil.pageGuaranteePaymentIssueReqDto(allOrderSDto);
			log.info("请求账户系统进行担保交易记账的请求信息：{}",JsonUtils.toJsonString(guaranteePaymentIssueReqDto));
			responseDto = applicationApi.guaranteeOrderCreate(guaranteePaymentIssueReqDto, SecurityConstants.FROM_IN);
			if(responseDto == null){
				throw new CommonException("ACCOUNT_SERVICE_CONNECT_ERROR","账户服务不可用！");
			}
		//即时到账
		}else if(AcctTypeEnum.IMMEDIATE.getCode().equals(ordLog.getSettleType())){
			ImmediateReceiptIssueReqDto immediateReceiptIssueReqDto = PageParamUtil.pageImmediateReceiptIssueReqDto(allOrderSDto);
			log.info("请求账户系统进行及时到账交易记账的请求信息：{}",JsonUtils.toJsonString(immediateReceiptIssueReqDto));
			responseDto = applicationApi.immediateOrderCreate(immediateReceiptIssueReqDto, SecurityConstants.FROM_IN);
			if(responseDto == null){
				throw new CommonException("ACCOUNT_SERVICE_CONNECT_ERROR","账户服务不可用！");
			}
		}
		if( !RespCode.SUCCESS.getCode().equals(responseDto.getCode())){
			log.error("与账户系统交易失败！账户系统返回错误码：{},错误信息：{}",responseDto.getSubCode(),responseDto.getSubMsg());
			throw new CommonException(responseDto.getSubCode(),responseDto.getSubMsg());
		}
		BaseRespContentDto baseRespContentDto = ConvertUtils.convertData(responseDto.getBizContent(),BaseRespContentDto.class);
		//下单交易已受理,可以移除该条队列中的消息
		if(null != baseRespContentDto && baseRespContentDto.getResult()){
			log.info("=================账户系统已经成功受理该支付订单的记账！");
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),autoDelete);
			return;
		}else{
			log.error("账户系统担保交易受理失败！");
			throw new CommonException("ACCT_DEAL FAIL","账户系统担保交易受理失败！");
		}
	}

	/**
	 * 更新订单状态
	 * @param orderStatusDealDto
	 * @return
	 */
	private boolean updateOrdersStatus(OrderStatusDealDto orderStatusDealDto) {
		ResponseDto  updateResponseDto= woopayOrderFeign.dealPayResultStatus(orderStatusDealDto, SecurityConstants.FROM_IN);
		if(!RespCode.SUCCESS.getCode().equals(updateResponseDto.getCode())){
			log.error("请求订单服务出现异常！");
			throw new CommonException(updateResponseDto.getSubCode(), updateResponseDto.getSubMsg());
		}
		boolean result = (boolean) updateResponseDto.getBizContent();
		log.info("订单支付结果信息更新完毕，更新结果：{}",result);
		if(!result){
			log.error("订单支付结果信息更新失败！");
			throw new CommonException("PAY_ORDER_UPDATE_FAIL", "支付订单状态更新失败！");
		}
		return true;
	}

	/**
	 * 查询订单集
	 * @param orderStatusDealDto
	 * @return
	 */
	private AllOrderSDto queryOrders(OrderStatusDealDto orderStatusDealDto) {
		ResponseDto<AllOrderSDto> allOrderSDtoResponseDto = woopayOrderFeign.searchPublicOrders(orderStatusDealDto, SecurityConstants.FROM_IN);
		if(!RespCode.SUCCESS.getCode().equals(allOrderSDtoResponseDto.getCode())){
			log.error("请求订单服务查询订单信息集失败，失败原因：{}",allOrderSDtoResponseDto.getSubMsg());
			throw new CommonException("PAY_ORDER_QUERY_FAIL", "支付订单集查询失败！");
		}
		AllOrderSDto allOrderSDto = allOrderSDtoResponseDto.getBizContent();
		if(allOrderSDto == null){
			log.error("查询订单信息集失败！");
			throw new CommonException("PAY_ORDER_QUERY_NULL", "支付订单集查询不存在！");
		}
		return allOrderSDto;
	}

	/**
	 * 发送通知给对应业务系统
	 * @param ordLog
	 */
	private void sendNotifyToBizSysTem(OrdLog ordLog,String payChannelType) {
		//如果订单已发送支付结果通知
		if(IsNotifyFlagEnum.YES.getCode().equals(ordLog.getIsNotify())){
			return;
		}
		MessageNotifyRequestDto messageNotifyRequestDto = pageMessageNotifyRequestDto(ordLog,payChannelType);
		R<MessageNotifyResponseDto> responseDtoR = messageNotifyFeign.postMessage(messageNotifyRequestDto);
		if(responseDtoR == null || responseDtoR.getData() == null){
			log.error("发送交易结果通知到业务系统：{} 失败！",ordLog.getBizSysId());
		}
		if(responseDtoR.getData()!=null){
			log.info("消息已经通知成功给了业务系统：{}，消息受理结果：{}(S-成功 F-失败)",ordLog.getBizSysId(),responseDtoR.getData().getResult());
			if("S".equals(responseDtoR.getData().getResult())){
				ordLog.setIsNotify(IsNotifyFlagEnum.YES.getCode());
				woopayOrderFeign.updateOrderSendMessageFlag(ordLog,SecurityConstants.FROM_IN);
			}
		}
	}


	/**
	 * 组装消息通知请求参数
	 * @param ordLog
	 * @param payChannelType
	 * @return
	 */
	private MessageNotifyRequestDto pageMessageNotifyRequestDto(OrdLog ordLog,String payChannelType) {
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		//事件编号
		messageNotifyRequestDto.setEventId("202104090001");
		//系统编号
		messageNotifyRequestDto.setSystemId(ordLog.getBizSysId());
		Map<String ,String> contentMap =  new HashMap<>();
		contentMap.put("payChannelType",payChannelType);
		contentMap.put("reqOrdId",ordLog.getReqOrdId());
		contentMap.put("payOrdId",ordLog.getPayOrdId());
		contentMap.put("result",ordLog.getTxnStatus());
		String content = JsonUtils.toJsonString(contentMap);
		//消息内容
		messageNotifyRequestDto.setContent(content);
		//通知地址(后续如果增加了业务系统中的配置的通知地址，如果订单中为获取到通知地址，则从业务系统中获取)
		String payResultNotifyUrl = ordLog.getNotifyUrl();
		if(StringUtils.isEmpty(payResultNotifyUrl)){
			ResponseDto<String> responseDto = txnBaseFeign.selectNotifyUrlByBizAndType(ordLog.getBizSysId(), NotifyTypeEnum.PAY_RESULT.getCode(),SecurityConstants.FROM_IN);
			payResultNotifyUrl = responseDto.getBizContent();
			if(payResultNotifyUrl == null || payResultNotifyUrl == ""){
				log.error("业务系统{}的支付结果通知地址未配置！",ordLog.getBizSysId());
			}
		}
		messageNotifyRequestDto.setDestination(payResultNotifyUrl);
		return messageNotifyRequestDto;
	}


}
