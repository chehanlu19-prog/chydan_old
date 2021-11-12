package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.MchApplicationsReqDto;
import com.sunyard.woopay.credit.dto.req.UploadFilesReqDto;
import com.sunyard.woopay.credit.manager.IntoManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/12
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/into")
@Api(value = "into", tags = " 统一进件管理")
public class IntoController {

private IntoManager intoManager;

	/**
	 * 上传文件
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "上传文件", notes = "上传文件")
	@PostMapping( value = "/uploadFiles" )
	public R uploadFiles(@RequestBody ApiReqDto<UploadFilesReqDto> req) {
		log.info("上传文件请求参数:{}", JSON.toJSON(req));
		return R.ok(intoManager.uploadFiles(req.getBizContent()));
	}
	/**
	 * 商户进件申请
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "商户进件申请", notes = "商户进件申请")
	@PostMapping( value = "/mchApplications" )
	public R mchApplications(@RequestBody ApiReqDto<MchApplicationsReqDto> req) {
		log.info("商户进件请求参数:{}", JSON.toJSON(req));
		return R.ok(intoManager.mchApplications(req.getBizContent()));
	}


}
