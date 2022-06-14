package com.sunyard.woopay.service.order.dto.req.order.borad;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @version 1.0
 * @Description 商户明细看板
 * @Author: lvzhen
 * @Date: 2022/5/9 11:27
 */

@Data
@ApiModel
public class QueryDataBoardMchDetailReqDto implements BaseReqContentDto {

	private String merchantId;
	private String merchantName;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate mchDetailStartDate;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate mchDetailEndDate;

	@Override
	public void validateParam() {

	}
}
