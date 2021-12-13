package com.sunyard.woopay.credit.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.RiskInterfaceReqDto;
import com.sunyard.woopay.credit.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.credit.manager.RiskManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:风控
 * @author: ali.lv
 * @create: 2021/12/6 3:14 下午
 **/
@Slf4j
@RestController
@RequestMapping("/credit" )
public class RiskController {
	@Autowired
	private RiskManager riskManage;

	@Inner(value = false)
	@RequestMapping("/risk")
	public R risk(@RequestBody RiskInterfaceReqDto riskReqDto){
		RiskInterfaceRespDto riskInterfaceRespDto = new RiskInterfaceRespDto();
		try {
			return R.ok(riskManage.risk(riskReqDto));
		} catch (Exception e) {
			log.info("调风控失败");
			return R.failed("调风控失败");
		}
	}
}
