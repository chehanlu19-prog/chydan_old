package com.sunyard.woopay.exchange.async;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AsyncFunctionFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.BizSysTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.RefStatusEnum;
import com.sunyard.woopay.common.core.dto.BaseRespContentDto;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CommonException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.util.JsonUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.rabbitmq.config.RabbitDelayConfig;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundQueryIssueReqDto;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.calc.entity.QueueErrorLog;
import com.sunyard.woopay.service.order.dto.AllOrderSDto;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.RefOrdLog;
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
import java.util.List;
import java.util.UUID;

/**
 * @author wd
 * @program: woopay
 * @description: 订单退款异步流程(第一流程  监听核心退款请求信息,调账户服务进行退账)
 * @date 2021-03-16 15:40:29
 * @Version 1.0
 */
@Slf4j
@Component
public class OrderRefundDealAcctByCore {

	@Autowired
	private WoopayOrderFeign orderFeign;

	@Autowired
	private ApplicationApi applicationApi;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	private RabbitDelayConfig rabbitDelayConfig;

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${order.direct1.exchange.name}")
	private String exchangeName;

	@Value("${order.direct1.report.key}")
	private String routeKey;

	@Value("${order.direct3.exchange.name}")
	private String acctExchangeName;

	@Value("${order.direct3.report.key}")
	private String acctRouteKey;

	@Value("${order.direct1.queue.name}")
	private String queueName;

	@Value("${order.maxRetries}")
	private int maxRetries;

