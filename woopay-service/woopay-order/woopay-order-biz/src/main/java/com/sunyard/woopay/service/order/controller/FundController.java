package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.po.PlatFundOperateLogReqDto;
import com.sunyard.woopay.service.order.service.OrderLogFundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:资金操作
 * @author: ali.lv
 * @create: 2022/5/24 1:16 下午
 **/
@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
@Api(value = "order", tags = "资金操作管理")
public class FundController {

	@Autowired
	private OrderLogFundService orderLogFundService;

	/**
	 * 资金操作记录（平台）
	 * @param
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "资金操作记录", notes = "资金操作记录")
	@PostMapping(value = "/plat/page")
	public Rresult platFundOperateLog(@RequestBody PlatFundOperateLogReqDto reqDto) {
		return Rresult.ok(orderLogFundService.platFundOperateLog(reqDto));
	}
}
