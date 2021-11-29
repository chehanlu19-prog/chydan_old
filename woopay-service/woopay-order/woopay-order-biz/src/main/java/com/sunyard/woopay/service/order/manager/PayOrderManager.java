package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.OrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/28
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayOrderManager {

	private final OrderLogPayService orderLogPayService;

	/**
	 * 支付订单创建
	 * 1.创建订单
	 * 2.返回创建结果
	 * @param reqDto
	 * @return
	 */
	public R payOrderCreate(PayOrderCreateReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			reqDto.getOrderInfo().validateParam();

			OrderLogPay orderLogPay = new OrderLogPay();
			BeanUtils.copyProperties(reqDto, orderLogPay);
			//超时时间
			String overTime = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			Date payEnd = new Date(System.currentTimeMillis() + 1000L * Integer.parseInt(overTime) * 60);
			String payOrderOvertime = DateUtils.format(payEnd,DateUtils.STYLE_YYYYMMDDHHMMSS_24);
			log.info("payOrderOvertime:【{}】",payOrderOvertime);
			orderLogPay.setPayOrderOvertime(payOrderOvertime);//订单超时时间
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			OrderInfoDto orderInfo = reqDto.getOrderInfo();
			orderLogPay.setRequestTime(LocalDateTime.now());//请求时间
			BeanUtils.copyProperties(orderInfo, orderLogPay);
			Map<String, String> scenesInfo = reqDto.getScenesInfo();
			orderLogPay.setStoreId(scenesInfo.get("storeId"));
			orderLogPay.setStoreName(scenesInfo.get("storeName"));
			orderLogPay.setOrderStatus("1");//1 已下单、2 支付中、3 已支付、 4 已取消
			orderLogPay.setOrderStatusDesc("已下单");
			orderLogPay.setCurrency("CNY");
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			orderLogPayService.saveInfo(orderLogPay);
			return R.ok();
		} catch (Exception e) {
			log.error("支付订单创建，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 支付订单创建
	 * 1.创建订单
	 * 2.返回创建结果
	 * @param reqDto
	 * @return
	 */
	public R payOrderQuery(PayOrderQueryReqDto reqDto) {
		try {
			if(StringUtils.isEmpty(reqDto.getOrderId())&&StringUtils.isEmpty(reqDto.getOutOrderId())){
				return  R.failed("订单号和外部订单号不能同时为空！");
			}
			PayOrderQueryRespDto respDto = new PayOrderQueryRespDto();
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(reqDto.getOrderId(),reqDto.getOutOrderId());
			if(orderLogPay==null){
				return  R.failed("未查询到订单信息！");
			}
			BeanUtils.copyProperties(orderLogPay,respDto);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("支付订单创建，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

}
