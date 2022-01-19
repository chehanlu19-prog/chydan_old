package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @description: 优惠券归还
 * @author: zyf
 * @create: 2022/01/11 16:30
 **/
@Slf4j
@Service
public class AdjustReturnManage {

	private final OrderLogPayService orderLogPayService;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	//渠道标识
	@Value("${adjust.return.appKey}")
	private String appKey;

	//优惠券归还接口url
	@Value("${adjust.return.url}")
	private String url;

	//优惠券归还接口address
	@Value("${adjust.return.address}")
	private String address;

	public AdjustReturnManage(OrderLogPayService orderLogPayService) {
		this.orderLogPayService = orderLogPayService;
	}


	/**
	 * 优惠券归还
	 * 1 组通知报文
	 * 2 发送通知给营销中心
	 */
	public R adjustReturn(String orderId) {

		try {
			//查询支付订单信息
			OrderLogPay orderLogPay = orderLogPayService.getById(orderId);
			if (orderLogPay==null) {
				return R.failed("该订单不存在！");
			}
			//组通知报文
			JSONObject message = new JSONObject();
			//报文体bizData
			String customerId = orderLogPay.getCustomerId();
			JSONObject bizData = new JSONObject();
			bizData.put("orderId",orderId);
			bizData.put("customerId",customerId);
			message.put("bizData",bizData.toJSONString());
			//报文头
			String timestamp = Long.toString(System.currentTimeMillis());
			message.put("appKey",appKey);
			message.put("timestamp",timestamp);
			message.put("sign","");

			// 执行请求
			log.info("请求地址：{}", url+address);
			log.info("请求报文：{}", JSONUtil.toJsonStr(message));

			//调消息中心接口
			String eventId = "EventId_00005";//事件编号
			String destination = url+address;//目标地址
			String content = JSONUtil.toJsonStr(message);//消息内容

			MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
			messageNotifyRequestDto.setEventId(eventId);
			EventParam eventParam = new EventParam();
			eventParam.setAddress(destination);
			messageNotifyRequestDto.setEventParam(eventParam);
			messageNotifyRequestDto.setEventContent(content);
			log.info("组装的消息中心请求数据：{}", messageNotifyRequestDto);
			R r = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
			log.info("接收到的响应结果：{}", r);
			if (r==null || r.isFail()) {
				return R.failed("通知营销中心失败");
			}else {
				return R.ok("通知营销中心成功");
			}
		}catch (Exception e) {
			log.info("通知营销中心失败",e);
			return R.failed("通知营销中心失败");
		}
	}
}