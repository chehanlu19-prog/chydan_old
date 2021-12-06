package com.sunyard.woopay.service.order.dto.req;

import cn.hutool.json.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:退款结果通知请求参数
 * @author: ali.lv
 * @create: 2021/11/30 7:29 下午
 **/
@Data
public class RefundResultNotifyReqDto {

	@ApiModelProperty("外部退款订单号")
	private String outRfndOrdId;

	@ApiModelProperty("平台退款订单号")
	private String rfndOrdId;

	@ApiModelProperty("来源")
	private String source;//01-接口 02-商户内管

	@ApiModelProperty("操作者编号")
	private String operatorId;

	@ApiModelProperty("操作者名称")
	private String operatorName;

	@ApiModelProperty("退款原因")
	private String reason;

	@ApiModelProperty("退款订单创建时间")
	private String createdTime;

	@ApiModelProperty("申请退款金额")
	private String applyAmt;

	@ApiModelProperty("已完成退款金额")
	private String refundedAmt;

	@ApiModelProperty("订单状态")
	private String orderStatus;//00-已受理 01-退款中 02-已退款 03-部分退款

	@ApiModelProperty("退款明细信息")
	private List<JSON> rfndDetailList;
}
