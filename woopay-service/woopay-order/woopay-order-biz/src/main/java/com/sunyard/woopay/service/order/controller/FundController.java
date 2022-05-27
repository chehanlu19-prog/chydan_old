package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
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
	//@Inner(value = false)
	@ApiOperation(value = "资金操作记录", notes = "资金操作记录")
	@PostMapping(value = "/plat/page")
	public Rresult platFundOperateLog(@RequestBody PlatFundOperateLogReqDto reqDto) {
		//获取当前登录用户信息
		WoopayUser woopayUser = SecurityUtils.getUser();
		if (woopayUser == null || woopayUser.getOrganId() == null || woopayUser.getOrganType() == null) {
			//登录用户信息未获取到，返回访问权限不足
			return Rresult.failed("访问权限不足");
		}
		String organId = woopayUser.getOrganId();
		String organType = woopayUser.getOrganType();
		//商户查询时,只查询商户编号为当前机构编号的数据
		if (!organType.equals("P")) {
			//登录的用户不属于平台类型
			return Rresult.failed("访问权限不足");
		}
		reqDto.setBlngSrcTp(organType);
		reqDto.setBlngSrcId(organId);
		return Rresult.ok(orderLogFundService.platFundOperateLog(reqDto));
	}
}
