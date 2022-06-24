package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AdjustAcctStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 优惠券归还
 * @author: zyf
 * @create: 2022/01/11 16:30
 **/
@Slf4j
@Service
public class AdjustReturnManage {

	@Autowired
	private OrderLogPayService orderLogPayService;

	@Autowired
	private OrderLogAdjustService orderLogAdjustService;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	//渠道标识
	@Value("${adjust.return.appKey}")
	private String appKey;

	//优惠券归还接口url
	@Value("${adjust.return.url}")
	private String url;

	//支付成功，通知小程序地址：payNotifyadr
	@Value("${adjust.return.payNotifyadr}")
	private String payNotifyadr;

	//退款成功，通知小程序地址：
	@Value("${adjust.return.refundNotifyadr}")
	private String refundNotifyadr;


	/**
	 * 订单支付成功通知
	 * 订单退款通知
	 * 1 组通知报文
	 * 2 发送通知给消息中心
	 * 3 消息中心发送到营销中心（小程序）
	 */
	public R adjustReturn(String orderId,String adjustAcctStatus) {

		try {
			//查询支付订单信息
			OrderLogPay orderLogPay = orderLogPayService.getById(orderId);
			if (orderLogPay==null) {
				return R.failed("该订单不存在！");
			}
			//组通知报文
			JSONObject message = new JSONObject();
			//报文头
			String timestamp = Long.toString(System.currentTimeMillis());
			message.put("appKey",appKey);
			message.put("timestamp",timestamp);
			message.put("sign","");
			//报文体bizData
			String customerId = orderLogPay.getCustomerId();
			JSONObject bizData = new JSONObject();
			bizData.put("orderId",orderId);
			bizData.put("customerId",customerId);
			message.put("bizData",bizData.toJSONString());

			//通知地址
			String address = payNotifyadr;
			if(AdjustAcctStatusEnum.ADJUSTED.getCode().equals(adjustAcctStatus)){
				address = payNotifyadr;
			}else if(AdjustAcctStatusEnum.BACK.getCode().equals(adjustAcctStatus)){
				address = refundNotifyadr;
			}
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


	/**
	 * 订单支付成功通知接口 - 小程序
	 * 订单退款通知接口-小程序
	 * @param orderId
	 * @param adjustAcctStatus
	 */
	public void notifyMkt(String orderId,String adjustAcctStatus){
		//根据支付订单号查询营销调整流水
		//List<OrderLogAdjust> list = orderLogAdjustService.queryByOrderId(orderId);
		String status = null;
		if(AdjustAcctStatusEnum.ADJUSTED.getCode().equals(adjustAcctStatus)){
			status = AdjustAcctStatusEnum.REGISTERED.getCode();
		}else if (AdjustAcctStatusEnum.BACK.getCode().equals(adjustAcctStatus)){
			status = AdjustAcctStatusEnum.ADJUSTED.getCode();
		}
		List<OrderLogAdjust> list = orderLogAdjustService.getByOrderIdAndStatus(orderId,status);
		if(list.isEmpty()){
			log.info("无营销调整，无需通知营销中心");
			return;
		}
		//通知营销中心
		R r = adjustReturn(orderId,adjustAcctStatus);
		if(!r.isSuccess()){
			log.error("调消息中心，通知营销中心优惠券归还接口失败！！");
			return;
		}
		//修改订单调整表的状态
		if(!orderLogAdjustService.returnByOrderId(orderId, adjustAcctStatus)){
			log.error("批量更新订单调整表状态为已退回时失败！");
		}

	}


	/**
	 * 还款订单支付成功通知接口 - 小程序
	 * @param adjustAcctStatus
	 */
	public void repayNotifyMkt(String subRepayOrderId,String prntRepayOrderId,String adjustAcctStatus){
		//根据还款子订单号查询营销调整流水
		String status = null;
		if(AdjustAcctStatusEnum.ADJUSTED.getCode().equals(adjustAcctStatus)){
			status = AdjustAcctStatusEnum.REGISTERED.getCode();
		}else if (AdjustAcctStatusEnum.BACK.getCode().equals(adjustAcctStatus)){
			status = AdjustAcctStatusEnum.ADJUSTED.getCode();
		}
		List<OrderLogAdjust> list = orderLogAdjustService.getByOrderIdAndStatus(subRepayOrderId,status);
		if(list.isEmpty()){
			log.info("无营销调整，无需通知营销中心");
			return;
		}
		//通知营销中心-还款营销记录在子单下，但是通知营销中心以父单的形式通知
		R r = adjustReturn(prntRepayOrderId,adjustAcctStatus);
		if(!r.isSuccess()){
			log.error("调消息中心，通知营销中心优惠券归还接口失败！！");
			return;
		}
		//修改订单调整表的状态
		if(!orderLogAdjustService.returnByOrderId(subRepayOrderId, adjustAcctStatus)){
			log.error("批量更新订单调整表状态为已退回时失败！");
		}

	}
}