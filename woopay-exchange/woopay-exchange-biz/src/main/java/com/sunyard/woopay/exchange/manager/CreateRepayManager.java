package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.repay.CreateRepayReq;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryOrderInfoResDto;
import com.kuye.chydan.service.order.dto.resp.repay.CreateOverdueRepayRespDto;
import com.kuye.chydan.service.order.dto.resp.repay.CreateRepayRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.order.repay.CreateOverdueReqDto;
import com.sunyard.woopay.exchange.dto.order.repay.CreateRepayReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description 创建尾单
 * @Author: lvzhen
 * @Date: 2022/8/23 9:12
 */
@Slf4j
@Service
public class CreateRepayManager {


	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	/**
	 * 线上创建订单
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<CreateRepayRespDto> repaymentCreate(NewApiReqDto<CreateRepayReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateRepayReq createRepayReq = new CreateRepayReq();
		createRepayReq.setSourceType(reqDto.getSourceType());
		createRepayReq.setSourceId(reqDto.getSourceId());
		BeanUtils.copyProperties(reqDto.getContent(), createRepayReq);
		log.info("单笔尾款创建入参：[{}]", JSONUtil.toJsonStr(createRepayReq));
		SingleResponse<CreateRepayRespDto> response;
		try {
			response = chydanOrderFeign.createRepay(createRepayReq, SecurityConstants.FROM_IN);
		} catch (Exception e) {
			log.info("单笔尾款创建异常：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (response == null) {
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!response.isSuccess()) {
			log.info("创建订单失败：{}", JSONUtil.toJsonStr(response));
			return NewApiRespDto.fail(NewResponseDto.failureResp(response.getErrCode(), response.getErrMessage()));
		}
		CreateRepayRespDto orderResultData = response.getData();
		//返回成功信息
		return NewApiRespDto.success(NewResponseDto.successResp(orderResultData));
	}


	/**
	 * 线下订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<CreateOverdueRepayRespDto> overdueCreate(NewApiReqDto<CreateOverdueReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateRepayReq createRepayReq = new CreateRepayReq();
		// 组装参数
		createRepayReq.setSourceType(reqDto.getSourceType());
		createRepayReq.setSourceId(reqDto.getSourceId());
		BeanUtils.copyProperties(reqDto.getContent(), createRepayReq);
		createRepayReq.setOrderSource(reqDto.getContent().getBizChannel());
		log.info("逾期尾款单创建订单入参：[{}]", JSONUtil.toJsonStr(createRepayReq));
		SingleResponse<CreateOverdueRepayRespDto> result;
		try {
			result = chydanOrderFeign.createOverdueRepay(createRepayReq, SecurityConstants.FROM_IN);
		} catch (Exception e) {
			log.info("创建订单失败：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (result == null) {
			log.info("创建订单失败：{}");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!result.isSuccess()) {
			log.info("创建订单失败：{}", JSONUtil.toJsonStr(result));
			return NewApiRespDto.fail(NewResponseDto.failureResp(result.getErrCode(), result.getErrMessage()));
		}
		//成功，返回结果
		return NewApiRespDto.success(NewResponseDto.successResp(result.getData()));
	}


}
