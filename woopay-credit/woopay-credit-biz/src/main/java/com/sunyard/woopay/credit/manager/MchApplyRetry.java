package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.res.ApplicationsRes;
import com.sunyard.woopay.credit.entity.VUserApplication;
import com.sunyard.woopay.credit.service.VUserApplicationService;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueRespDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@Service
@AllArgsConstructor
public class MchApplyRetry {
	@Autowired
	private ApplicationApi applicationApi;
	private final VUserApplicationService vUserApplicationService;

//	@Async
//	@Retryable(value = Exception.class,maxAttempts = 3,backoff = @Backoff(delay = 3000,multiplier = 5))
	public void applyAsync(UserApplyIssueReqDto userApplyIssueReqDto) throws Exception{
		log.info("applicationApi.userApplication请求参数:{}", JSON.toJSON(userApplyIssueReqDto));
		ResponseDto<UserApplyIssueRespDto> responseDto = applicationApi.userApplication(userApplyIssueReqDto);
		log.info("applicationApi.userApplication响应参数:{}", JSON.toJSON(responseDto));

		if(responseDto.getCode().equals(RespCode.FAIL.getCode())){
			log.error("调用账务服务异常");
			throw new Exception("调用账务服务异常");
		}else if(responseDto.getCode().equals(RespCode.SUCCESS.getCode())){
			VUserApplication vUserApplication = new VUserApplication();
				vUserApplication.setApplyId(userApplyIssueReqDto.getReqApplyId());
				vUserApplication.setApplyResult(UserApplyEnum.APPLY_EXECUTE.getCode());
				vUserApplication.setResApplyId(responseDto.getBizContent().getApplyId());
			vUserApplicationService.updateById(vUserApplication);
		}else {
			VUserApplication vUserApplication = new VUserApplication();
			vUserApplication.setApplyId(userApplyIssueReqDto.getReqApplyId());
			vUserApplication.setApplyResult(UserApplyEnum.APPLY_FAIL.getCode());
			vUserApplicationService.updateById(vUserApplication);
		}
	}

	/**
	 * 用户进件申请（同步）
	 * @param userApplyIssueReqDto
	 * @throws Exception
	 */
	public ResponseDto applySync(UserApplyIssueReqDto userApplyIssueReqDto) throws Exception{
		log.info("applicationApi.userApplication请求参数:{}", JSON.toJSON(userApplyIssueReqDto));
		ResponseDto<UserApplyIssueRespDto> responseDto = applicationApi.userApplication(userApplyIssueReqDto);
		log.info("applicationApi.userApplication响应参数:{}", JSON.toJSON(responseDto));
		if(responseDto == null){
			throw new Exception("用户进件申请，调用账户服务异常");
		}
		// 解析返回处理结果
		if(responseDto.isSuccess()){
			UserApplyIssueRespDto userApplyIssueRespDto = ConvertUtils
					.convertData(responseDto.getBizContent(),UserApplyIssueRespDto.class);
			VUserApplication vUserApplication = new VUserApplication();
			switch (UserApplyEnum.get(userApplyIssueRespDto.getApplyStatus())) {
				case APPLY_FAIL:
					// 进件失败
					vUserApplication.setApplyResult(UserApplyEnum.APPLY_FAIL.getCode());
					break;
				case APPLY_SUCCESS:
					// 进件成功
					vUserApplication.setApplyId(userApplyIssueReqDto.getReqApplyId());
					vUserApplication.setApplyResult(UserApplyEnum.APPLY_SUCCESS.getCode());
					break;
				default:
					// 进件处理中（已受理）
					vUserApplication.setApplyResult(UserApplyEnum.APPLY_ACCEPT.getCode());
					break;
			}

			// 更新进件状态
			vUserApplication.setResApplyId(userApplyIssueRespDto.getApplyId());
			vUserApplicationService.updateById(vUserApplication);
			// 组装返回应答
			ApplicationsRes applicationsRes = new ApplicationsRes();
			applicationsRes.setReqApplyId(vUserApplication.getReqApplyId());
			applicationsRes.setApplyId(vUserApplication.getApplyId());
			applicationsRes.setApplyStatus(userApplyIssueRespDto.getApplyStatus());
			applicationsRes.setAcctValidation(vUserApplication.getAcctValidation());
			return ResponseDto.successResp(applicationsRes);

		} else {

			// 进件异常或失败
			VUserApplication vUserApplication = new VUserApplication();
			vUserApplication.setApplyId(userApplyIssueReqDto.getReqApplyId());
			vUserApplication.setApplyResult(UserApplyEnum.APPLY_FAIL.getCode());
			vUserApplicationService.updateById(vUserApplication);
			return ResponseDto.failureResp(responseDto.getCode(), responseDto.getSubMsg());
		}
	}
}
