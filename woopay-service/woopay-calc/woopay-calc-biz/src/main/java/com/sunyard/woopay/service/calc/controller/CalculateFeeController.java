package com.sunyard.woopay.service.calc.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
import com.sunyard.woopay.service.calc.manager.CalculateFeeManage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "corecalculate")
@Api(value = "/corecalculate",tags = "计费相关")
public class CalculateFeeController {

	@Autowired
	private CalculateFeeManage calculateFeeManage;

	@ApiOperation(value = "计费接口",notes = "计费")
	@PostMapping("/calcufee")
	@Inner(value = false)
	public R calclateFee(@RequestBody CalcuFeeReqDto calcuFeeReqDto) {
		return calculateFeeManage.calculate(calcuFeeReqDto);
	}

}
