package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.core.dto.req.CalcuFeeReqDto;
import com.kuye.chydan.service.core.dto.resp.CalcuFeeRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.manager.CalculateFeeManage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "corecalculate")
@Api(value = "/corecalculate",tags = "计费相关")
public class CalculateFeeController {

	@Autowired
	private CalculateFeeManage calculateFeeManage;

	@ApiOperation(value = "计费接口",notes = "计费")
	@PostMapping("/calcfee")
	@Inner(value = false)
	public R<String> calclateFee(@RequestBody CalcuFeeReqDto calcuFeeReqDto) {
		log.info("计费接口入参：{}", JSON.toJSONString(calcuFeeReqDto));
		return calculateFeeManage.calculate(calcuFeeReqDto);
	}

	@ApiOperation(value = "批量计费接口",notes = "计费")
	@PostMapping("/calcfeeBatch")
	@Inner(value = false)
	public Rresult<List<CalcuFeeRespDto>> calcfeeBatch(@RequestBody List<CalcuFeeReqDto> reqDtos) {
		log.info("批量计费接口入参：{}", JSON.toJSONString(reqDtos));
		return calculateFeeManage.calculateBatch(reqDtos);
	}

/*	@ApiOperation(value = "查询计费信息",notes = "计费")
	@PostMapping("/query/calcfeeinfo")
	@Inner(value = false)
	public R<String> feeQuery(@RequestBody QueryFeeReqDto queryFeeReqDto) {
		log.info("计费接口入参：{}", JSON.toJSONString(queryFeeReqDto));
		return calculateFeeManage.feeQuery(queryFeeReqDto);
	}*/

}