	@RabbitListener(queues="${order.direct1.queue.name}")
	@RabbitHandler
	public void refundOrderListenning(MessageDto messageDto, Channel channel, Message message) throws IOException {
		log.info("=====================收到核心服务发起退款队列中的消息:{}", JsonUtils.toJsonString(messageDto));
		OrderStatusDealDto orderStatusDealDto = JsonUtils.jsonStrToBean(messageDto.getMessageData(), OrderStatusDealDto.class);
		try {
			if(null == orderStatusDealDto){
				throw new CommonException("40004","核心服务传递的队列中的退款信息解析异常！");
			}
			log.info("解析到退款队列中的消息:{}", JsonUtils.toJsonString(orderStatusDealDto));
			//消息参数校验
			orderStatusDealDto.validateParam();
			//1.根据退款下账队列中的信息查询所退的商户线上支付订单信息
			ResponseDto<AllOrderSDto> allOrderSDtoResponseDto = orderFeign.searchPublicOrders(orderStatusDealDto, SecurityConstants.FROM_IN);
			if (!allOrderSDtoResponseDto.isSuccess()) {
				log.error("请求订单服务查询订单信息集失败，失败原因：{}", allOrderSDtoResponseDto.getSubMsg());
				throw new CommonException(allOrderSDtoResponseDto.getSubCode(), allOrderSDtoResponseDto.getSubMsg());
			}
			AllOrderSDto allOrderSDto = allOrderSDtoResponseDto.getBizContent();
			if (allOrderSDto == null) {
				log.error("查询订单信息集失败！");
				throw new CommonException("PAY_ORDER_QUERY_NULL", "支付订单集查询不存在！");
			}
			//查询退款订单信息（根据退款下账信息队列中的退款订单号）
			log.info("请求订单服务查询表退款订单信息请求参数【退款订单号：{}，】",orderStatusDealDto.getRefOrdId());
			RefOrdLog refOrdLog = orderFeign.selectRefOrdLogByRefOrdId(orderStatusDealDto.getRefOrdId(), SecurityConstants.FROM_IN).getBizContent();
			log.info("收到订单服务返回的退款订单的信息：{}",JsonUtils.toJsonString(refOrdLog));
			if(refOrdLog == null){
				log.error("查询退款订单信息失败！");
				throw new CommonException("REFUND_ORDER_QUERY_FAIL", "退款订单查询失败！");
			}
			//如果退款订单中的记账状态不是记账成功，则需要发账户服务进行退账
			if (!AcctStatusEnum.SUCCESS.getCode().equals(refOrdLog.getAcctStatus())) {
				//查询业务系统信息
				R response = txnBaseFeign.findOneBizSys(refOrdLog.getBizSysId(), SecurityConstants.FROM_IN);
				if (response.getData() == null) {
					log.error("请求基础交易服务查询业务系统信息失败,失败原因：{}",response.getMsg());
					throw new CommonException("TXN_BASE_SERVICE_ERROR","请求基础交易服务查询业务系统信息失败！");
				}
				BizSysInfo bizSysInfo = JSONUtil.toBean(JSONUtil.parseObj(response.getData()), BizSysInfo.class);
				//直连平台商户无需记账，直接更新订单状态信息
				if(BizSysTypeEnum.DirectLink.getCode().equals(bizSysInfo.getType())) {
					//模拟放进账户系统下账结果队列中
					sendRefundRechargeMsgToMq(allOrderSDto,refOrdLog,channel,message);
				}else{
					//查询账户服务下账状态
					RefundQueryIssueReqDto refundQueryIssueReqDto = pageRefundQueryIssueReqDto(orderStatusDealDto);
					log.info("开始发送账户平台查询原商户请求订单号为：{}的退款订单的下账状态！",refOrdLog.getOrgReqOrdId());
					ResponseDto responseDto = applicationApi.queryAcctStatus(refundQueryIssueReqDto, SecurityConstants.FROM_IN);
					log.info("收到账户平台查询到原商户请求订单号为：{}的退款订单的下账结果：{}",JsonUtils.toJsonString(responseDto));
					//查询存在下账记录
					if (responseDto.isSuccess()) {
						//账户系统已经记账成功则移除该条队列消息
						log.info("账户服务已受理退账请求，等待后续处理..........");
						channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
						return;
					}
					//筛选当前退款所对应的商户订单
					MchOrdLog mchOrdLog = getMchOrdLog(allOrderSDto,orderStatusDealDto);
					//2.查询账户服务不存在下账记录,对原商户订单进行退账
					log.info("开始下账！");
					RefundIssueReqDto refundIssueReqDto = pageRefundIssueReqDto(orderStatusDealDto,mchOrdLog);
					log.info("请求账户系统下账的请求参数：{}",JsonUtils.toJsonString(refundIssueReqDto));
					ResponseDto refundAccountResponseDto = applicationApi.refundAccount(refundIssueReqDto, SecurityConstants.FROM_IN);
					log.info("收到账户系统下账的响应结果：{}",JsonUtils.toJsonString(refundAccountResponseDto));
					if (!refundAccountResponseDto.isSuccess()) {
						//下账失败情况，特殊处理(如果已经下账，则更新订单并继续退款)
						if("ORIGINAL_ACCT_LOG_ALREADY_REFUND".equals(refundAccountResponseDto.getSubCode())){
							log.info("该笔订单退款已下账！");
							//模拟放进账户系统下账结果队列中
							sendRefundRechargeMsgToMq(allOrderSDto,refOrdLog,channel,message);
						}
						//组装退款失败的退款流水信息
						log.info("===================账户系统下账失败了！");
						refOrdLog = pageRefOrdLog(refOrdLog,refundIssueReqDto,refundAccountResponseDto);
						ResponseDto updateRefOrdResponseDto = orderFeign.updateErrRefOrders(refOrdLog,SecurityConstants.FROM_IN);
						Boolean updateRefOrdResult = (Boolean) updateRefOrdResponseDto.getBizContent();
						if(updateRefOrdResult){
							log.info("该订单退款下账失败！退款流水信息更新完毕!");
							channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
							return;
						}else{
							log.error("该订单退款下账失败！退款流水信息更新失败!");
							throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款流水信息更新失败！");
						}
					}
					BaseRespContentDto baseRespContentDto = ConvertUtils.convertData(refundAccountResponseDto.getBizContent(),BaseRespContentDto.class);
					//如果退款结果不是已下账状态
					if (null != baseRespContentDto && baseRespContentDto.getResult()) {
						log.info("==============================================账户服务退款下账业务请求已接收，当前处理状态为：{}", baseRespContentDto.getResultMsg());
						channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
					} else {
						log.error("账户系统下账失败！失败原因：{}", refundAccountResponseDto.getSubMsg());
						throw new CommonException(refundAccountResponseDto.getSubCode(), refundAccountResponseDto.getSubMsg());
					}
				}
			}else{
				log.info("该笔退款已下账！开始清除该条队列信息..........");
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
				return;
			}
		}catch (ParamValidateMissException e) {
			log.error("处理账户系统返回下账结果队列中的参数校验异常！异常信息：",e.getMessage());
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库",JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
		} catch (CommonException e) {
			log.error("处理订单退款流程过出现异常！异常原因：",e.getMessage());
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			// 重新放入队列
			retryToMq(messageDto,e);
		}catch (RuntimeException e){
			log.error("处理订单退款流程过出现运行超时异常！异常信息：",e.getMessage());
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			// 重新放入队列
			retryToMq(messageDto,e);
		} catch (Exception e){
			// 不可重试
			log.error("************************************处理记账结果队列信息出现多次失败!失败原因：", e);
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库",JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
		}
		log.info("退款队列信息处理结束！");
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
	 * 组装退款记账失败请情况下的退款流水更新
	 * @param refOrdLog
	 * @param refundIssueReqDto
	 * @param refundAccountResponseDto
	 * @return
	 */
	private RefOrdLog pageRefOrdLog(RefOrdLog refOrdLog, RefundIssueReqDto refundIssueReqDto,ResponseDto refundAccountResponseDto) {
		refOrdLog.setAcctStatus(AcctStatusEnum.FAIL.getCode());
		refOrdLog.setTxnStatus(RefStatusEnum.FAIL.getCode());
		refOrdLog.setAcctDate(DateUtils.getDate());
		refOrdLog.setAcctSeqId(refundIssueReqDto.getReqRefundId());
		refOrdLog.setRespCode(refundAccountResponseDto.getSubCode());
		refOrdLog.setRespMsg(refundAccountResponseDto.getSubMsg());
		return refOrdLog;
	}

	/**
	 * 模拟发送消息至队列
	 * @param allOrderSDto
	 * @param refOrdLog
	 * @param channel
	 * @param message
	 */
	private void sendRefundRechargeMsgToMq(AllOrderSDto allOrderSDto,RefOrdLog refOrdLog,Channel channel,Message message) throws IOException {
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
				acctExchangeName,
				acctRouteKey, messageDto, 0);

		log.info("模拟记账成功结果到结账结果队列完毕。。。。。。。。。开始移除当前队列中本条退款消息。");
		// 从队列移除
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}


