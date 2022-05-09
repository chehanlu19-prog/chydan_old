package com.sunyard.woopay.data.po;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Description: 累计看板查询dto
 * @Auther: ali.lv
 * @create: 2022/03/29
 */
@Data
@ApiModel("累计看板查询")
public class CusumQueryReqDto implements BaseReqContentDto {

	@ApiModelProperty("累计日期")
	private Date cusumDate;

	@Override
	public void validateParam() {

	}
}
