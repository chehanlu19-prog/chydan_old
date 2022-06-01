package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.data.po.PlatFundOperateLogPo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:前端查询资金操作记录(平台)DTO
 * @Auther: ali.lv
 * @create: 2022/05/09
 */
@Data
@ApiModel(value = "前端查询资金操作记录(平台)DTO")
public class PlatFundOperateLogRespDto {

	@ApiModelProperty("总条数")
	private long total;

	@ApiModelProperty("当前页面")
	private long current;

	@ApiModelProperty("条数")
	private long size;

	@ApiModelProperty("数据列表")
	private List<PlatFundOperateLogPo> list;
}