package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:客户还款
 * @author: ali.lv
 * @create: 2021/12/9 5:51 下午
 **/
@Data
@ApiModel(value = "客户还款")
public class CustRepaymentNotify implements ApiReqContentDto {
	@ApiModelProperty("客户id")
	private String customerId;

	@ApiModelProperty("还款总金额")
	private String repayTotalAmt;

	@ApiModelProperty("交易时间")
	private String transTime;

	@ApiModelProperty("还款计划列表")
	private List<RepayPlanListDto> repayPlanList;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Override
	public void validateParam() {

	}
}
