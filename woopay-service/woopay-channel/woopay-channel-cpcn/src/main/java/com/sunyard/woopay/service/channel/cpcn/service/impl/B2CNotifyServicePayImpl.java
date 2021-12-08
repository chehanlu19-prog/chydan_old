package com.sunyard.woopay.service.channel.cpcn.service.impl;

import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/9 13:45
 */
@Slf4j
@Service("2818")
@Qualifier
public class B2CNotifyServicePayImpl implements NotifyService {

	/*@Autowired
	private EpayOrderFeign orderLogFeign;
	@Autowired
	private RabbitService rabbitService;*/

	@Value("${order.direct.exchange.name}")
	private String exchangeName;

	@Value("${order.direct.route.key}")
	private String routeKey;

    @Override
    public void execute(String message) {
       log.info("收到中金B2C渠道支付结果通知消息:{}", message);
		/*try {
			AgPayNotifyRequest agPayNotifyRequest = XmlUtils.toBean(message, AgPayNotifyRequest.class);
			AgPayNotifyReqBody agPayNotifyReqBody = agPayNotifyRequest.getAgPayNotifyReqBody();
			ResponseDto<OrdLog> ordLogResponseDto = orderLogFeign.selectOrdLogByChnReqOrdId(agPayNotifyReqBody.getPaymentNo());
			if (!ordLogResponseDto.isSuccess()) {
				log.error("==》订单[{}]，查找原交易记录异常", agPayNotifyReqBody.getPaymentNo());
				return;
			}
			OrdLog ordLog = ordLogResponseDto.getBizContent();
			if (null == ordLog) {
				log.error("==》业务系统[{}]下的订单[{}]，原交易记录不存在", agPayNotifyReqBody.getInstitutionID(), agPayNotifyReqBody.getPaymentNo());
				return;
			}
			// 订单交易状态明确成功，不再进行处理
			if (!StringUtils.equals(ordLog.getTxnStatus(), TradeStatus.TRADE_STATU_SUCCESS.value())) {
				ordResultDeal(ordLog, agPayNotifyReqBody);
			}
		} catch (Exception e) {
			log.error("中金支付结果通知报文转换异常[{}]",e);
		}*/
	}
	/*public void ordResultDeal(OrdLog ordLog,AgPayNotifyReqBody agPayNotifyReqBody){
			log.info("开始将需要更新的订单信息存放到队列中............");
			//组装订单信息更新内容
			OrderStatusDealDto orderStatusDealDto = pageOrderStatusDealDto(ordLog);
			// 交易处理
			//渠道返回流水号
			orderStatusDealDto.setBackSeqId(agPayNotifyReqBody.getBankTraceNo());
			//支付时间  yyyyMMddHHmmss
		    String backTime = agPayNotifyReqBody.getBankNotificationTime();
		    //暂时补充，中金渠道未返回
		    if(StringUtils.isEmpty(backTime)){
				backTime = DateUtils.getDateTime();
			}
			orderStatusDealDto.setBackTime(backTime);
			// 放到队列中
			String message = JsonUtils.toJsonString(orderStatusDealDto);
			log.info("中金渠道放到支付结果队列中的接收到的订单结果信息[{}]：", JSONObject.toJSON(orderStatusDealDto));
			//将退款订单放入队列中
			MessageDto messageDto = pageMessageDto(message);
			rabbitService.sendMsgDelay(exchangeName,routeKey,messageDto,0);
			log.info("信息存放队列成功！");
			log.info("==》 set info to mq, payOrderId:{}", agPayNotifyReqBody.getPaymentNo());
			log.info("业务系统为{}的原主订单支付订单号为{}的订单状态已更新为交易成功状态！", agPayNotifyReqBody.getInstitutionID(), agPayNotifyReqBody.getPaymentNo());
	}*/

	/**
	 * 组装订单信息更新内容
	 *
	 * @param ordLog
	 * @return
	 */
	/*private OrderStatusDealDto pageOrderStatusDealDto(OrdLog ordLog) {
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		//系统编号
		orderStatusDealDto.setBizSysId(ordLog.getBizSysId());
		//付款方用户号
		orderStatusDealDto.setBizUsrId(ordLog.getBizUsrId());
		//请求订单号
		orderStatusDealDto.setReqOrdId(ordLog.getReqOrdId());
		//支付订单号
		orderStatusDealDto.setPayOrdId(ordLog.getPayOrdId());
		//渠道请求支付订单号
		orderStatusDealDto.setChnReqPayOrdId(ordLog.getChnReqPayOrdId());
		//流程类型
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.PAY.getCode());
		orderStatusDealDto.setTxnStatus(TradeStatus.TRADE_STATU_SUCCESS.value());
		//初始化重回队列次数
		orderStatusDealDto.setCount(0);
		return orderStatusDealDto;
	}*/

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
}
