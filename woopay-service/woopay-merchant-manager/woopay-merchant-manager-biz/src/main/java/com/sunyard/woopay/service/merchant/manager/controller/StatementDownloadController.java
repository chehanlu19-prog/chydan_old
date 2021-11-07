package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadReqDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadRespDto;
import com.sunyard.woopay.service.merchant.manager.service.StatementDownloadService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单业务
 * @date 2021-05-06 10:49:36
 * @Version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/statement/")
@Api(value = "statement", tags = "对账单")
public class StatementDownloadController {

	@Autowired
	private StatementDownloadService statementDownloadService;

	/**
	 * 对账单下载
	 * @param req
	 * @return
	 */
	@Inner(false)
	@RequestMapping("download")
	public ResponseDto<StatementDownloadRespDto> download(@RequestBody StatementDownloadReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return statementDownloadService.download(req);
	}


}
