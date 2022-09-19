package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.WaitPayAmountDto;
import com.kuye.chydan.service.order.dto.req.QueryCustWaitRepayMchInfoReq;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.FullPayQueryReqDto;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.QueryByAppReq;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.FullPayQueryRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.OrderInfoListRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryByAppRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.exchange.dto.QueryCustWaitRepayMchInfoReqDto;
import com.sunyard.woopay.exchange.dto.order.query.FullPayResQueryReqDto;
import com.sunyard.woopay.exchange.dto.order.query.PayingQueryOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.QueryByAppReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/8/24 16:37
 */

@Service
@Slf4j
public class PayingQueryManager {

	@Autowired(required = false)
	private ChydanOrderFeign orderFeign;

	/**
	 * 用户订单列表查询
	 *
	 * @param dto
	 * @return
	 */
	public NewApiRespDto<List<OrderInfoListRespDto>> payingQuery(PayingQueryOrderReqDto dto) {

		try {

			//入参转化
			com.kuye.chydan.service.order.dto.req.orderbizinfo.PayingQueryOrderReqDto payingQueryOrderReqDto = BeanUtils.copyProperties(dto, com.kuye.chydan.service.order.dto.req.orderbizinfo.PayingQueryOrderReqDto.class);
			//请求order
			SingleResponse<List<OrderInfoListRespDto>> orderResponse = orderFeign.customerOrderList(payingQueryOrderReqDto, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("用户订单列表查询成功,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
//				if (CollectionUtils.isEmpty( orderResponse.getData())){
//					return NewApiRespDto.fail(QueryResEnum.NO_RES.getCode(), QueryResEnum.NO_RES.getMsg());
//				}
				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("用户订单列表查询失败,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("用户订单列表查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}


	/**
	 * 支付订单查询—小程序
	 *
	 * @param
	 * @return
	 */
	public NewApiRespDto<QueryByAppRespDto> queryOrderByApp(NewApiReqDto<QueryByAppReqDto> apiReqDto) {

		try {
			//入参转化
			QueryByAppReqDto dto = apiReqDto.getContent();
			QueryByAppReq queryByAppReq = BeanUtils.copyProperties(dto, QueryByAppReq.class);
			//请求order
			SingleResponse<QueryByAppRespDto> orderResponse = orderFeign.payQueryByApp(queryByAppReq, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("支付订单查询成功,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
//				if (orderResponse.getData() == null){
//					return NewApiRespDto.fail(QueryResEnum.NO_RES.getCode(), QueryResEnum.NO_RES.getMsg());
//				}
				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("支付订单查询失败,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("用户订单列表查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

	/**
	 * 全额支付结果查询
	 *
	 * @param apiReqDto
	 * @return
	 */
	public NewApiRespDto<FullPayQueryRespDto> fullPayResQuery(NewApiReqDto<FullPayResQueryReqDto> apiReqDto) {
		try {
			//入参转化
			FullPayResQueryReqDto dto = apiReqDto.getContent();
			FullPayQueryReqDto fullPayQueryReqDto = BeanUtils.copyProperties(dto, FullPayQueryReqDto.class);
			//请求order
			SingleResponse<FullPayQueryRespDto> orderResponse = orderFeign.fullPayQueryRes(fullPayQueryReqDto, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("全额支付结果查询,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
//				if (orderResponse.getData() == null){
//					return NewApiRespDto.fail(QueryResEnum.NO_RES.getCode(), QueryResEnum.NO_RES.getMsg());
//				}
				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("全额支付结果查询,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("全额支付结果查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

	public NewApiRespDto<WaitPayAmountDto> getWaitPayAmount(QueryCustWaitRepayMchInfoReqDto reqDto){

		try {
			SingleResponse<WaitPayAmountDto> response=orderFeign.getWaitPayAmount(QueryCustWaitRepayMchInfoReq.build(reqDto.getUserId()),SecurityConstants.FROM_IN);
			if (response.isSuccess()) {
				//成功
				log.info("获取待还款总金额，最近一次待还款金额,响应结果:{}", JSON.toJSONString(response.getData()));
				return NewApiRespDto.success(NewResponseDto.successResp(response.getData()));
			} else {
				//失败
				log.info("获取待还款总金额，最近一次待还款金额,响应结果:{}", JSON.toJSONString(response));
				return NewApiRespDto.fail(response.getErrCode(), response.getErrMessage());
			}
		} catch (Exception e) {
			log.error("获取待还款总金额，最近一次待还款金额,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}
	}

}

