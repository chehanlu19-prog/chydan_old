package com.sunyard.woopay.exchange.dto.payment;

import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.service.order.dto.payment.PaymentInfo;
import lombok.Data;

/**
 * @author hanlu.che
 * @date 2022/8/29 11:38
 */
@Data
public class PaymentInfoRspDto {

	private JSONObject paymentInfo;
}
