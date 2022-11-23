package com.sunyard.woopay.exchange.dto;

import lombok.Data;

import java.util.List;

/**
 * @author taoye
 * @description
 * @date 2022-11-16 17:39
 */
@Data
public class QueryMchDisRespDto {

	List<QueryMchDiscountRespDto> mchDiscountDtoList;
}
