package com.sunyard.woopay.service.order.dto.req.order.borad;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/9 11:27
 */

@Data
@ApiModel
public class QueryDataBoardFinanceReqDto implements BaseReqContentDto {

	private String funderId;
	private String funderName;
	private String financeControlDate;

	@Override
	public void validateParam() {

	}
}
