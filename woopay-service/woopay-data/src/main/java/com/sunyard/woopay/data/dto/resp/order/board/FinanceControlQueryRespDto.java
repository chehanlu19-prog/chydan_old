package com.sunyard.woopay.data.dto.resp.order.board;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @description:金融监控看板返回参数
 * @author: ali.lv
 * @create: 2022/5/7 9:20 下午
 **/
@Data
@ApiModel(value = "金融监控看板")
@Builder
public class FinanceControlQueryRespDto {


	@ApiModelProperty(value = "总条数")
	private long total;

	private long size;
	private long current;

	/**
	 * 资方名称
	 */
	@ApiModelProperty(value = "数据")
	private List<FinanceControlQueryListRespDto> list;


}
