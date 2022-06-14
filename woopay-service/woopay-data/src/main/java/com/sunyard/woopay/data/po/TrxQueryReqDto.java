package com.sunyard.woopay.data.po;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Description: 交易看板查询dto
 * @Auther: ali.lv
 * @create: 2022/03/29
 */
@Data
@ApiModel("交易看板查询")
public class TrxQueryReqDto implements BaseReqContentDto {

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "交易开始日期")
	private LocalDate trxStartDate;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "交易结束日期")
	private LocalDate trxEndDate;

	@Override
	public void validateParam() {

	}
}
