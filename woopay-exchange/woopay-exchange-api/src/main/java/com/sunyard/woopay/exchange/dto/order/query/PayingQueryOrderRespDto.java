package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/8/18 12:07
 */
@Data
public class PayingQueryOrderRespDto {

	private List<OrderInfo> orderInfos;
}
