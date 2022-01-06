package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:
 * @Auther: li.xiang
 * @creae: 2021/11/29
 */
@Data
@ApiModel
public class OrderInfoDto implements BaseReqContentDto {

	@ApiModelProperty("订单标题")
	private String subject;

	@ApiModelProperty("商户号")
	private String merchantId;

	@ApiModelProperty("商户名称")
	private String merchantName;

	/**
	 * 资方编号
	 */
	private String funderId;

	/**
	 * 资方名称
	 */
	private String funderName;

	/**
	 * 通道编号
	 */
	private String galleryId;

	@ApiModelProperty("订单总金额")
	private BigDecimal orderSumAmt;

	@ApiModelProperty("订单应付金额")
	private BigDecimal orderPayAmt;

	@ApiModelProperty("订单实付金额")
	private BigDecimal payAmt;

	@ApiModelProperty("商户收款账簿号")
	private String inAcctNo;

	@ApiModelProperty("禁用分期标识")
	private String disableStg;

	/**
	 * 分期信息
	 */
	private String stageInfo;

	@Override
	public void validateParam() {
		OrderException.isEmpty("订单标题",subject);
		OrderException.isEmpty("商户号",merchantId);
		OrderException.isEmpty("商户名称",merchantName);
		OrderException.isEmpty("禁用分期标识",disableStg);
		if(this.orderSumAmt.compareTo(new BigDecimal(0))<=0){
			throw OrderException.ORDER_SUN_AMT_ILLEGAL;
		}
		if(this.orderPayAmt.compareTo(new BigDecimal(0))<=0){
			throw OrderException.ORDER_PAY_AMT_ILLEGAL;
		}
	}
}
