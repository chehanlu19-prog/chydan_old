package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:前端查询累计看板信息DTO
 * @Auther: ali.lv
 * @create: 2022/05/09
 */
@Data
@ApiModel(value = "前端查询累计看板信息DTO")
public class CusumQueryRespDto {

	@ApiModelProperty("总条数")
	private long num;

	@ApiModelProperty("数据列表")
	private List<CusumQueryRespPo> list;
}