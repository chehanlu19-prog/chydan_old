package com.sunyard.woopay.data.po;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Description: 交易看板查询dto
 * @Auther: ali.lv
 * @create: 2022/03/29
 */
@Data
@ApiModel("交易看板查询")
public class TrxQueryReqDto implements BaseReqContentDto {

	@ApiModelProperty("交易日期")
	private Date trxDate;

	@Override
	public void validateParam() {

	}
}
