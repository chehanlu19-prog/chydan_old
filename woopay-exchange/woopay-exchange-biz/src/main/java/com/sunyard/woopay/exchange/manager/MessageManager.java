package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.AsyncReqDto;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.MessageStatusReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author taoye
 * @version 1.0
 * @desc 短信平台通知拆蛋⽅短信通知结果
 * @date 2022/7/14 15:00
 */
@Slf4j
@Service
public class MessageManager {

	@Autowired(required = false)
	private ChydanMessageNotifyFeign messageNotifyFeign;

	/**
	 * 短信平台通知拆蛋⽅短信通知结果
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto messageStatusNotify(MessageStatusReqDto reqDto) {

		reqDto.validateParam();

		AsyncReqDto dto = new AsyncReqDto();
		BeanUtils.copyProperties(reqDto, dto);
		dto.setLogRecvNo(reqDto.getTaskNo());
		Rresult res;
		try {
			res = messageNotifyFeign.asyncNotifyRes(dto, SecurityConstants.FROM_IN);
		} catch (Exception e) {
			log.error("短信平台通知结果异常:{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg()));
		}

		if (res == null) {
			log.warn("短信平台通知结果,task_no:{},消息中心异常", reqDto.getTaskNo());
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg()));
		} else if (res.isFail()) {
			log.warn("短信平台通知结果,task_no:{},消息中心返回失败", reqDto.getTaskNo());
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.BIZSYSID_STATUS_ERROR.getCode(), BizDealError.BIZSYSID_STATUS_ERROR.getMsg()));
		} else {
			log.info("短信平台通知结果,task_no:{},消息中心返回成功", reqDto.getTaskNo());
			return NewApiRespDto.ok(NewResponseDto.successResp("通知成功"));
		}

	}
}
