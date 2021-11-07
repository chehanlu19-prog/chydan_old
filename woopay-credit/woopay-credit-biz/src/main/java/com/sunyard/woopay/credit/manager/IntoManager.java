package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.NotifyTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.config.NotifyConfig;
import com.sunyard.woopay.credit.dto.FileRecordReqDto;
import com.sunyard.woopay.credit.dto.SmsCodesReqDto;
import com.sunyard.woopay.credit.dto.UserInfoSyncListReqDto;
import com.sunyard.woopay.credit.dto.UserInfoSyncReqDto;
import com.sunyard.woopay.credit.dto.open.ApplicationsQueryReq;
import com.sunyard.woopay.credit.dto.open.CusApplicationsRenewReq;
import com.sunyard.woopay.credit.dto.open.CusApplicationsReq;
import com.sunyard.woopay.credit.dto.open.MchApplicationsReq;
import com.sunyard.woopay.credit.dto.res.ApplicationsRes;
import com.sunyard.woopay.credit.dto.res.SmsCodesRespDto;
import com.sunyard.woopay.credit.dto.res.UploadFilesRes;
import com.sunyard.woopay.credit.dto.res.UserInfoRes;
import com.sunyard.woopay.credit.entity.VMerchantApplyDetail;
import com.sunyard.woopay.credit.entity.VPersonApplyDetail;
import com.sunyard.woopay.credit.entity.VUserApplication;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import com.sunyard.woopay.credit.exception.IntoException;
import com.sunyard.woopay.credit.service.VMerchantApplyDetailService;
import com.sunyard.woopay.credit.service.VPersonApplyDetailService;
import com.sunyard.woopay.credit.service.VUserApplicationService;
import com.sunyard.woopay.credit.service.VUsrInfoService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.detail.UserApplyDetailData;
import com.sunyard.woopay.service.account.dto.detail.info.*;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueRespDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplySmsCodeIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplySmsCodeIssueRespDto;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.SysFile;
import com.sunyard.woopay.service.calc.entity.SysNotify;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@Service
@AllArgsConstructor
@EnableAsync
public class IntoManager {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;
	@Autowired
	private ApplicationApi applicationApi;
	@Autowired
	private MessageNotifyFeign messageNotifyFeign;
	@Autowired
	private TxnBaseFeign txnBaseFeign;
	@Autowired
	private OssService ossService;
	@Autowired
	private MchApplyRetry mchApplyRetry;

//	@Autowired
//	private RabbitService rabbitService;
//	@Autowired
//	private ApplyRabbitConfig rabbitDirectConfig;

	private final VUsrInfoService vUsrInfoService;
	private final VUserApplicationService vUserApplicationService;
	private final VPersonApplyDetailService vPersonApplyDetailService;
	private final VMerchantApplyDetailService vMerchantApplyDetailService;
	private final NotifyConfig notifyConfig;
	private final Integer size = 100;


