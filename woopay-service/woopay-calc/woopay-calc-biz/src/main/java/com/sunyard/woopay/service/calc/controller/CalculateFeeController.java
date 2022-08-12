//package com.sunyard.woopay.service.calc.controller;
//
//import com.alibaba.fastjson.JSON;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
//import com.sunyard.woopay.service.calc.dto.QueryFeeReqDto;
//import com.sunyard.woopay.service.calc.manager.CalculateFeeManage;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@Slf4j
//@RestController
//@RequestMapping(value = "corecalculate")
//@Api(value = "/corecalculate",tags = "计费相关")
//public class CalculateFeeController {
//
//	@Autowired
//	private CalculateFeeManage calculateFeeManage;
//
//	@ApiOperation(value = "计费接口",notes = "计费")
//	@PostMapping("/calcfee")
//	@Inner(value = false)
//	public R<String> calclateFee(@RequestBody CalcuFeeReqDto calcuFeeReqDto) {
//		log.info("计费接口入参：{}", JSON.toJSONString(calcuFeeReqDto));
//		return calculateFeeManage.calculate(calcuFeeReqDto);
//	}
//
//	@ApiOperation(value = "查询计费信息",notes = "计费")
//	@PostMapping("/query/calcfeeinfo")
//	@Inner(value = false)
//	public R<String> feeQuery(@RequestBody QueryFeeReqDto queryFeeReqDto) {
//		log.info("计费接口入参：{}", JSON.toJSONString(queryFeeReqDto));
//		return calculateFeeManage.feeQuery(queryFeeReqDto);
//	}
//
//}
