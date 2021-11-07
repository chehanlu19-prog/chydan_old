package com.sunyard.woopay.service.recon.feign;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description 订单服务
 * @Author : daoq.c
 * @Date : 2021/2/2 14:25
 * @Version : 1.0
 */
@FeignClient(value = "woopay-order-biz", contextId = "98")
public interface WoopayBoaOrderFeign {

	/**
	 * 获取待对账订单记录总和
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@PostMapping("/boa/getBoaPayOrderCount" )
	R getBoaPayOrderCount(@RequestParam("boaDate") String boaDate, @RequestParam("bizSysId") String bizSysId,
						  @RequestParam("gateChnId") String gateChnId);

	/**
	 * 分页获取待对账订单记录
	 * @param pageSize
	 * @param startIndex
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@PostMapping("/boa/pageBoaPayOrder")
	R pageBoaPayOrder(@RequestParam("pageSize") int pageSize, @RequestParam("startIndex") int startIndex,
					  @RequestParam("boaDate") String boaDate, @RequestParam("bizSysId") String bizSysId,
					  @RequestParam("gateChnId") String gateChnId);

	/**
	 * 更新支付订单
	 * @param mchOrdOnlinePayLog
	 * @return
	 */
	@PostMapping("/boa/updatePayOrder")
	R updatePayOrder(@RequestBody MchOrdOnlinePayLog mchOrdOnlinePayLog);


	/**
	 * 获取待对账订单记录总和
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@PostMapping("/boa/getBoaRefundOrderCount")
	R getBoaRefundOrderCount(@RequestParam("boaDate") String boaDate, @RequestParam("bizSysId") String bizSysId,
							 @RequestParam("gateChnId") String gateChnId);

	/**
	 * 分页获取待对账订单记录
	 * @param pageSize
	 * @param startIndex
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@PostMapping("/boa/pageBoaRefundOrder")
	R pageBoaRefundOrder(@RequestParam("pageSize") int pageSize, @RequestParam("startIndex") int startIndex,
						 @RequestParam("boaDate") String boaDate, @RequestParam("bizSysId") String bizSysId,
						 @RequestParam("gateChnId") String gateChnId);

}
