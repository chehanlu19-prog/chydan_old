package com.sunyard.woopay.service.recon.feign;

import com.sunyard.woopay.common.core.util.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description 订单服务
 * @Author : daoq.c
 * @Date : 2021/2/2 14:25
 * @Version : 1.0
 */
@FeignClient(value = "woopay-account-biz", contextId = "199")
public interface WoopayBoaAcctOrderFeign {

	/**
	 * 查询担保交易总记录数
	 * @param boaDate
	 * @param bizSysId
	 * @return
	 */
	@PostMapping("/boa/countBoaAcctConsume" )
	R countBoaAcctConsume(@RequestParam("boaDate") String boaDate,
						  @RequestParam("bizSysId") String bizSysId);

	/**
	 * 分页查询担保交易
	 * @param boaDate
	 * @param bizSysId
	 * @param pageSize
	 * @param startIndex
	 * @return
	 */
	@PostMapping("/boa/pageQueryBoaAcctConsume" )
	R pageQueryBoaAcctConsume(@RequestParam("boaDate") String boaDate,
							  @RequestParam("bizSysId") String bizSysId,
							  @RequestParam("pageSize") int pageSize,
							  @RequestParam("startIndex") int startIndex);


	/**
	 * 查询即时到账交易总记录数
	 * @param boaDate
	 * @param bizSysId
	 * @return
	 */
	@PostMapping("/boa/countBoaAcctRecharge" )
	R countBoaAcctRecharge(@RequestParam("boaDate") String boaDate,
						   @RequestParam("bizSysId") String bizSysId);

	/**
	 * 分页查询即时到账交易
	 * @param boaDate
	 * @param bizSysId
	 * @param pageSize
	 * @param startIndex
	 * @return
	 */
	@PostMapping("/boa/pageQueryBoaAcctRecharge" )
	R pageQueryBoaAcctRecharge(@RequestParam("boaDate") String boaDate,
							   @RequestParam("bizSysId") String bizSysId,
							   @RequestParam("pageSize") int pageSize,
							   @RequestParam("startIndex") int startIndex);


	/**
	 * 查询担保支付下账总记录笔数
	 * @param boaDate
	 * @param bizSysId
	 * @return
	 */
	@PostMapping("/boa/countBoaAcctRefundConsume" )
	R countBoaAcctRefundConsume(@RequestParam("boaDate") String boaDate,
								@RequestParam("bizSysId") String bizSysId);

	/**
	 * 分页查询担保支付交易下账记录
	 * @param boaDate
	 * @param bizSysId
	 * @param pageSize
	 * @param startIndex
	 * @return
	 */
	@PostMapping("/boa/pageQueryBoaAcctRefundConsume" )
	R pageQueryBoaAcctRefundConsume(@RequestParam("boaDate") String boaDate,
									@RequestParam("bizSysId") String bizSysId,
									@RequestParam("pageSize") int pageSize,
									@RequestParam("startIndex") int startIndex);

	/**
	 * 查询即时到账交易下账总记录笔数
	 * @param boaDate
	 * @param bizSysId
	 * @return
	 */
	@PostMapping("/boa/countBoaAcctRefundRecharge" )
	R countBoaAcctRefundRecharge(@RequestParam("boaDate") String boaDate,
								 @RequestParam("bizSysId") String bizSysId);

	/**
	 * 分页查询即时到账交易下账记录
	 * @param boaDate
	 * @param bizSysId
	 * @param pageSize
	 * @param startIndex
	 * @return
	 */
	@PostMapping("/boa/pageQueryBoaAcctRefundRecharge" )
	R pageQueryBoaAcctRefundRecharge(@RequestParam("boaDate") String boaDate,
									 @RequestParam("bizSysId") String bizSysId,
									 @RequestParam("pageSize") int pageSize,
									 @RequestParam("startIndex") int startIndex);

}
