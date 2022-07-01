package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Description:发送消息中心
 * User: li.xiang
 * Date:2022/6/21 10:58
 */
@Slf4j
@Service
@AllArgsConstructor
public class SendMessage {


	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	/**
	 * 发送退款异常至消息中心dto
	 * @return
	 */
	public void sendRefundExceToMessage(String refundId,String errorMsg){
		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00027");
		EventParam eventParam = new EventParam();
		Map<String,Object> map = new HashMap();
		//日期
		String nowDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		map.put("year", nowDate.substring(0,4));
		map.put("month",nowDate.substring(4,6));
		map.put("day",nowDate.substring(6,8));
		map.put("refundId",refundId);
		map.put("errorMsg", errorMsg);
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
		log.info("退款通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
		log.info("退款通知消息中心【异常通知】出参：{}",resultMess);
		if(!resultMess.isSuccess()){
			log.error("发消息中心失败");
		}

	}

	/**
	 * 发送异常至消息中心dto
	 * @return
	 */
	public void sendSysExceToMessage(String errorModule,String orderId,String orderType,String errorMsg){
		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00029");
		EventParam eventParam = new EventParam();
		Map<String,Object> map = new HashMap();
		//日期
		String nowDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		map.put("year", nowDate.substring(0,4));
		map.put("month",nowDate.substring(4,6));
		map.put("day",nowDate.substring(6,8));
		map.put("errorModule",errorModule);
		map.put("orderId",orderId);
		map.put("orderType",orderType);
		map.put("errorMsg", errorMsg);
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
		log.info("通知消息中心【系统异常通知】入参：{}",messageNotifyRequestDto);
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
		log.info("通知消息中心【系统异常通知】出参：{}",resultMess);
		if(!resultMess.isSuccess()){
			log.error("发消息中心失败");
		}
	}
}
