package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayChnLog;
import com.sunyard.woopay.service.order.service.MchOrdOnlinePayChnLogService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 商户线上支付通道控制器
 * @date 2021-03-04 11:29:02
 * @Version 1.0
 */
@RestController
@AllArgsConstructor
@RequestMapping("/mchOrdOnlinePayChnLog/" )
@Api(value = "mchOrdOnlinePayChnLog", tags = "商户线上支付通流水表管理")
public class MchOrdOnlinePayChnLogController {

	@Autowired
	private MchOrdOnlinePayChnLogService mchOrdOnlinePayChnLogService;


	/**
	 * 创建商户线上渠道支付流水
	 * @param mchOrdOnlinePayChnLogList
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("createMchOrdOnlinePayChnLogs.do")
	ResponseDto createMchOrdOnlinePayChnLogs(@RequestBody List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList){
		boolean result = mchOrdOnlinePayChnLogService.saveBatch(mchOrdOnlinePayChnLogList);
		return ResponseDto.successResp(result);
	}

	/**
	 * 根据商户请求订单号查询商户线上支付渠道流水
	 * @param bizSysId
	 * @param mchOrdId
	 * @param merchantId
	 * @param gateChnId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("findMchOrdOnlinePayChnLogByMchOrdPayId.do")
	ResponseDto<MchOrdOnlinePayChnLog> findMchOrdOnlinePayChnLogByMchOrdPayId(
			@RequestParam(value = "bizSysId")String bizSysId,
			@RequestParam(value = "mchOrdId")String mchOrdId,
			@RequestParam(value = "merchantId")String merchantId,
			@RequestParam(value = "gateChnId") String gateChnId,
			@RequestParam(value = "chnReqPayOrdId") String chnReqPayOrdId){
		MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog = mchOrdOnlinePayChnLogService.findMchOrdOnlinePayChnLogByMchOrdPayId(bizSysId,mchOrdId,merchantId,gateChnId,chnReqPayOrdId);
		return ResponseDto.successResp(mchOrdOnlinePayChnLog);
	}

	/**
	 * 更新商户线上渠道支付流水
	 * @param mchOrdOnlinePayChnLog
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateMchOrdOnlinePayChnLog.do")
	ResponseDto updateMchOrdOnlinePayChnLog(@RequestBody MchOrdOnlinePayChnLog mchOrdOnlinePayChnLog){
		return ResponseDto.successResp(mchOrdOnlinePayChnLogService.updateById(mchOrdOnlinePayChnLog));
	}

	/**
	 * 根据最新更新时间查询商户线上渠道支付流水
	 *
	 * @param bizSysId
	 * @param chnReqPayOrdId
	 * @param gateChnId
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId.do")
	ResponseDto<List<MchOrdOnlinePayChnLog>> findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(@RequestParam(value = "bizSysId", required=false) String bizSysId,
																				@RequestParam(value = "chnReqPayOrdId") String chnReqPayOrdId,
																				@RequestParam(value = "gateChnId", required=false) String gateChnId){
		return ResponseDto.successResp(mchOrdOnlinePayChnLogService.findNewMchOrdOnlinePayChnLogsByChnReqPayOrdId(bizSysId,chnReqPayOrdId,gateChnId));
	}

	/**
	 * 批量更新商户线上渠道支付订单
	 * @param mchOrdOnlinePayChnLogList
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/updateMchOrdOnlinePayChnLogs.do")
	ResponseDto updateMchOrdOnlinePayChnLogs( @RequestBody List<MchOrdOnlinePayChnLog> mchOrdOnlinePayChnLogList){
		return ResponseDto.successResp(mchOrdOnlinePayChnLogService.updateMchOrdOnlinePayChnLogs(mchOrdOnlinePayChnLogList));
	}



}
