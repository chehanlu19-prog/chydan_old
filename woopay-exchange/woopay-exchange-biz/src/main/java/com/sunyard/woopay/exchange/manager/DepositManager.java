package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.common.ResultRespDto;
import com.kuye.chydan.service.order.dto.req.deposit.CancelNotifyReqDto;
import com.kuye.chydan.service.order.dto.req.deposit.DepositNotifyReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.exchange.dto.DepositAmtChgInfo;
import com.sunyard.woopay.exchange.dto.DepositAmtInfo;
import com.sunyard.woopay.exchange.dto.DepositCancelNotifyReqDto;
import com.sunyard.woopay.exchange.dto.DepositFunderNotifyReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author taoye
 * @description
 * @date 2022-09-27 15:05
 */
@Slf4j
@Service
public class DepositManager {

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;

	public ApiRespDto depositChange(ApiReqDto<DepositFunderNotifyReqDto> reqDto) {
		try {
			//入参转化
			//请求订单服务的入参
			DepositNotifyReqDto reqOrderDto = new DepositNotifyReqDto();
			reqOrderDto.setFunderId(reqDto.getSourceId());
			//资方通知的参数
			DepositFunderNotifyReqDto funderReq = reqDto.getContent();
			if (funderReq != null) {
				reqOrderDto.setNoticeType(funderReq.getNoticeType());
				reqOrderDto.setOrderId(funderReq.getOrderId());
				reqOrderDto.setRepayPlanList(funderReq.getRepayPlanList());
				reqOrderDto.setChangedTime(funderReq.getChangedTime());
				reqOrderDto.setContent(funderReq.getContent());
				DepositAmtChgInfo funderAmtChgInfo = funderReq.getDepositAmtChgInfo();
				if (funderAmtChgInfo != null) {
					DepositNotifyReqDto.DepositAmtChgInfo reqOrderAmtChgInfo = new DepositNotifyReqDto.DepositAmtChgInfo();
					BeanUtils.copyProperties(funderAmtChgInfo, reqOrderAmtChgInfo);
					reqOrderAmtChgInfo.setChangeFrozenAmt(funderAmtChgInfo.getChangeFrozenAmt());
					reqOrderAmtChgInfo.setChangeUsableAmt(funderAmtChgInfo.getChangeUsableAmt());
					reqOrderAmtChgInfo.setDepositRatio(funderAmtChgInfo.getDepositRatio());
					reqOrderDto.setDepositAmtChgInfo(reqOrderAmtChgInfo);
				}
				DepositAmtInfo funderAmtInfo = funderReq.getDepositAmtInfo();
				if (funderAmtInfo != null) {
					DepositNotifyReqDto.DepositAmtInfo reqOrderAmtInfo = new DepositNotifyReqDto.DepositAmtInfo();
					reqOrderAmtInfo.setFrozenAmt(funderAmtInfo.getFrozenAmt());
					reqOrderAmtInfo.setUsableAmt(funderAmtInfo.getUsableAmt());
					reqOrderDto.setDepositAmtInfo(reqOrderAmtInfo);
				}
			}

			log.info("资方保证金通知,入参转化的结果:{}", JSON.toJSONString(reqOrderDto));
			SingleResponse<com.kuye.chydan.service.order.dto.common.ResultRespDto> response = orderFeign.depositChangeNotify(reqOrderDto, SecurityConstants.FROM_IN);
			log.info("资方保证金通知,响应结果:{}", JSON.toJSONString(response));
			if (response != null) {
				if (response.isSuccess()) {
					//成功
					ResultRespDto respDto = new ResultRespDto();
					respDto.setResult("S");
					respDto.setResultMsg("通知成功");
					return ApiRespDto.success().build(respDto);
				} else {
					//失败
					log.error("资方保证金通知,响应失败:{}", JSON.toJSONString(response));
					// TODO: 2022/9/28 这里要加个邮件预警
					ResultRespDto respDto = new ResultRespDto();
					respDto.setResult(response.getErrCode());
					respDto.setResultMsg(response.getErrMessage());
					return ApiRespDto.success().build(respDto);
				}
			} else {
				//服务调用异常
				log.error("资方保证金通知,响应为空");
				ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
				objectApiRespDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
				objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
				// TODO: 2022/9/28 这里要加个邮件预警
				return objectApiRespDto;
			}
		} catch (Exception e) {
			log.error("资方保证金通知异常,{}", e.getMessage());
			ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
			objectApiRespDto.setCode(RespCode.UNKNOWN_EXCEPTION.getCode());
			objectApiRespDto.setMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
			objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
			// TODO: 2022/9/28 这里要加个邮件预警
			return objectApiRespDto;
		}

	}

	public ApiRespDto depositCancelNotify(ApiReqDto<DepositCancelNotifyReqDto> reqDto) {

		try {

			//入参转换
			CancelNotifyReqDto reqOrderDto = new CancelNotifyReqDto();

			if (reqDto != null) {
				reqOrderDto.setFunderId(reqDto.getSourceId());
				if (reqDto.getContent() != null) {
					DepositCancelNotifyReqDto funderNotifyDto = reqDto.getContent();
					reqOrderDto.setOrderId(funderNotifyDto.getOrderId());
					reqOrderDto.setCustomerId(funderNotifyDto.getCustomerId());
					reqOrderDto.setRefundAmt(funderNotifyDto.getRefundAmt());
					reqOrderDto.setRepayPlanList(funderNotifyDto.getRepayPlanList());
					reqOrderDto.setChangedTime(funderNotifyDto.getChangedTime());
					reqOrderDto.setContent(funderNotifyDto.getContent());
					reqOrderDto.setReserved(funderNotifyDto.getReserved());
				}

			}
			log.info("资金方撤销放款通知,转化为请求的入参:{}", JSON.toJSONString(reqOrderDto));

			//请求order
			SingleResponse<ResultRespDto> r = orderFeign.depositCancelNotify(reqOrderDto, SecurityConstants.FROM_IN);
			log.info("");
			if (r != null) {
				if (r.isSuccess()) {
					//成功
					return ApiRespDto.success().build(r.getData());
				} else {
					//失败
					return ApiRespDto.success().build(r.getData());
				}
			} else {
				//请求order异常
				ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
				objectApiRespDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
				objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
				objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
				// TODO: 2022/9/28 这里要加个邮件预警
				return objectApiRespDto;
			}

		} catch (Exception e) {
			log.error("资金方撤销放款通知,异常:{}", e.getMessage());
			ApiRespDto<Object> objectApiRespDto = new ApiRespDto<>();
			objectApiRespDto.setCode(RespCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setMsg(RespCode.UNKNOWN_ERROR.getMsg());
			objectApiRespDto.setSubCode(ResultCode.UNKNOWN_ERROR.getCode());
			objectApiRespDto.setSubMsg(ResultCode.UNKNOWN_ERROR.getMsg());
			// TODO: 2022/9/28 这里要加个邮件预警
			return objectApiRespDto;
		}

	}
}
