package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:前端查询逾期明细看板信息DTO
 * @Auther: ali.lv
 * @create: 2022/05/09
 */
@Data
@ApiModel(value = "前端查询逾期明细看板信息DTO")
public class OverdueDetailRespDto {

	@ApiModelProperty("总条数")
	private long total;

	@ApiModelProperty("当前页面")
	private long current;

	@ApiModelProperty("条数")
	private long size;

	@ApiModelProperty("数据列表")
	private List<OverdueDetailQueryRespDto> list;
}