	/**
	 * 筛选原商户订单流水
	 *
	 * @param allOrderSDto
	 * @param orderStatusDealDto
	 * @return
	 */
	private MchOrdLog getMchOrdLog(AllOrderSDto allOrderSDto, OrderStatusDealDto orderStatusDealDto) {
		List<MchOrdLog> mchOrdLogList = allOrderSDto.getMchOrdLogList();
		for(MchOrdLog mchOrdLog : mchOrdLogList){
			if(orderStatusDealDto.getBizSysId().equals(mchOrdLog.getBizSysId()) &&
					orderStatusDealDto.getMerChantId().equals(mchOrdLog.getMerchantId()) &&
					orderStatusDealDto.getMchOrdId().equals(mchOrdLog.getMchOrdId())){
				return mchOrdLog;
			}
		}
		return null;
	}

	/**
	 * 重新放入队列，延时模式
	 * @param messageDto
	 * @param e
	 */
	private void retryToMq(MessageDto messageDto,Exception e){
		// 存放队列（延迟处理）
		int notifyCount = messageDto.getNotifyCount();
		if(notifyCount>maxRetries){
			// 从队列移除
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库",JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
			return;
		}
		notifyCount ++;
		messageDto.setNotifyCount(notifyCount);
		// 延时时间
		Integer delayTime = rabbitDelayConfig.compensationRule().get(messageDto.getNotifyCount());
		rabbitService.sendMsgDelay(
				exchangeName,
				routeKey, messageDto, delayTime);
		log.info("=======================该消息已经第{}次重新返回退款信息队列.......................等待下次处理，当前时间{}，下次执行时间为{}分钟以后。",notifyCount, DateUtils.getDateTime(),delayTime);
	}

	/**
	 * 组装下账状态查询请求参数
	 * @param orderStatusDealDto
	 * @return
	 */
	private RefundQueryIssueReqDto pageRefundQueryIssueReqDto(OrderStatusDealDto orderStatusDealDto) {
		RefundQueryIssueReqDto refundQueryIssueReqDto = new RefundQueryIssueReqDto();
		refundQueryIssueReqDto.setBizSysId(orderStatusDealDto.getBizSysId());
		refundQueryIssueReqDto.setReqRefundId(orderStatusDealDto.getRefOrdId());
		refundQueryIssueReqDto.setSrcTransId(orderStatusDealDto.getReqOrdId());
		refundQueryIssueReqDto.setSrcMchTransId(orderStatusDealDto.getMchOrdId());
		return refundQueryIssueReqDto;
	}

	/**
	 * 组装退款下账请求参数
	 * @return
	 */
	private RefundIssueReqDto pageRefundIssueReqDto(OrderStatusDealDto orderStatusDealDto, MchOrdLog mchOrdLog) {
		RefundIssueReqDto refundIssueReqDto = new RefundIssueReqDto();
		//业务系统
		refundIssueReqDto.setBizSysId(orderStatusDealDto.getBizSysId());
		//收款方用户号
		refundIssueReqDto.setBizUsrId(orderStatusDealDto.getMerChantId());
		//下账退款金额为商户单交易金额减掉渠道手续费
//		BigDecimal amount = mchOrdLog.getOrdAmt().subtract(mchOrdLog.getChannelFeeAmt());
		//退款金额
		refundIssueReqDto.setAmount(orderStatusDealDto.getRefAmt());
		//请求退款订单号（核心系统的退款业务流水号）
		refundIssueReqDto.setReqRefundId(orderStatusDealDto.getRefOrdId());
		//原商户订单请求订单号
		refundIssueReqDto.setSrcMchTransId(orderStatusDealDto.getMchOrdId());
		//原主订单请求订单号
		refundIssueReqDto.setSrcTransId(orderStatusDealDto.getReqOrdId());
		return refundIssueReqDto;
	}

}
