package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.QueryMchDisReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.exchange.dto.QueryMchDisRespDto;
import com.sunyard.woopay.exchange.dto.QueryMchDiscountReqDto;
import com.sunyard.woopay.exchange.dto.QueryMchDiscountRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * @author taoye
 * @description
 * @date 2022-11-16 17:45
 */
@Slf4j
@Service
public class QueryMchDiscManager {

	@Autowired(required = false)
	private ChydanOrderFeign woopayOrderFeign;

	/**
	 * 查询商户优惠信息
	 *
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto<QueryMchDisRespDto> mchDiscountQuery(ApiReqDto<QueryMchDiscountReqDto> reqDto) {

		try {
			reqDto.validateParam();
			QueryMchDiscountReqDto reqDtoContent = reqDto.getContent();
			if (reqDtoContent != null) {
				QueryMchDisReqDto queryMchDisReqDto = BeanUtils.copyProperties(reqDtoContent, QueryMchDisReqDto.class);
				//R<List<OrderLogPay>> r = woopayOrderFeign.queryMchDiscount(queryMchDisReqDto,  SecurityConstants.FROM_IN);

				SingleResponse<List<com.kuye.chydan.service.order.dto.resp.QueryMchDisRespDto>> r =
						woopayOrderFeign.queryMchDiscount(queryMchDisReqDto, SecurityConstants.FROM_IN);
				if (r != null) {

					if (CollectionUtils.isNotEmpty(r.getData())) {
						//成功

						List<QueryMchDiscountRespDto> respDtoList = new ArrayList<>(r.getData().size());

						QueryMchDiscountRespDto respDto = null;
						List<com.kuye.chydan.service.order.dto.resp.QueryMchDisRespDto> data = r.getData();
						for (com.kuye.chydan.service.order.dto.resp.QueryMchDisRespDto dto : data) {
							respDto = new QueryMchDiscountRespDto();
							BeanUtils.copyProperties(dto, respDto);
							respDto.setMchOrderAmt(StringUtils.isNotEmpty(dto.getMerchantOrderAmt()) ?  dto.getMerchantOrderAmt() : "");
							respDto.setMchMktAmt(StringUtils.isNotEmpty(dto.getMerchantDiscountAmt()) ? dto.getMerchantDiscountAmt() : "" );
							respDto.setOrderId(dto.getOrderId());

							respDtoList.add(respDto);
						}


						QueryMchDisRespDto queryMchDisRespDto = new QueryMchDisRespDto();
						queryMchDisRespDto.setMchDiscountDtoList(respDtoList);
						log.info("查询用户使用商家优惠响应成功:{}", JSON.toJSONString(queryMchDisRespDto));
						return ApiRespDto.success(ResponseDto.successResp(queryMchDisRespDto));
					}else {
						log.info("查询用户使用商家优惠响应成功,查询结果为空");
						QueryMchDisRespDto queryMchDisRespDto = new QueryMchDisRespDto();
						queryMchDisRespDto.setMchDiscountDtoList(new ArrayList<>(0));
						return ApiRespDto.success(ResponseDto.successResp(queryMchDisRespDto));
					}

				}

			}
			return ApiRespDto.fail(ApiRespCode.DEAL_BIZ_ERROR.getCode(), ApiRespCode.DEAL_BIZ_ERROR.getMsg());
		} catch (Exception e) {
			log.error("查询用户使用商家优惠响应异常:{}", e.getMessage());
			return ApiRespDto.fail(ApiRespCode.FAIL.getCode(), ApiRespCode.FAIL.getMsg());
		}


	}
}
