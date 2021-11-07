package com.sunyard.woopay.service.merchant.manager.controller;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.CusApplyQueryProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.UseApplyProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.res.MchApplyQueryProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.CusApplicationService;
import com.sunyard.woopay.service.merchant.manager.service.MchApplicationService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/10 0010 13:59
 * @Description: 进件类接口
 */
@Slf4j
@RestController
@RequestMapping("/")
@Api(value = "apply", tags = "进件")
public class UserApplyController {

	@Autowired
	private CusApplicationService cusApplicationService;

	@Autowired
	private MchApplicationService mchApplicationService;

	/**
	 * 个人用户进件
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/apply/cusApply")
	public ResponseDto cusApply(@RequestBody CusApplyProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return cusApplicationService.cusApplications(req);
	}

	/**
	 * 个人用户进件查询
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/apply/cusApplyQuery")
	public ResponseDto<CusApplyQueryProvideRespDto> cusApplyQuery(@RequestBody CusApplyQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return cusApplicationService.cusApplicationsQuery(req);
	}

	/**
	 * 二级商户（企业用户）进件
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/apply/mchApply")
	public ResponseDto<UseApplyProvideRespDto> mchApply(@RequestBody MchApplyProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return mchApplicationService.mchApplications(req);
	}

	/**
	 * 二级商户进件状态查询
	 * @param req
	 * @return
	 */
	@Inner(false)
	@PostMapping("/apply/mchApplyQuery")
	public ResponseDto<MchApplyQueryProvideRespDto> mchApplyQuery(@RequestBody MchApplyQueryProvideReqDto req){
		log.info("请求数据：{}", JSONObject.toJSON(req));
		return mchApplicationService.mchApplicationsSysQuery(req);
	}

	/**
	 * 用户手机号验证
	 * @param cusSmsCodeProvideReqDto
	 * @return
	 */
	@Inner(false)
	@PostMapping("/apply/smscode")
	public ResponseDto cusApplySmsCode(@RequestBody CusSmsCodeProvideReqDto cusSmsCodeProvideReqDto){
		log.info("请求数据：{}", JSONObject.toJSON(cusSmsCodeProvideReqDto));
		return cusApplicationService.cusApplySmsCode(cusSmsCodeProvideReqDto);
	}
}
