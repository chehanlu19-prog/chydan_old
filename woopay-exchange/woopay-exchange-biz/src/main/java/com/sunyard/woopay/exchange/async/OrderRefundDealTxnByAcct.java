package com.sunyard.woopay.exchange.async;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CommonException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.rabbitmq.config.RabbitDelayConfig;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.QueueErrorLog;
import com.sunyard.woopay.service.channel.dto.OrdRefQueryReqDto;
import com.sunyard.woopay.service.channel.dto.OrdRfdQueryRespDto;
import com.sunyard.woopay.service.channel.dto.OrderRefundReqDto;
import com.sunyard.woopay.service.channel.dto.OrderRefundRespDto;
import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import com.sunyard.woopay.service.channel.feign.ChannelFeign;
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
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 订单退款异步流程--监听账户服务退款下账受理结果的信息
 * @date 2021-03-16 15:40:29
 * @Version 1.0
 */
@Slf4j
@Component
public class OrderRefundDealTxnByAcct {

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    private WoopayOrderFeign orderFeign;

    @Autowired
    private ApplicationApi applicationApi;

    @Autowired
	private ChannelFeignFactory channelFeignFactory;

    @Autowired
    private RabbitDelayConfig rabbitDelayConfig;

    @Autowired
    private MessageNotifyFeign messageNotifyFeign;

    @Autowired
    private TxnBaseFeign txnBaseFeign;

    @Autowired
    private RabbitService rabbitService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

    @Value("${order.direct3.exchange.name}")
    private String exchangeName;

    @Value("${order.direct3.report.key}")
    private String routeKey;

    @Value("${order.direct3.autoDelete}")
    private boolean autoDelete;

	@Value("${order.direct3.queue.name}")
	private String queueName;

	@Value("${order.maxRetries}")
	private int maxRetries;

