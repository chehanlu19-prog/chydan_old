package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @description: 优惠券归还
 * @author: zyf
 * @create: 2022/01/11 16:30
 **/
@Slf4j
@Service
@AllArgsConstructor
public class AdjustReturnManage {

	private final OrderLogPayService orderLogPayService;
	/**
	 * 优惠券归还
	 * 1 组通知报文
	 * 2 发送通知给营销中心
	 */
	public R adjustReturn(String orderId) {

		//渠道标识
		String appKey = "woopay";

		//优惠券归还接口url
		String url = "https://chaidan-minapp-api.hzyunlin.com";

		//优惠券归还接口address
		String address = "/api/front/coupon/restoration";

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

			// 执行请求
			log.info("请求地址：{}", url+address);
			log.info("请求报文：{}", JSONUtil.toJsonStr(message));
			//String respStr = HttpUtil.post(url+address, JSONUtil.toJsonStr(message));

			// TODO: 2022/1/12
			//调消息中心接口
			String eventId = "";//事件编号
			String systemId = "";//系统编号
			String destination = url+address;//目标地址
			String content = JSONUtil.toJsonStr(message);//消息内容


			/*log.info("接收到的响应结果：{}", respStr);
			if (StringUtil.isEmpty(respStr)) {
				return R.failed("通知营销中心失败");
			}
			JSONObject jsonObject=JSONObject.parseObject(respStr);
			if(jsonObject.get("code").equals("200")){
				return R.ok("通知营销中心成功");
			}else {
				return R.ok("通知营销中心失败");
			}*/

			return R.ok();
		}catch (Exception e) {
			log.info("通知营销中心失败",e);
			return R.failed("通知营销中心失败");
		}
	}
}