package com.sunyard.woopay.data.po;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @Description: 累计看板查询dto
 * @Auther: ali.lv
 * @create: 2022/03/29
 */
@Data
@ApiModel("累计看板查询")
public class CusumQueryReqDto implements BaseReqContentDto {

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "累计开始日期")
	private LocalDate cusumStartDate;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "累计结束日期")
	private LocalDate cusumEndDate;

	@Override
	public void validateParam() {

	}
}
