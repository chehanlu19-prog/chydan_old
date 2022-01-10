package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.sendFunder.FunderRequestContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:客户还款通知
 * @author: ali.lv
 * @create: 2021/12/9 4:36 下午
 **/
@Data
public class RepaymentNotify implements FunderRequestContent<ResultRespDto> {

	@ApiModelProperty("客户id")
	private String customerId;

	@ApiModelProperty("还款总金额")
	private String repayTotalAmt;

	@ApiModelProperty("交易时间")
	private String transTime;

	@ApiModelProperty("还款计划列表")
	private List<RepaymentPlanListDto> repayPlanList;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Override
	public String getTxnCode() {
		return "4005";
	}

	@Override
	public String getUrl() {
		return "/funder/customer/repayment/notify";
	}

	@Override
	public Class<ResultRespDto> getResponseClass() {
		return null;
	}
}