	/**
	 * 用户信息同步
	 * @param req
	 * @return
	 */
	public ResponseDto userInfoSyncList(UserInfoSyncListReqDto req) {
		try{
			if(req.getUserInfoList().size()>size){
				return ResponseDto.failureResp(RespCode.FAIL.value(),"超过最大长度100条限制,同步失败");
			}
			List bUsrInfoInsertList = new ArrayList<VUsrInfo>();
			List bUsrInfoUpdateList = new ArrayList<VUsrInfo>();
			for(UserInfoSyncReqDto userInfoSyncReqDto : req.getUserInfoList()){
				VUsrInfo vUsrInfo = ConvertUtils.convertData(userInfoSyncReqDto, VUsrInfo.class);
				vUsrInfo.setMetadata(JSONObject.toJSONString(vUsrInfo.getMetadata()));
				QueryWrapper wrapper = new QueryWrapper();
				wrapper.eq("biz_usr_id", vUsrInfo.getBizUsrId());
				wrapper.eq("usr_type", vUsrInfo.getUsrType());
				VUsrInfo vUsrInfoOne = vUsrInfoService.getOne(wrapper);
				if(vUsrInfoOne ==null){
					vUsrInfo.setUserId(sequence.nextNo());
					vUsrInfo.setStatus("N");
					vUsrInfo.setApplyFlag(UserApplyEnum.APPLY_INIT.getCode());
					vUsrInfo.setCreatedTime(LocalDateTime.now());
					vUsrInfo.setUpdatedTime(LocalDateTime.now());
					bUsrInfoInsertList.add(vUsrInfo);
				}else {
					vUsrInfo.setUserId(vUsrInfoOne.getUserId());
					vUsrInfo.setUpdatedTime(LocalDateTime.now());
					bUsrInfoUpdateList.add(vUsrInfo);
				}
			}

			vUsrInfoService.saveBatch(bUsrInfoInsertList);
			vUsrInfoService.updateBatchById(bUsrInfoUpdateList);
			UserInfoRes userInfoRes = new UserInfoRes("S");
			return ResponseDto.successResp(userInfoRes);
		}catch (Exception e){
			log.error("用户信息批量同步接口，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 上传文件
	 * @param req
	 * @return
	 */
	public ResponseDto uploadFiles(FileRecordReqDto req) {
//		String bucketName = "intoImage"; //上传文件桶名称

		try{
			userIsEmpty(req.getCreatedUserId(),"");

			String fileString = req.getFileString();
			byte[] fileDate = Base64.getDecoder().decode(fileString);
			Integer no = req.getFileName().lastIndexOf(".");
			if(req.getFileName().lastIndexOf(".")<0){
				IntoException.noLegal("fileName",req.getFileName());
			}
			String fileTyle = req.getFileName().substring(no);
			InputStream inputStream = new ByteArrayInputStream(fileDate);

			String fileId = sequence.nextNo();
			Boolean status =  ossService.upload(fileId+fileTyle,inputStream);

			if (status){
				SysFile sysFile = new SysFile();
					sysFile.setId(fileId);
					sysFile.setFileName(fileId+fileTyle);
					sysFile.setBucketName(ossService.getDefaultBucket());
					sysFile.setOriginal(req.getFileName());
					sysFile.setType(fileTyle);
					sysFile.setFileSize( new Integer(fileDate.length).longValue());
					sysFile.setCreateUser(req.getCreatedUserId());
					sysFile.setCreateTime(LocalDateTime.now());
					sysFile.setUpdateUser("");
					sysFile.setUpdateTime(LocalDateTime.now());
					sysFile.setDelFlag("0");

				log.info("txnBaseFeign.filerecordSave请求参数:{}", JSON.toJSON(sysFile));
				Object rest = txnBaseFeign.filerecordSave(sysFile);
				log.info("txnBaseFeign.filerecordSave响应参数:{}", JSON.toJSON(rest));
				UploadFilesRes uploadFilesRes = new UploadFilesRes(fileId);
				return ResponseDto.successResp(uploadFilesRes);
			}else {
				return ResponseDto.failureResp(RespCode.FAIL.value(),"上传图片失败");
			}
		}catch (Exception e){
			log.error("上传文件接口，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 个人进件
	 * @param req
	 * @return
	 */
	public ResponseDto cusApplications(CusApplicationsReq req) {
		try{
			userIsEmpty(req.getBizUserId(),BizUserTypeEnum.PERSON.getCode());
			String applyId = sequence.nextNo();
//		进件记录
			cusApplyRecord(applyId,req);
//		进件详情记录
			vPersonApplyDetailServiceSave(applyId,req);
//		进件发起
//			mchApplyRetry.apply(vPersonApplyParam(applyId,req));
//			ApplicationsRes applicationsRes = new ApplicationsRes();
//			applicationsRes.setReqApplyId(req.getReqApplyId());
//			applicationsRes.setApplyId(applyId);
//			applicationsRes.setApplyStatus(UserApplyEnum.APPLY_ACCEPT.getCode());
//			return ResponseDto.successResp(applicationsRes);
			return mchApplyRetry.applySync(vPersonApplyParam(applyId,req));
			// 存放队列（延迟处理）
//			rabbitService.sendMsgDelay(
//					rabbitDirectConfig.getAccountApplyExchangeName(),
//					rabbitDirectConfig.getAccountApplyRouteKey(), messageDto, 0);

//			return apply(vPersonApplyParam(applyId,req));
		}catch (Exception e){
			log.error("个人进件，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}

	}

	/**
	 * 个人进件修改
	 * @param req
	 * @return
	 */
	public ResponseDto cusApplicationsRenew(CusApplicationsRenewReq req) {
		try{
			userIsEmpty(req.getBizUserId(),BizUserTypeEnum.PERSON.getCode());
			String applyId = sequence.nextNo();
//		进件记录
			cusApplyRecordRenew(applyId,req);
//		进件详情记录
			vPersonApplyDetailServiceSaveRenew(applyId,req);
//		进件发起
//			mchApplyRetry.apply(vPersonApplyParam(applyId,req));
//			return ResponseDto.successResp(new ApplicationsRes(req.getReqApplyId(),applyId,UserApplyEnum.APPLY_ACCEPT.getCode()));

			return applyRenew(vPersonApplyParamRenew(applyId,req));
		}catch (Exception e){
			log.error("个人进件，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}

	}

	/**
	 * 二级商户进件
	 */
	public ResponseDto mchApplications(MchApplicationsReq req) {
		try{
			userIsEmpty(req.getBizUserId(),BizUserTypeEnum.MERCHANT.getCode());
			String applyId = sequence.nextNo();
			// 进件记录
			mchApplyRecord(applyId,req);
			// 进件详情记录
			vMerchantApplyDetailSave(applyId,req);
			/*// 进件发起
			mchApplyRetry.apply(vMerchantApplyParam(applyId,req));
			ApplicationsRes applicationsRes = new ApplicationsRes();
			applicationsRes.setReqApplyId(req.getReqApplyId());
			applicationsRes.setApplyId(applyId);
			applicationsRes.setApplyStatus(UserApplyEnum.APPLY_ACCEPT.getCode());
//			applicationsRes.setAcctValidation(new Object());
			return ResponseDto.successResp(applicationsRes);*/
//			return apply(vMerchantApplyParam(applyId,req));

			// 同步发起商户进件
			return mchApplyRetry.applySync(vMerchantApplyParam(applyId,req));

		}catch (Exception e){
			log.error("二级商户进件，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 二级商户进件修改
	 */
	public ResponseDto mchApplicationsRenew(MchApplicationsReq req) {
		try{
			userIsEmpty(req.getBizUserId(),BizUserTypeEnum.MERCHANT.getCode());
			String applyId = sequence.nextNo();
//		进件记录
			mchApplyRecord(applyId,req);
//		进件详情记录
			vMerchantApplyDetailSave(applyId,req);
//		进件发起
			mchApplyRetry.applyAsync(vMerchantApplyParam(applyId,req));
//			return ResponseDto.successResp(new ApplicationsRes(req.getReqApplyId(),"",UserApplyEnum.APPLY_ACCEPT.getCode()));

			return applyRenew(vMerchantApplyParam(applyId,req));
		}catch (Exception e){
			log.error("二级商户进件，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}

	}


	public ResponseDto applicationsQuery(ApplicationsQueryReq req) {
		try{
			// 查询条件
			QueryWrapper<VUserApplication> queryWrapper = new QueryWrapper<>();
				if(StringUtils.isNotEmpty(req.getApplyId())){
					queryWrapper.lambda().eq(VUserApplication::getApplyId, req.getApplyId());
				}else {
					queryWrapper.lambda().eq(VUserApplication::getReqApplyId, req.getReqApplyId());
				}
			VUserApplication vUserApplication = vUserApplicationService.getOne(queryWrapper);
			if(null != vUserApplication){
				return ResponseDto.successResp(
						new ApplicationsRes(vUserApplication.getReqApplyId(),vUserApplication.getApplyId(),vUserApplication.getApplyResult(),vUserApplication.getAcctValidation()));
			}else {
				throw IntoException.APPLY_ID_NO_EXIST;
			}

		}catch (Exception e){
			log.error("进件结果查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}

	}

	/**
	 * 进件结果通知
	 */
	public void applicationsNotify() {
		try{
			QueryWrapper queryWrapper = new QueryWrapper<>();
			queryWrapper.in("notify_status","0","2");
				queryWrapper.in("apply_result","S","F");
			List<VUserApplication> vUserApplicationList  = vUserApplicationService.list(queryWrapper);

			for(VUserApplication vUserApplication : vUserApplicationList){
				SysNotify sysNotify = txnBaseFeign.findNotifyOne(vUserApplication.getBizSysId(), NotifyTypeEnum.APPLY_RESULT.getCode()).getData();
				MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
					messageNotifyRequestDto.setEventId("202104090000");
					messageNotifyRequestDto.setSystemId(vUserApplication.getBizSysId());
					messageNotifyRequestDto.setDestination(sysNotify.getNotifyUrl());
					messageNotifyRequestDto.setContent(JSONObject.toJSONString(vUserApplication));

				log.info("messageNotifyFeign.postMessage请求参数:{}", JSON.toJSON(messageNotifyRequestDto));
				R response = messageNotifyFeign.postMessage(messageNotifyRequestDto);
				log.info("messageNotifyFeign.postMessage响应参数:{}", JSON.toJSON(response));
				if(vUserApplication.getNotifyStatus().equals("0")){
					vUserApplication.setNotifyStatus("1");
				}else {
					vUserApplication.setNotifyStatus("3");
				}

				vUserApplicationService.updateById(vUserApplication);
			}
		}catch (Exception e){
			log.error("进件结果通知，发送请求失败！！！", e);
		}

	}

	/**
	 * 账户验证信息通知
	 */
	public void accountVerifyNotify() {
		try{
			QueryWrapper queryWrapper = new QueryWrapper<>();
			queryWrapper.in("notify_status","0","1");
			queryWrapper.isNotNull("metadata");
			List<VUserApplication> vUserApplicationList  = vUserApplicationService.list(queryWrapper);

			for(VUserApplication vUserApplication : vUserApplicationList){
				SysNotify sysNotify = txnBaseFeign.findNotifyOne(vUserApplication.getBizSysId(), NotifyTypeEnum.ACCT_VERIFY.getCode()).getData();
				MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
				messageNotifyRequestDto.setEventId("202104090004");
				messageNotifyRequestDto.setSystemId(vUserApplication.getBizSysId());
				messageNotifyRequestDto.setDestination(sysNotify.getNotifyUrl());
				messageNotifyRequestDto.setContent(JSONObject.toJSONString(vUserApplication));
				log.info("messageNotifyFeign.postMessage请求参数:{}", JSON.toJSON(messageNotifyRequestDto));
				R response = messageNotifyFeign.postMessage(messageNotifyRequestDto);
				log.info("messageNotifyFeign.postMessage响应参数:{}", JSON.toJSON(response));
				if(vUserApplication.getNotifyStatus().equals("0")){
					vUserApplication.setNotifyStatus("2");
				}else {
					vUserApplication.setNotifyStatus("3");
				}
				vUserApplicationService.updateById(vUserApplication);
			}
		}catch (Exception e){
			log.error("账户验证信息通知，发送请求失败！！！", e);
		}

	}

	private void userIsEmpty(String bizUsrId,String userType){
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("biz_usr_id", bizUsrId);
		if(!StringUtils.isEmpty(userType)){
			wrapper.eq("usr_type", userType);
		}
		VUsrInfo vUsrInfoOne = vUsrInfoService.getOne(wrapper);
		if(vUsrInfoOne ==null){
			throw IntoException.BIZ_USR_ID_EXIST;
		}
	}

	/**
	 * 个人进件记录
	 * @param applyId
	 * @param req
	 */
	private void cusApplyRecord(String applyId,CusApplicationsReq req){
		QueryWrapper queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("req_apply_id",req.getReqApplyId());
		if(vUserApplicationService.getOne(queryWrapper) != null){
			throw IntoException.APPLY_ID_EXIST;
		}
		VUserApplication vUserApplication = new VUserApplication();
		vUserApplication.setApplyId(applyId);
		vUserApplication.setReqApplyId(req.getReqApplyId());
		vUserApplication.setUserType(BizUserTypeEnum.PERSON.getCode());
		vUserApplication.setBizSysId(req.getBizSysId());
		vUserApplication.setBizUserId(req.getBizUserId());
		vUserApplication.setApplyResult(UserApplyEnum.APPLY_ACCEPT.getCode());
		vUserApplication.setNotifyStatus("0");
		vUserApplication.setCreatedTime(LocalDateTime.now());
		vUserApplication.setUpdatedTime(LocalDateTime.now());
		vUserApplicationService.save(vUserApplication);
	}
	/**
	 * 个人进件修改记录
	 * @param applyId
	 * @param req
	 */
	private void cusApplyRecordRenew(String applyId,CusApplicationsRenewReq req){
		QueryWrapper queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("req_apply_id",req.getReqApplyId());
		if(vUserApplicationService.getOne(queryWrapper) != null){
			throw IntoException.APPLY_ID_EXIST;
		}
		VUserApplication vUserApplication = new VUserApplication();
		vUserApplication.setApplyId(applyId);
		vUserApplication.setReqApplyId(req.getReqApplyId());
		vUserApplication.setUserType(BizUserTypeEnum.PERSON.getCode());
		vUserApplication.setBizSysId(req.getBizSysId());
		vUserApplication.setBizUserId(req.getBizUserId());
		vUserApplication.setApplyResult(UserApplyEnum.APPLY_ACCEPT.getCode());
		vUserApplication.setNotifyStatus("0");
		vUserApplication.setCreatedTime(LocalDateTime.now());
		vUserApplication.setUpdatedTime(LocalDateTime.now());
		vUserApplicationService.save(vUserApplication);
	}

	/**
	 * 二级商户进件记录
	 * @param applyId
	 * @param req
	 */
	private void mchApplyRecord(String applyId,MchApplicationsReq req){
		if(vUserApplicationService.getById(applyId) != null){
			throw IntoException.APPLY_ID_EXIST;
		}
		VUserApplication vUserApplication = new VUserApplication();
		vUserApplication.setApplyId(applyId);
		vUserApplication.setReqApplyId(req.getReqApplyId());
		vUserApplication.setUserType(BizUserTypeEnum.MERCHANT.getCode());
		vUserApplication.setBizSysId(req.getBizSysId());
		vUserApplication.setBizUserId(req.getBizUserId());
		vUserApplication.setApplyResult(UserApplyEnum.APPLY_ACCEPT.getCode());
		vUserApplication.setNotifyStatus("0");
		vUserApplication.setCreatedTime(LocalDateTime.now());
		vUserApplication.setUpdatedTime(LocalDateTime.now());
		vUserApplicationService.save(vUserApplication);
	}

	/**
	 * 二级商户进件记录
	 * @param applyId
	 * @param req
	 */
	private void mchApplyRecordRenew(String applyId,MchApplicationsReq req){
		if(vUserApplicationService.getById(applyId) != null){
			throw IntoException.APPLY_ID_EXIST;
		}
		VUserApplication vUserApplication = new VUserApplication();
		vUserApplication.setApplyId(applyId);
		vUserApplication.setReqApplyId(req.getReqApplyId());
		vUserApplication.setUserType(BizUserTypeEnum.MERCHANT.getCode());
		vUserApplication.setBizSysId(req.getBizSysId());
		vUserApplication.setBizUserId(req.getBizUserId());
		vUserApplication.setApplyResult(UserApplyEnum.APPLY_ACCEPT.getCode());
		vUserApplication.setNotifyStatus("0");
		vUserApplication.setCreatedTime(LocalDateTime.now());
		vUserApplication.setUpdatedTime(LocalDateTime.now());
		vUserApplicationService.save(vUserApplication);
	}

	/**
	 * 个人进件详情记录
	 * @param applyId
	 * @param req
	 */
	private void vPersonApplyDetailServiceSave(String applyId,CusApplicationsReq req){

		VPersonApplyDetail vPersonApplyDetail = new VPersonApplyDetail();
		vPersonApplyDetail.setApplyId(applyId);
		vPersonApplyDetail.setIdCard(JSONObject.toJSONString(req.getIdCard()));
		vPersonApplyDetail.setMobileNumber(req.getMobileNumber());
		vPersonApplyDetail.setSettleAcct(JSONObject.toJSONString(req.getSettleAcct()));
		vPersonApplyDetail.setSmsCode(req.getSmsCode());
		vPersonApplyDetail.setPassword(req.getPassword());
		vPersonApplyDetail.setMetadata(JSONObject.toJSONString(req.getMetadata()));
		vPersonApplyDetailService.save(vPersonApplyDetail);
	}
	/**
	 * 个人进件详情记录
	 * @param applyId
	 * @param req
	 */
	private void vPersonApplyDetailServiceSaveRenew(String applyId,CusApplicationsRenewReq req){

		VPersonApplyDetail vPersonApplyDetail = new VPersonApplyDetail();
		vPersonApplyDetail.setApplyId(applyId);
		vPersonApplyDetail.setIdCard(JSONObject.toJSONString(req.getIdCard()));
		vPersonApplyDetail.setMobileNumber(req.getMobileNumber());
		vPersonApplyDetail.setSettleAcct(JSONObject.toJSONString(req.getSettleAcct()));
		vPersonApplyDetail.setSmsCode(req.getSmsCode());
//		vPersonApplyDetail.setPassword(req.getPassword());
//		vPersonApplyDetail.setMetadata(JSONObject.toJSONString(req.getMetadata()));
		vPersonApplyDetailService.save(vPersonApplyDetail);
	}

	/**
	 *申请
	 * @param userApplyIssueReqDto
	 * @return
	 */
	private ResponseDto apply(UserApplyIssueReqDto userApplyIssueReqDto){
		log.info("applicationApi.userApplication请求参数:{}", JSON.toJSON(userApplyIssueReqDto));
		ResponseDto<UserApplyIssueRespDto> responseDto = applicationApi.userApplication(userApplyIssueReqDto);
		log.info("applicationApi.userApplication响应参数:{}", JSON.toJSON(responseDto));
		if (RespCode.SUCCESS.getCode().equals(responseDto.getCode())){
			UserApplyIssueRespDto userApplyIssueRespDto = responseDto.getBizContent();
			VUserApplication vUserApplication = new VUserApplication();
				vUserApplication.setApplyId(userApplyIssueRespDto.getReqApplyId());
				vUserApplication.setResApplyId(userApplyIssueRespDto.getApplyId());
				vUserApplication.setApplyResult(userApplyIssueRespDto.getApplyStatus());
			vUserApplicationService.updateById(vUserApplication);
		}
		return responseDto;
	}
	/**
	 *申请修改
	 * @param userApplyIssueReqDto
	 * @return
	 */
	private ResponseDto applyRenew(UserApplyIssueReqDto userApplyIssueReqDto){
		log.info("applicationApi.userApplication请求参数:{}", JSON.toJSON(userApplyIssueReqDto));
		ResponseDto<UserApplyIssueRespDto> responseDto = applicationApi.userApplication(userApplyIssueReqDto);
		log.info("applicationApi.userApplication响应参数:{}", JSON.toJSON(responseDto));
//		if (RespCode.SUCCESS.getCode().equals(responseDto.getCode())){
//			UserApplyIssueRespDto userApplyIssueRespDto = responseDto.getBizContent();
//			VUserApplication vUserApplication = new VUserApplication();
//				vUserApplication.setApplyId(userApplyIssueRespDto.getReqApplyId());
//				vUserApplication.setResApplyId(userApplyIssueRespDto.getApplyId());
//				vUserApplication.setApplyResult(userApplyIssueRespDto.getApplyStatus());
//			vUserApplicationService.updateById(vUserApplication);
//		}
		return responseDto;
	}

	/**
	 * 个人进件参数准备
	 * @param applyId
	 * @param req
	 * @return
	 */
	private UserApplyIssueReqDto vPersonApplyParam(String applyId,CusApplicationsReq req){
		R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getIdCard().getCopy());
		SysFile fileRecordC = rc.getData();
		if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getIdCard().getCopy())){
			throw IntoException.IDCARD_COPY_NO_DATA;
		}
		R<SysFile> rn = txnBaseFeign.filerecordGetById(req.getIdCard().getNational());
		SysFile fileRecordN = rn.getData();
		if(fileRecordN == null || !StringUtils.equals(fileRecordN.getId(),req.getIdCard().getNational())){
			throw IntoException.IDCARD_NATIONAL_NO_DATA;
		}

		UserApplyIssueReqDto userApplyIssueReqDto = new UserApplyIssueReqDto();
			userApplyIssueReqDto.setBizSysId(req.getBizSysId());
			userApplyIssueReqDto.setBizUsrId(req.getBizUserId());
			userApplyIssueReqDto.setUserType(BizUserTypeEnum.PERSON.getCode());
			userApplyIssueReqDto.setDefaultFlag(req.getDefaultFlag());
			userApplyIssueReqDto.setAccountRouteId(req.getAccountRouteId());
			userApplyIssueReqDto.setReqApplyId(applyId);
				UserApplyDetailData userApplyDetailData = new UserApplyDetailData();
				req.getIdCard().setCopy(fileRecordC.getFileName());
				req.getIdCard().setNational(fileRecordN.getFileName());
				IdCardInfo idCardInfo = ConvertUtils.convertData(req.getIdCard(), IdCardInfo.class);
				SettleAcctInfo settleAcctInfo = ConvertUtils.convertData(req.getSettleAcct(), SettleAcctInfo.class);
			userApplyDetailData.setIdCardInfo(idCardInfo);
			userApplyDetailData.setSettleAcctInfo(settleAcctInfo);
			userApplyDetailData.setMobileNumber(req.getMobileNumber());
			userApplyDetailData.setSmsCode(req.getSmsCode());
			userApplyDetailData.setPassword(req.getPassword());
			userApplyDetailData.setMetadata(JSONObject.toJSONString(req.getMetadata()));
			userApplyIssueReqDto.setUserApplyDetailData(userApplyDetailData);
		return userApplyIssueReqDto;
	}

	/**
	 * 个人进件参数准备
	 * @param applyId
	 * @param req
	 * @return
	 */
	private UserApplyIssueReqDto vPersonApplyParamRenew(String applyId,CusApplicationsRenewReq req){
		R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getIdCard().getCopy());
		SysFile fileRecordC = rc.getData();
		if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getIdCard().getCopy())){
			throw IntoException.IDCARD_COPY_NO_DATA;
		}
		R<SysFile> rn = txnBaseFeign.filerecordGetById(req.getIdCard().getNational());
		SysFile fileRecordN = rn.getData();
		if(fileRecordN == null || !StringUtils.equals(fileRecordN.getId(),req.getIdCard().getNational())){
			throw IntoException.IDCARD_NATIONAL_NO_DATA;
		}

		UserApplyIssueReqDto userApplyIssueReqDto = new UserApplyIssueReqDto();
		userApplyIssueReqDto.setBizSysId(req.getBizSysId());
		userApplyIssueReqDto.setBizUsrId(req.getBizUserId());
		userApplyIssueReqDto.setUserType(BizUserTypeEnum.PERSON.getCode());
		userApplyIssueReqDto.setDefaultFlag(req.getDefaultFlag());
		userApplyIssueReqDto.setAccountRouteId(req.getAccountRouteId());
		userApplyIssueReqDto.setReqApplyId(applyId);
		userApplyIssueReqDto.setApplyId(req.getApplyId());
		UserApplyDetailData userApplyDetailData = new UserApplyDetailData();
		req.getIdCard().setCopy(fileRecordC.getFileName());
		req.getIdCard().setNational(fileRecordN.getFileName());
		IdCardInfo idCardInfo = ConvertUtils.convertData(req.getIdCard(), IdCardInfo.class);
		SettleAcctInfo settleAcctInfo = ConvertUtils.convertData(req.getSettleAcct(), SettleAcctInfo.class);
		userApplyDetailData.setIdCardInfo(idCardInfo);
		userApplyDetailData.setSettleAcctInfo(settleAcctInfo);
		userApplyDetailData.setMobileNumber(req.getMobileNumber());
		userApplyDetailData.setSmsCode(req.getSmsCode());
//		userApplyDetailData.setPassword(req.getPassword());
//		userApplyDetailData.setMetadata(JSONObject.toJSONString(req.getMetadata()));
		userApplyIssueReqDto.setUserApplyDetailData(userApplyDetailData);
		return userApplyIssueReqDto;
	}

	/**
	 * 二级商户进件详情记录
	 * @param applyId
	 * @param req
	 */
	private void vMerchantApplyDetailSave(String applyId,MchApplicationsReq req){
		VMerchantApplyDetail vMerchantApplyDetail = new VMerchantApplyDetail();
			vMerchantApplyDetail.setApplyId(applyId);
			vMerchantApplyDetail.setOrganizationType(req.getOrganizationType());
			vMerchantApplyDetail.setShortName(req.getShortName());
			vMerchantApplyDetail.setBusinessLicense(JSONObject.toJSONString(req.getBusinessLicense()));
			vMerchantApplyDetail.setOrganizationCert(JSONObject.toJSONString(req.getOrganizationCert()));
			vMerchantApplyDetail.setTaxRegistrationCert(JSONObject.toJSONString(req.getTaxRegistrationCert()));
			vMerchantApplyDetail.setSettleAcct(JSONObject.toJSONString(req.getSettleAcct()));
			vMerchantApplyDetail.setLegalPersonIdCard(JSONObject.toJSONString(req.getLegalPersonIdCard()));
			vMerchantApplyDetail.setContactIdCard(JSONObject.toJSONString(req.getContactIdCard()));
			vMerchantApplyDetail.setLegalPersonMobileNumber(req.getLegalPersonMobileNumber());
			vMerchantApplyDetail.setContactMobileNumber(req.getContactMobileNumber());
			vMerchantApplyDetail.setContactEmail(req.getContactEmail());
			vMerchantApplyDetail.setBusinessInfo(JSONObject.toJSONString(req.getBusinessInfo()));
			vMerchantApplyDetail.setHoldingCompany(JSONObject.toJSONString(req.getHoldingCompany()));
			vMerchantApplyDetail.setAdditionImgs(JSONObject.toJSONString(req.getAdditionImgs()));
			vMerchantApplyDetail.setAdditionDesc(req.getAdditionDesc());
			vMerchantApplyDetail.setPassword(req.getPassword());
			vMerchantApplyDetail.setMetadata(JSONObject.toJSONString(req.getMetadata()));
		vMerchantApplyDetailService.save(vMerchantApplyDetail);
	}

	/**
	 *
	 * 二级商户进件参数准备
	 * @param applyId
	 * @param req
	 * @return
	 */
	private UserApplyIssueReqDto vMerchantApplyParam(String applyId,MchApplicationsReq req){
		UserApplyIssueReqDto userApplyIssueReqDto = new UserApplyIssueReqDto();
			userApplyIssueReqDto.setBizSysId(req.getBizSysId());
			userApplyIssueReqDto.setBizUsrId(req.getBizUserId());
			userApplyIssueReqDto.setUserType(BizUserTypeEnum.MERCHANT.getCode());
			userApplyIssueReqDto.setDefaultFlag(req.getDefaultFlag());
			userApplyIssueReqDto.setAccountRouteId(req.getAccountRouteId());
			userApplyIssueReqDto.setReqApplyId(applyId);
			if(!StringUtils.isEmpty(req.getApplyId())){
				userApplyIssueReqDto.setApplyId(req.getApplyId());
			}
			UserApplyDetailData userApplyDetailData = new UserApplyDetailData();
				userApplyDetailData.setOrganizationType(req.getOrganizationType());
				userApplyDetailData.setShortName(req.getShortName());
				userApplyDetailData.setBusinessLicenseInfo(businessLicenseInfoSet(req));
				userApplyDetailData.setOrganizationCertInfo(organizationCertInfoSet(req));
				userApplyDetailData.setTaxRegistrationCertInfo(taxRegistrationCertInfoSet(req));
					SettleAcctInfo settleAcctInfo = ConvertUtils.convertData(req.getSettleAcct(), SettleAcctInfo.class);
				userApplyDetailData.setSettleAcctInfo(settleAcctInfo);
				userApplyDetailData.setLegalPersonIdCardInfo(legalPersonIdCardInfoSet(req));
				userApplyDetailData.setContactIdCardInfo(contactIdCardInfoSet(req));
					BusinessInfo businessInfo = ConvertUtils.convertData(req.getBusinessInfo(), BusinessInfo.class);
				userApplyDetailData.setBusinessInfo(businessInfo);
					HoldingCompanyInfo holdingCompanyInfo = ConvertUtils.convertData(req.getHoldingCompany(), HoldingCompanyInfo.class);
				userApplyDetailData.setHoldingCompanyInfo(holdingCompanyInfo);
				userApplyDetailData.setLegalPersonMobileMumber(req.getLegalPersonMobileNumber());
				userApplyDetailData.setContactMobileNumber(req.getContactMobileNumber());
				userApplyDetailData.setContactEmail(req.getContactEmail());
				userApplyDetailData.setSmsCode(req.getSmsCode());
				userApplyDetailData.setPassword(req.getPassword());
				userApplyDetailData.setAdditionImgs(req.getAdditionImgs());
				userApplyDetailData.setAdditionDesc(req.getAdditionDesc());
				userApplyDetailData.setMetadata(JSONObject.toJSONString(req.getMetadata()));
			userApplyIssueReqDto.setUserApplyDetailData(userApplyDetailData);
		return userApplyIssueReqDto;
	}

	/**
	 * 联系人证件信息
	 * @param req
	 * @return
	 */
	private ContactIdCardInfo contactIdCardInfoSet(MchApplicationsReq req) {
		ContactIdCardInfo contactIdCardInfo = ConvertUtils.convertData(req.getContactIdCard(), ContactIdCardInfo.class);
		if(req.getContactIdCard()!=null && !StringUtils.isEmpty(req.getContactIdCard().getCopy())){
			R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getContactIdCard().getCopy());
			SysFile fileRecordC = rc.getData();
			if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getContactIdCard().getCopy())){
				throw IntoException.CONTACT_COPY_IDCARD_NO_DATA;
			}
			contactIdCardInfo.setCopy(fileRecordC.getFileName());
		}
		if(req.getContactIdCard()!=null && !StringUtils.isEmpty(req.getContactIdCard().getNational())){
			R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getContactIdCard().getNational());
			SysFile fileRecordC = rc.getData();
			if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getContactIdCard().getNational())){
				throw IntoException.CONTACT_NATIONAL_IDCARD_NO_DATA;
			}
			contactIdCardInfo.setNational(fileRecordC.getFileName());
		}
		return contactIdCardInfo;
	}

	/**
	 * 法人证件信息
	 * @param req
	 * @return
	 */
	private LegalPersonIdCardInfo legalPersonIdCardInfoSet(MchApplicationsReq req) {
		LegalPersonIdCardInfo legalPersonIdCardInfo = ConvertUtils.convertData(req.getLegalPersonIdCard(), LegalPersonIdCardInfo.class);
		if (!StringUtils.isEmpty(req.getLegalPersonIdCard().getCopy())) {
			R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getLegalPersonIdCard().getCopy());
			SysFile fileRecordC = rc.getData();
			if (fileRecordC == null || !StringUtils.equals(fileRecordC.getId(), req.getLegalPersonIdCard().getCopy())) {
				throw IntoException.LEGALPERSON_COPY_IDCARD_NO_DATA;
			}
			legalPersonIdCardInfo.setCopy(fileRecordC.getFileName());
		}

		if(!StringUtils.isEmpty(req.getLegalPersonIdCard().getNational())){
			R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getLegalPersonIdCard().getNational());
			SysFile fileRecordC = rc.getData();
			if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getLegalPersonIdCard().getNational())){
				throw IntoException.LEGALPERSON_NATIONAL_IDCARD_NO_DATA;
			}
			legalPersonIdCardInfo.setNational(fileRecordC.getFileName());
		}
		return legalPersonIdCardInfo;
	}

	/**
	 * 税务登记证
	 * @param req
	 * @return
	 */
	private TaxRegistrationCertInfo taxRegistrationCertInfoSet(MchApplicationsReq req) {
		TaxRegistrationCertInfo taxRegistrationCertInfo = ConvertUtils.convertData(req.getTaxRegistrationCert(), TaxRegistrationCertInfo.class);
		if(req.getTaxRegistrationCert()!=null && !StringUtils.isEmpty(req.getTaxRegistrationCert().getCopy())){
			R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getTaxRegistrationCert().getCopy());
			SysFile fileRecordC = rc.getData();
			if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getTaxRegistrationCert().getCopy())){
				throw IntoException.TAX_REGISTRATION_CERT_NO_DATA;
			}
			taxRegistrationCertInfo.setCopy(fileRecordC.getFileName());
		}
		return taxRegistrationCertInfo;
	}

	/**
	 * 组织机构代码证
	 * @param req
	 * @return
	 */
	private OrganizationCertInfo organizationCertInfoSet(MchApplicationsReq req) {
		OrganizationCertInfo organizationCertInfo = ConvertUtils.convertData(req.getOrganizationCert(), OrganizationCertInfo.class);
		if(req.getOrganizationCert()!=null && !StringUtils.isEmpty(req.getOrganizationCert().getCopy())){
			R<SysFile> rc = txnBaseFeign.filerecordGetById(req.getOrganizationCert().getCopy());
			SysFile fileRecordC = rc.getData();
			if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),req.getOrganizationCert().getCopy())){
				throw IntoException.ORGANIZATION_CERT_NO_DATA;
			}
			organizationCertInfo.setCopy(fileRecordC.getFileName());
		}
		return organizationCertInfo;
	}

	/**
	 * 营业执照信息
	 * @param req
	 * @return
	 */
	private BusinessLicenseInfo businessLicenseInfoSet(MchApplicationsReq req) {
		BusinessLicenseInfo businessLicenseInfo = ConvertUtils.convertData(req.getBusinessLicense(), BusinessLicenseInfo.class);
		if(!StringUtils.isEmpty(businessLicenseInfo.getCopy())){
			R<SysFile> rc = txnBaseFeign.filerecordGetById(businessLicenseInfo.getCopy());
			SysFile fileRecordC = rc.getData();
			if(fileRecordC == null || !StringUtils.equals(fileRecordC.getId(),businessLicenseInfo.getCopy())){
				throw IntoException.BUSINESS_LICENSE_NO_DATA;
			}
			businessLicenseInfo.setCopy(fileRecordC.getFileName());
		}
		return businessLicenseInfo;
	}

