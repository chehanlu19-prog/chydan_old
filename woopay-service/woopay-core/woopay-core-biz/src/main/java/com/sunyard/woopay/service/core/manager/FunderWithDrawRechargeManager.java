package com.sunyard.woopay.service.core.manager;

import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.core.service.CrCustomerOperateLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/7/27 13:37
 */
@Service
@Slf4j
public class FunderWithDrawRechargeManager {

	@Autowired
	private FunderManager funderInter;

	@Autowired
	private CrCustomerOperateLogService customerOperateLogService;

//	@Autowired
//	@Qualifier("snowflakeSequence")
//	private Sequence sequence;

	/**
	 * 充值/提现结果通知
	 *
	 * @param reqDto
	 * @return
	 */
//	public R<ResultRespDto> withdrawrechargeNotify(WithdrawrechargeNotifyDto reqDto) {
//		WithdrawrechargeNotifyReqDto notifyReqDto = new WithdrawrechargeNotifyReqDto();
//		BeanUtils.copyProperties(reqDto, notifyReqDto);
//		FunderInterDto funderInterDto = new FunderInterDto();
//		funderInterDto.setWithdrawrechargeNotifyReqDto(notifyReqDto);
//		ResultRespDto respDto = funderInter.funderInter(funderInterDto);
//		// 记录日志
//		CrCustomerOperateLog customerOperateLog = new CrCustomerOperateLog();
//		customerOperateLog.setOperateId(sequence.nextNo());
//		customerOperateLog.setCustomerId("0");
//		customerOperateLog.setOrderId(reqDto.getOrderId());
//		customerOperateLog.setInvokeDrctn(InvokeTypeEnum.CHYDAN_TO_FUSHEN.getCode());
//		customerOperateLog.setInvokeType(InvokeTypeEnum.QUERY_WITHDRAW.getCode());
//		String invokeStatus = "01";
//		if (respDto != null && "S".equalsIgnoreCase(respDto.getResult())) {
//			invokeStatus = "00";
//		}
//		customerOperateLog.setInvokeStatus(invokeStatus);
//		customerOperateLog.setReqInfo(JSONUtil.toJsonStr(reqDto));
//		customerOperateLog.setRespInfo(JSONUtil.toJsonStr(respDto));
//		customerOperateLogService.save(customerOperateLog);
//		return R.ok(respDto);
//	}

}