    @RabbitListener(queues = "${order.direct3.queue.name}")
    @RabbitHandler
    public void refundOrderListenning(MessageDto messageDto, Channel channel, Message message) throws IOException {
        log.info("================================================收到账户服务退款受理结果信息:{}", JsonUtils.toJsonString(messageDto));
        OrderStatusDealDto orderStatusDealDto = JsonUtils.jsonStrToBean(messageDto.getMessageData(), OrderStatusDealDto.class);
        try {
            if (null == orderStatusDealDto) {
                log.error("收到账户服务的退款受理结果队列信息数据不存在！");
                throw new CommonException("GET_MESSAGE_IS_NULL", "获取到的队列中的数据为空！");
            }
			log.info("退款队列中的消息解析成功！");
            //消息参数校验
            orderStatusDealDto.validateParam();
			//查询退款订单信息
			log.info("请求订单服务查询表退款订单信息请求参数【退款业务订单号：{}】", orderStatusDealDto.getRefOrdId());
			RefOrdLog refOrdLog = orderFeign.selectRefOrdLogByRefOrdId(orderStatusDealDto.getRefOrdId(), SecurityConstants.FROM_IN).getBizContent();
			if(refOrdLog == null){
				log.error("退款订单号为{}的退款流水不存在！",orderStatusDealDto.getRefOrdId());
				// 从队列移除
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
				return;
			}
			log.info("收到订单服务返回的退款订单信息：{}", JsonUtils.toJsonString(refOrdLog));
            //1.根据退款流水查询所退的商户线上支付订单信息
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
            //如果退款订单中的交易状态已经更新为成功，则可移除该条退款消息
            if (RefStatusEnum.SUCCESS.getCode().equals(refOrdLog.getTxnStatus())) {
                log.info("该订单退款已完成！");
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), autoDelete);
                return;
            }
            //获取当前支付渠道
            String gateChnId = refOrdLog.getGateChnId();
            MchOrdLog mchOrdLog = allOrderSDto.getMchOrdLogList().get(0);
            if (AcctStatusEnum.FAIL.getCode().equals(orderStatusDealDto.getAcctStatus())) {
                //下账失败情况，特殊处理
                //组装退款失败的退款流水信息
                log.info("===================账户系统下账失败了！");
                refOrdLog = pageRefOrdLog(refOrdLog, orderStatusDealDto);
                ResponseDto updateRefOrdResponseDto = orderFeign.updateErrRefOrders(refOrdLog, SecurityConstants.FROM_IN);
                Boolean updateRefOrdResult = (Boolean) updateRefOrdResponseDto.getBizContent();
                if (updateRefOrdResult) {
                    log.info("该订单退款下账失败！退款流水信息更新完毕!");
                    channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                    return;
                } else {
                    log.error("该订单退款下账失败！退款流水信息更新失败!");
                    throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款流水信息更新失败！");
                }
            }else{
				//当到账户系统下账成功后，开始更新退款订单状态为退款中
				if (!updateRefOrdsStatus(refOrdLog, orderStatusDealDto, RefStatusEnum.REFING.getCode())) {
					log.error("退款订单交易状态和记账状态更新失败！");
					throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款订单交易状态和记账状态更新失败！");
				}
			}
			ChannelFeign channelFeign = channelFeignFactory.getFeign(gateChnId);
            //中金支付
            if (GateChnTypeEnum.ZJB2B.getCode().equals(gateChnId) || GateChnTypeEnum.ZJB2C.getCode().equals(gateChnId)) {
                OrdRefQueryReqDto tobRefQueryReqDto = pageTobRefQueryReqDto(refOrdLog, allOrderSDto);
                log.info("退款查询请求参数：{}", JSONObject.toJSON(tobRefQueryReqDto));
                ResponseDto<OrdRfdQueryRespDto> toBRefQueryResDtoResponseDto = channelFeign.orderRfdQuery(tobRefQueryReqDto, SecurityConstants.FROM_IN);
                if (toBRefQueryResDtoResponseDto == null) {
                    log.error("中金支付渠道服务异常!");
                    throw new CommonException("ZJPAY_SERVICE_ERROR", "中金支付渠道服务异常！");
                }
                OrdRfdQueryRespDto toBRefQueryResDto = toBRefQueryResDtoResponseDto.getBizContent();
                if (toBRefQueryResDto == null) {
                    //当到账户系统下账成功后，并且未发过渠道退款，开始更新退款订单状态为系统退款中
                    if (!updateRefOrdsStatus(refOrdLog, orderStatusDealDto, RefStatusEnum.WAIT.getCode())) {
                        log.error("退款订单交易状态和记账状态更新失败！");
                        throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款订单交易状态和记账状态更新失败！");
                    }
                    //该退款未发过中金渠道退款，开始发渠道进行退款
                    OrderRefundReqDto toBRefReqDto = pageToBRefReqDto(refOrdLog, allOrderSDto);
                    log.info("退款请求参数：{}", JSONObject.toJSON(toBRefReqDto));
                    ResponseDto<OrderRefundRespDto> toBRefResDtoResponseDto = channelFeign.refund(toBRefReqDto, SecurityConstants.FROM_IN);
                    if (toBRefResDtoResponseDto == null) {
                        log.error("中金支付渠道服务异常!");
                        throw new CommonException("ZJPAY_SERVICE_ERROR", "中金支付渠道服务异常！");
                    }
                    if (!toBRefResDtoResponseDto.isSuccess()) {
                        log.error("请求中金支付渠道服务进行退款交易失败!");
                        throw new CommonException(toBRefResDtoResponseDto.getSubCode(), toBRefResDtoResponseDto.getSubMsg());
                    }
                    OrderRefundRespDto toBRefResDto = toBRefResDtoResponseDto.getBizContent();
                    //当到账户系统下账成功后，开始更新退款订单状态为退款中
                    if (!updateRefOrdsStatus(refOrdLog, orderStatusDealDto, toBRefResDto.getRefundStatus())) {
                        log.error("退款订单交易状态和记账状态更新失败！");
                        throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款订单交易状态和记账状态更新失败！");
                    }
                    //中金退款，渠道受理，即更新退款订单为
                } else {
                    //查询到该订单的退款信息,更新退款订单结果状态，原订单状态
                    if (RefStatusEnum.SUCCESS.getCode().equals(toBRefQueryResDto.getRefStatus())) {
                        log.info("该笔订单在{}渠道已退款，开始更新支付宝渠道的订单信息状态！",gateChnId);
                        orderStatusDealDto.setBackSeqId(toBRefQueryResDto.getRefOrdId());
                        orderStatusDealDto.setRefTxnStatus(toBRefQueryResDto.getRefStatus());
                        orderStatusDealDto.setUpdateRefCntFlag(false);
                        refOrdLog.setTxnStatus(toBRefQueryResDto.getRefStatus());
                        refOrdLog.setAcctStatus(AcctStatusEnum.SUCCESS.getCode());
                        refOrdLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
                        refOrdLog.setAcctDate(orderStatusDealDto.getAcctDate());
                        updateOrdersPayResultStatus(refOrdLog, allOrderSDto, orderStatusDealDto, channel, message);
                    }
                    //当到账户系统下账成功后，开始更新退款订单状态为退款中
                    if (!updateRefOrdsStatus(refOrdLog, orderStatusDealDto, toBRefQueryResDto.getRefStatus())) {
                        log.error("退款订单交易状态和记账状态更新失败！");
                        throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款订单交易状态和记账状态更新失败！");
                    }
                }
            } else {
                OrderRefundReqDto orderRefundReqDto = null;
                ResponseDto<OrderRefundRespDto> orderRefundRespDtoResponseDto = new ResponseDto<>();
                OrdRefQueryReqDto ordRefQueryReqDto = null;
				//查询渠道退款信息
				ordRefQueryReqDto = pageOrdRefQueryReqDto(allOrderSDto, refOrdLog, mchOrdLog);
				ResponseDto<OrdRfdQueryRespDto> ordRfdQueryRespDtoResponseDto = channelFeign.orderRfdQuery(ordRefQueryReqDto, SecurityConstants.FROM_IN);
				log.info("收到渠道{}的退款查询结果信息:{}",gateChnId,JsonUtils.toJsonString(ordRfdQueryRespDtoResponseDto));
				if (!ordRfdQueryRespDtoResponseDto.isSuccess()) {
					log.error("{}渠道退款订单查询失败！失败原因：{}",gateChnId, ordRfdQueryRespDtoResponseDto.getSubMsg());
					if(!"REFUNDNOTEXIST".equals(ordRfdQueryRespDtoResponseDto.getSubCode())){
						throw new CommonException(ordRfdQueryRespDtoResponseDto.getSubCode(), ordRfdQueryRespDtoResponseDto.getSubMsg());
					}
				}else{
					OrdRfdQueryRespDto ordRfdQueryRespDto = ordRfdQueryRespDtoResponseDto.getBizContent();
					//退款订单查询存在记录
					if(orderRefundReqDto != null && TradeStatus.TRADE_STATU_SUCCESS.value().equals(ordRfdQueryRespDto.getRefStatus())){
						log.info("该笔订单在{}渠道已退款，开始更新支付宝渠道的订单信息状态！",gateChnId);
						orderStatusDealDto.setBackSeqId(ordRfdQueryRespDto.getChnOrdId());
						orderStatusDealDto.setBackTime(ordRfdQueryRespDto.getChnDate());
						orderStatusDealDto.setRefTxnStatus(ordRfdQueryRespDto.getRefStatus());
						orderStatusDealDto.setUpdateRefCntFlag(false);
						refOrdLog.setTxnStatus(ordRfdQueryRespDto.getRefStatus());
						refOrdLog.setAcctStatus(AcctStatusEnum.SUCCESS.getCode());
						refOrdLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
						refOrdLog.setAcctDate(orderStatusDealDto.getAcctDate());
						updateOrdersPayResultStatus(refOrdLog, allOrderSDto, orderStatusDealDto, channel, message);
					}
				}
				log.info("开始发送{}渠道开始退款...",gateChnId);
				orderRefundReqDto = pageOrderRefundReqDto(refOrdLog, allOrderSDto);
				orderRefundRespDtoResponseDto = channelFeign.refund(orderRefundReqDto, SecurityConstants.FROM_IN);
                log.info("收到{}渠道退款响应结果：{}", gateChnId, JsonUtils.toJsonString(orderRefundRespDtoResponseDto));
                if (orderRefundRespDtoResponseDto == null) {
                    throw new CommonException("20000", "第三方渠道服务不可用！当前渠道类型：{" + gateChnId + "}");
                }
                OrderRefundRespDto orderRefundRespDto = ConvertUtils.convertData(orderRefundRespDtoResponseDto.getBizContent(), OrderRefundRespDto.class);
                if (orderRefundRespDto == null) {
                    log.error("请求第三方渠道进行退款交易异常，异常原因：{}", orderRefundRespDtoResponseDto.getSubMsg());
                    throw new CommonException(orderRefundRespDtoResponseDto.getSubCode(), orderRefundRespDtoResponseDto.getSubMsg());
                }
                //记录渠道上游返回流水号
                orderStatusDealDto.setBackSeqId(orderRefundRespDto.getChnRefOrdId());
                //记录渠道返回日期
                orderStatusDealDto.setBackTime(DateUtils.getDate());
                if (!RefStatusEnum.SUCCESS.getCode().equals(orderRefundRespDto.getRefundStatus())) {
					//微信渠道已全额退款
					if("INVALID_REQUEST".equals(orderRefundRespDtoResponseDto.getSubCode())){
						log.info("渠道{}，原商户请求订单号为{}的订单已全额退款！",gateChnId,allOrderSDto.getMchOrdLogList().get(0).getMchOrdId());
						//4.退款成功，更新相关订单信息
						log.info("============退款成功，开始更新订单信息状态！");
						//更新退款结果状态
						orderStatusDealDto.setUpdateRefCntFlag(true);
						refOrdLog.setTxnStatus(RefStatusEnum.SUCCESS.getCode());
						refOrdLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
						refOrdLog.setAcctStatus(orderStatusDealDto.getAcctStatus());
						refOrdLog.setAcctDate(orderStatusDealDto.getAcctDate());
						updateOrdersPayResultStatus(refOrdLog, allOrderSDto, orderStatusDealDto, channel, message);
					}
                    log.error("请求第三方渠道进行退款交易失败！失败原因：{}", orderRefundRespDtoResponseDto.getSubMsg());
                    //开始更新退款订单状态信息(退款失败)
                    refOrdLog.setTxnStatus(RefStatusEnum.FAIL.getCode());
                    refOrdLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
                    refOrdLog.setAcctDate(orderStatusDealDto.getAcctDate());
                    refOrdLog.setRespCode(orderRefundRespDtoResponseDto.getSubCode());
                    refOrdLog.setRespMsg(orderRefundRespDtoResponseDto.getSubMsg());
                    orderStatusDealDto.setUpdateRefCntFlag(false);
                    updateOrdersPayResultStatus(refOrdLog, allOrderSDto, orderStatusDealDto, channel, message);
                    throw new CommonException(orderRefundRespDtoResponseDto.getSubCode(), orderRefundRespDtoResponseDto.getSubMsg());
                }
            }
            log.info("请求订单号为：{}的商户订单已通过渠道{}退款成功！", mchOrdLog.getMchOrdId(), gateChnId);
            //4.退款成功，更新相关订单信息
            log.info("============退款成功，开始更新订单信息状态！");
            //更新退款结果状态
            orderStatusDealDto.setUpdateRefCntFlag(true);
            refOrdLog.setTxnStatus(RefStatusEnum.SUCCESS.getCode());
            refOrdLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
            refOrdLog.setAcctStatus(orderStatusDealDto.getAcctStatus());
            refOrdLog.setAcctDate(orderStatusDealDto.getAcctDate());
            updateOrdersPayResultStatus(refOrdLog, allOrderSDto, orderStatusDealDto, channel, message);
        } catch (ParamValidateMissException e) {
            log.error("处理接收核心退款流程出现存放队列的参数校验异常！异常信息：", e);
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
        } catch (CommonException e) {
            log.error("处理订单退款流程过出现异常！异常原因：", e.getMessage());
            // 从队列移除
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            // 重新放入队列
            retryToMq(messageDto,orderStatusDealDto,e);
        } catch (Exception e) {
            // 不可重试
            log.error("处理记账结果队列信息失败，data:{}", messageDto.getMessageId(), e);
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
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
		queueErrorLog.setMessage(com.sunyard.woopay.common.security.util.JsonUtils.toJsonString(messageDto));
		return queueErrorLog;
	}

    /**
     * 组装退款请求参数
     *
     * @param refOrdLog
     * @param allOrderSDto
     * @return
     */
    private OrderRefundReqDto pageToBRefReqDto(RefOrdLog refOrdLog, AllOrderSDto allOrderSDto) {
        OrderRefundReqDto toBRefReqDto = new OrderRefundReqDto();
        //退款金额
        toBRefReqDto.setRefAmt(refOrdLog.getRefAmt());
        //原支付流水号
        toBRefReqDto.setPayOrdId(allOrderSDto.getOrdLog().getChnReqPayOrdId());
        //退款流水号
        toBRefReqDto.setRefOrdId(refOrdLog.getRefOrdId());
        toBRefReqDto.setAppType(allOrderSDto.getOrdLog().getAppType());
        return toBRefReqDto;
    }

    /**
     * 组装退款查询请求参数
     *
     * @param refOrdLog
     * @return
     */
    private OrdRefQueryReqDto pageTobRefQueryReqDto(RefOrdLog refOrdLog, AllOrderSDto allOrderSDto) {
        OrdRefQueryReqDto toBRefQueryReqDto = new OrdRefQueryReqDto();
        toBRefQueryReqDto.setRefOrdId(refOrdLog.getRefOrdId());
        OrdLog ordLog = allOrderSDto.getOrdLog();
        toBRefQueryReqDto.setAppType(ordLog.getAppType());
        return toBRefQueryReqDto;
    }

    /**
     * 组装接收到下账失败情况下的退款订单信息
     *
     * @param refOrdLog
     * @param orderStatusDealDto
     * @return
     */
    private RefOrdLog pageRefOrdLog(RefOrdLog refOrdLog, OrderStatusDealDto orderStatusDealDto) {
        refOrdLog.setAcctStatus(AcctStatusEnum.FAIL.getCode());
        refOrdLog.setTxnStatus(RefStatusEnum.FAIL.getCode());
        refOrdLog.setAcctDate(DateUtils.getDate());
        refOrdLog.setAcctSeqId(orderStatusDealDto.getAcctSeqId());
        refOrdLog.setRespMsg(orderStatusDealDto.getAcctErrMsg());
        return refOrdLog;
    }

    /**
     * 更新退款订单交易状态
     *
     * @param refOrdLog
     * @param orderStatusDealDto
     * @param refStatus
     * @return
     */
    private Boolean updateRefOrdsStatus(RefOrdLog refOrdLog, OrderStatusDealDto orderStatusDealDto, String refStatus) {
        //更新退款交易状态为退款中，记账状态更新为账户服务返回的结账结果状态
        refOrdLog.setTxnStatus(refStatus);
        refOrdLog.setAcctStatus(orderStatusDealDto.getAcctStatus());
        ResponseDto updateResponseDto = orderFeign.updateRefOrders(refOrdLog, SecurityConstants.FROM_IN);
        if (updateResponseDto == null) {
            log.error("退款订单交易状态和记账状态更新失败！");
            throw new CommonException("REF_ORDER_UPDATE_ERROR", "退款订单交易状态和记账状态更新失败！");
        }
        Boolean updateResult = (Boolean) updateResponseDto.getBizContent();
        return updateResult;
    }


	/**
	 * 重新放入队列，延时模式
	 * @param messageDto
	 * @param orderStatusDealDto
	 * @param e
	 */
	private void retryToMq(MessageDto messageDto,OrderStatusDealDto orderStatusDealDto,Exception e) {
        // 存放队列（延迟处理）
        int notifyCount = messageDto.getNotifyCount();
		if(notifyCount>maxRetries){
			// 从队列移除
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", com.sunyard.woopay.common.security.util.JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
			return;
		}
        notifyCount++;
        messageDto.setNotifyCount(notifyCount);
        log.info("收到账户系统下账成功的消息，进行后续发渠道退款出现错误，第{}次放回队列！", notifyCount);
        // 延时时间
        Integer delayTime = 1;
        //如果下账成功，则保持每5分钟轮询一次
        if(AcctStatusEnum.SUCCESS.getCode().equals(orderStatusDealDto.getAcctStatus())){
			delayTime = 5;
		}else {
			rabbitDelayConfig.compensationRule().get(messageDto.getNotifyCount());
		}
        if (delayTime == null) {
            log.info("收到账户系统下账成功的消息，进行后续发渠道退款出现共{}错误，系统将自动移除该条队列消息！", notifyCount - 1);
			// 从队列移除
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
			return;
        }
        log.info("当前时间为{}，放回队列的消息下次执行间隔时间为{}分钟后！", DateUtils.getDateTime(), delayTime);
        rabbitService.sendMsgDelay(
                exchangeName,
                routeKey, messageDto, delayTime);
    }

    /**
     * 更新订单状态成功后发送退款结果异步通知
     *
     * @param refOrdLog
     * @param allOrderSDto
     * @param orderStatusDealDto
     * @param channel
     * @param message
     * @throws IOException
     */
    private void updateOrdersPayResultStatus(RefOrdLog refOrdLog, AllOrderSDto allOrderSDto, OrderStatusDealDto orderStatusDealDto, Channel channel, Message message) throws IOException {
        orderStatusDealDto.setRefOrdId(refOrdLog.getRefOrdId());
        orderStatusDealDto.setReqRefOrdId(refOrdLog.getReqRefOrdId());
        orderStatusDealDto.setRefTxnStatus(refOrdLog.getTxnStatus());
        orderStatusDealDto.setRefOrdLog(JsonUtils.toJsonString(refOrdLog));
        log.info("需要更新的订单信息：{}", JsonUtils.toJsonString(orderStatusDealDto));
        ResponseDto responseDto = orderFeign.dealPayResultStatus(orderStatusDealDto, SecurityConstants.FROM_IN);
        log.info("收到订单服务响应的更新结果为：{}", JsonUtils.toJsonString(responseDto));
        if (responseDto.isSuccess()) {
            boolean result = (boolean) responseDto.getBizContent();
            if (result) {
                //1.筛选当前退款的原商户订单
                MchOrdLog mchOrdLog = getMchOrdLog(allOrderSDto, orderStatusDealDto);
                //发送退款异步通知
                sendNotifyToBizSysTem(refOrdLog, mchOrdLog, allOrderSDto.getOrdLog());
                log.info("退款订单流程： 订单更新完毕！开始自动删除队列中该条信息..........");
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), autoDelete);
                return;
            }
        }
        log.error("订单状态更新失败！");
        throw new CommonException("20000", "订单状态更新失败！");
    }

    /**
     * 筛选退款对应的原商户订单
     *
     * @param allOrderSDto
     * @param orderStatusDealDto
     * @return
     */
    private MchOrdLog getMchOrdLog(AllOrderSDto allOrderSDto, OrderStatusDealDto orderStatusDealDto) {
        List<MchOrdLog> mchOrdLogList = allOrderSDto.getMchOrdLogList();
        MchOrdLog mchOrdLog0 = null;
        for (MchOrdLog mchOrdLog : mchOrdLogList) {
            if (orderStatusDealDto.getMchOrdId().equals(mchOrdLog.getMchOrdId())
                    && orderStatusDealDto.getBizSysId().equals(mchOrdLog.getBizSysId())
                    && orderStatusDealDto.getMerChantId().equals(mchOrdLog.getMerchantId())) {
                mchOrdLog0 = mchOrdLog;
                break;
            }
        }
        return mchOrdLog0;
    }

    /**
     * 组装渠道退款流水查询请求参数
     *
     * @param allOrderSDto
     * @param refOrdLog
     * @param mchOrdLog
     * @return
     */
    private OrdRefQueryReqDto pageOrdRefQueryReqDto(AllOrderSDto allOrderSDto, RefOrdLog refOrdLog, MchOrdLog mchOrdLog) {
        OrdRefQueryReqDto ordRefQueryReqDto = new OrdRefQueryReqDto();
        //业务系统编号
        ordRefQueryReqDto.setBizSysId(refOrdLog.getBizSysId());
        //支付订单号
        ordRefQueryReqDto.setPayOrdId(allOrderSDto.getOrdLog().getChnReqPayOrdId());
        //渠道订单号
//		ordRefQueryReqDto.setChnOrdId();
        //退款订单号
        ordRefQueryReqDto.setRefOrdId(refOrdLog.getRefOrdId());
        //渠道退款订单号
//		ordRefQueryReqDto.setChnRefOrdId();
        return ordRefQueryReqDto;
    }


    /**
     * 封装渠道退款请求参数
     *
     * @param refOrdLog
     * @param allOrderSDto
     * @return
     */
    private OrderRefundReqDto pageOrderRefundReqDto(RefOrdLog refOrdLog, AllOrderSDto allOrderSDto) {
        OrderRefundReqDto orderRefundReqDto = new OrderRefundReqDto();
        orderRefundReqDto.setBizSysId(refOrdLog.getBizSysId());
        orderRefundReqDto.setPayOrdId(allOrderSDto.getOrdLog().getChnReqPayOrdId());
        orderRefundReqDto.setRefOrdId(refOrdLog.getRefOrdId());
        orderRefundReqDto.setRefAmt(refOrdLog.getRefAmt());
        orderRefundReqDto.setOrdAmt(allOrderSDto.getOrdLog().getOrdAmt());
        orderRefundReqDto.setOperator(allOrderSDto.getOrdLog().getBizUsrId());
        orderRefundReqDto.setBizType(allOrderSDto.getOrdLog().getBizType());
        orderRefundReqDto.setChnOrdId(allOrderSDto.getMchOrdOnlinePayChnLogList().get(0).getBankSeqId());
        return orderRefundReqDto;
    }


    /**
     * 发送退款通知给对应业务系统
     *
     * @param refOrdLog
     * @param mchOrdLog
     * @param ordLog
     */
    private void sendNotifyToBizSysTem(RefOrdLog refOrdLog, MchOrdLog mchOrdLog, OrdLog ordLog) {
        //如果订单已发送退款结果通知
        if (IsNotifyFlagEnum.YES.getCode().equals(mchOrdLog.getIsNotify())) {
            if (mchOrdLog.getRefAmt().compareTo(mchOrdLog.getOrdAmt()) >= 0) {
                log.info("商户请求订单号为{}的退款结果通知已发送！", mchOrdLog.getMchOrdId());
                return;
            }
        }
        MessageNotifyRequestDto messageNotifyRequestDto = pageMessageNotifyRequestDto(refOrdLog, mchOrdLog, ordLog);
        R<MessageNotifyResponseDto> responseDtoR = messageNotifyFeign.postMessage(messageNotifyRequestDto);
        if (responseDtoR == null || responseDtoR.getData() == null) {
            log.error("发送交易结果通知到业务系统：{} 失败！", mchOrdLog.getBizSysId());
        }
        if (responseDtoR.getData() != null) {
            log.info("消息已经通知成功给了业务系统：{}，消息受理结果：{}(S-成功 F-失败)", mchOrdLog.getBizSysId(), responseDtoR.getData().getResult());
            //计算商户单待退金额
            BigDecimal refAmt = mchOrdLog.getRefAmt().add(refOrdLog.getRefAmt());
            if ("S".equals(responseDtoR.getData().getResult()) && mchOrdLog.getOrdAmt().compareTo(refAmt) == 0) {
                mchOrdLog.setIsNotify(IsNotifyFlagEnum.YES.getCode());
                orderFeign.updateMchOrderSendMessageFlag(mchOrdLog, SecurityConstants.FROM_IN);
            }
        }
    }


    /**
     * 组装消息通知请求参数
     *
     * @param refOrdLog
     * @param mchOrdLog
     * @param ordLog
     * @return
     */
    private MessageNotifyRequestDto pageMessageNotifyRequestDto(RefOrdLog refOrdLog, MchOrdLog mchOrdLog, OrdLog ordLog) {
        MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
        //事件编号
        messageNotifyRequestDto.setEventId("202104090002");
        //系统编号
        messageNotifyRequestDto.setSystemId(mchOrdLog.getBizSysId());
        Map<String, String> contentMap = new HashMap<>();
//		contentMap.put("payChannelType",mchOrdLog.getGateChnId());
        contentMap.put("mchOrdId", mchOrdLog.getMchOrdId());
        contentMap.put("refOrdId", refOrdLog.getRefOrdId());
        contentMap.put("refundAmt", refOrdLog.getRefAmt().toString());
        contentMap.put("result", refOrdLog.getTxnStatus());
        String content = JsonUtils.toJsonString(contentMap);
        //消息内容
        messageNotifyRequestDto.setContent(content);
        //通知地址(后续如果增加了业务系统中的配置的通知地址，如果订单中为获取到通知地址，则从业务系统中获取)
        String refResultNotifyUrl = txnBaseFeign.selectNotifyUrlByBizAndType(ordLog.getBizSysId(), NotifyTypeEnum.REF_RESULT.getCode(), SecurityConstants.FROM_IN).getBizContent();
        if(refResultNotifyUrl == null || refResultNotifyUrl == ""){
        	log.error("业务系统{}的退款通知地址未配置！",ordLog.getBizSysId());
		}
        messageNotifyRequestDto.setDestination(refResultNotifyUrl);
        return messageNotifyRequestDto;
    }


}
