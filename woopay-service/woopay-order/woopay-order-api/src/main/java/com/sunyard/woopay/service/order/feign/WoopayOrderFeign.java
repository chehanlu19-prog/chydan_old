package com.sunyard.woopay.service.order.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author li.xiang
 * @program: woopay
 * @description: 订单feign服务
 * @date 2021-11-29 10:56:45
 * @Version 1.0
 */
@Component
@FeignClient(value = "woopay-order-biz", contextId = "99")
public interface WoopayOrderFeign {

	/**
	 * 修改支付订单流水表
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/update")
	R updateById(@RequestBody PayOrderCreateReqDto reqDto);

	/**
	 * 创建支付订单流水表
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/create")
	R payOrderCreate(@RequestBody PayOrderCreateReqDto reqDto);
	/**
	 * 查询支付订单流水表
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/query")
	R payOrderQuery(@RequestBody PayOrderQueryReqDto reqDto);

}