//	public ResponseDto applicationsInform(ApplicationsInformReq req) {
//		log.info("notifyServiceFeign.applicationsInform请求参数:{}", JSON.toJSON(req));
//		Object res = notifyServiceFeign.applicationsInform(req);
//		log.info("notifyServiceFeign.applicationsInform响应参数:{}", JSON.toJSON(res));
//		return null;
//	}

	/**
	 * 手机号验证码
	 * @param req
	 * @return
	 */
	public ResponseDto getSmsCodes(SmsCodesReqDto req) {
		// 组装请求参数
		UserApplySmsCodeIssueReqDto userApplySmsCodeIssueReqDto = new UserApplySmsCodeIssueReqDto();
		userApplySmsCodeIssueReqDto.setMobileNumber(req.getMobileNumber());
		ResponseDto responseDto = null;
		try {
			// 调用接口
			responseDto = applicationApi.userApplySmsCode(userApplySmsCodeIssueReqDto);
			log.info("手机号验证，响应：{}", JSONObject.toJSON(responseDto));
		} catch (Exception e) {
			log.error("进件结果查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
		// 响应结果
		return buildResponse(responseDto, req);
	}

	private ResponseDto buildResponse(ResponseDto responseDto, SmsCodesReqDto req) {
		if(responseDto.isSuccess()){
			UserApplySmsCodeIssueRespDto issueRespDto = ConvertUtils
					.convertData(responseDto.getBizContent(), UserApplySmsCodeIssueRespDto.class);
			SmsCodesRespDto smsCodesRes = new SmsCodesRespDto();
			smsCodesRes.setMobileNumber(issueRespDto.getMobileNumber());
			smsCodesRes.setStatus(issueRespDto.getStatus());
			return ResponseDto.successResp(smsCodesRes);
		} else {
			return ResponseDto.failureResp(responseDto.getSubCode(), responseDto.getSubMsg());
		}
	}




}
