package com.sunyard.woopay.data.dto.resp.order.board;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @description:商户交易明细看板
 * @author: ali.lv
 * @create: 2022/5/7 9:25 下午
 **/
@Data
@ApiModel(value = "商户交易明细看板")
@Builder
public class QueryMchDetailRespDto {

	@ApiModelProperty(value = "总条数")
	private long total;

	private long size;
	private long current;

	@ApiModelProperty(value = "数据")
	private List<QueryMchDetailListRespDto> list;
}
