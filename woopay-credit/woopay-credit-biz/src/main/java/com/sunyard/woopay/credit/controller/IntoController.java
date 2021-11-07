package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.credit.dto.FileRecordReqDto;
import com.sunyard.woopay.credit.dto.SmsCodesReqDto;
import com.sunyard.woopay.credit.dto.UserInfoSyncListReqDto;
import com.sunyard.woopay.credit.dto.open.ApplicationsQueryReq;
import com.sunyard.woopay.credit.dto.open.CusApplicationsRenewReq;
import com.sunyard.woopay.credit.dto.open.CusApplicationsReq;
import com.sunyard.woopay.credit.dto.open.MchApplicationsReq;
import com.sunyard.woopay.credit.dto.res.UploadFilesRes;
import com.sunyard.woopay.credit.dto.res.UserInfoRes;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import com.sunyard.woopay.credit.manager.IntoManager;
import com.sunyard.woopay.credit.service.VUsrInfoService;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueRespDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyQueryIssueRespDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/into")
@Api(value = "into", tags = " 统一进件管理")
public class IntoController {
	private final IntoManager intoManager;
	private final VUsrInfoService vUsrInfoService;

	/**
	 * 用户信息批量同步
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "用户信息批量同步", notes = "用户信息批量同步")
	@PostMapping( value = "/userInfoSyncList" )
	public ApiRespDto<UserInfoRes> userInfoSyncList(@RequestBody ApiReqDto<UserInfoSyncListReqDto> req) {
		log.info("用户信息批量同步请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.userInfoSyncList(req.getBizContent()));
	}

	/**
	 * 上传文件
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "上传文件", notes = "上传文件")
	@PostMapping( value = "/uploadFiles" )
	public ApiRespDto<UploadFilesRes> uploadFiles(@RequestBody ApiReqDto<FileRecordReqDto> req) {
		log.info("上传文件请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.uploadFiles(req.getBizContent()));
	}

	/**
	 * 个人进件
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "个人进件", notes = "个人进件")
	@PostMapping( value = "/cusApplications" )
	public ApiRespDto<UserApplyIssueRespDto> cusApplications(@RequestBody ApiReqDto<CusApplicationsReq> req) {
		log.info("个人进件请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.cusApplications(req.getBizContent()));
	}

	/**
	 * 个人进件修改
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "个人进件", notes = "个人进件")
	@PostMapping( value = "/cusApplicationsRenew" )
	public ApiRespDto<UserApplyIssueRespDto> cusApplicationsRenew(@RequestBody ApiReqDto<CusApplicationsRenewReq> req) {
		log.info("个人进件请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.cusApplicationsRenew(req.getBizContent()));
	}


	/**
	 * 二级商户进件
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "二级商户进件", notes = "二级商户进件")
	@PostMapping( value = "/mchApplications" )
	public ApiRespDto<UserApplyIssueRespDto> mchApplications(@RequestBody ApiReqDto<MchApplicationsReq> req) {
		log.info("二级商户进件请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.mchApplications(req.getBizContent()));
	}

	/**
	 * 二级商户进件修改
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "二级商户进件", notes = "二级商户进件")
	@PostMapping( value = "/mchApplicationsRenew" )
	public ApiRespDto<UserApplyIssueRespDto> mchApplicationsRenew(@RequestBody ApiReqDto<MchApplicationsReq> req) {
		log.info("二级商户进件请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.mchApplicationsRenew(req.getBizContent()));
	}

	/**
	 * 进件结果查询
	 * @param req
	 * @return
	 */
	@ApiSign
	@ParamVerify
	@Inner(value = false)
	@ApiOperation(value = "进件结果查询", notes = "进件结果查询")
	@PostMapping( value = "/applicationsQuery" )
	public ApiRespDto<UserApplyQueryIssueRespDto> applicationsQuery(@RequestBody ApiReqDto<ApplicationsQueryReq> req) {
		log.info("进件结果查询请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.applicationsQuery(req.getBizContent()));
	}

	/**
	 * 进件结果通知
	 * @param
	 * @return
	 */
	@Inner(value = false)
	@GetMapping( value = "/applicationsNotify" )
	public void applicationsNotify() {
		intoManager.applicationsNotify();
	}

	/**
	 * 打款验证通知
	 * @param
	 * @return
	 */
	@Inner(value = false)
	@GetMapping( value = "/accountVerifyNotify" )
	public void accountVerifyNotify() {
		intoManager.accountVerifyNotify();
	}


	/**
	 * 获取验证码
	 * @param req
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@ApiOperation(value = "获取验证码", notes = "获取验证码")
	@PostMapping( value = "/getSmsCodes" )
	public ApiRespDto getSmsCodes(@RequestBody ApiReqDto<SmsCodesReqDto> req) {
		log.info("获取验证码请求参数:{}", JSON.toJSON(req));
		return ApiRespDto.ok(intoManager.getSmsCodes(req.getBizContent()));
	}

	/**
	 * 查询用户进件信息
	 * @param bizUsrId
	 * @param usrType
	 * @return
	 */
	@Inner(value = false)
	@GetMapping("/queryUserInfo")
	ResponseDto<VUsrInfo> queryUserInfo(@RequestParam(value = "bizUsrId") String bizUsrId, @RequestParam(value = "usrType") String usrType){
		VUsrInfo vUsrInfo = vUsrInfoService.queryUserInfo(bizUsrId,usrType);
		if(null != vUsrInfo){
			return ResponseDto.successResp(vUsrInfo);
		}else{
			return ResponseDto.failureResp("40001046", BizUserTypeEnum.get(usrType).getMsg()+"的用户号为{"+bizUsrId+"}的用户信息不存在！");
		}

	}




}
