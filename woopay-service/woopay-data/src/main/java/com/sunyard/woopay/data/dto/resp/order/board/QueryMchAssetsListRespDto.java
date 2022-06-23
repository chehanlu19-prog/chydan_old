package com.sunyard.woopay.data.dto.resp.order.board;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:商户资产看板
 * @author: ali.lv
 * @create: 2022/5/7 9:28 下午
 **/
@Data
@ApiModel(value = "商户资产看板")
public class QueryMchAssetsListRespDto {
	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	private String merchantId;

	/**
	 * 商户名称
	 */
	@ApiModelProperty(value="商户名称")
	private String merchantName;

	/**
	 * 商户主体名称
	 */
	@ApiModelProperty(value="商户主体名称")
	private String merchantMainName;

	/**
	 * 商户授信额度
	 */
	@ApiModelProperty(value="商户授信额度")
	private BigDecimal merchantDefaultQuota;

	/**
	 * 商户额度有效期
	 */
	@ApiModelProperty(value="商户额度有效期")
	private String merchantInvalidTime;

	/**
	 * 商户可用额度
	 */
	@ApiModelProperty(value="商户可用额度")
	private BigDecimal merchantUsableQuota;

	/**
	 * 商户逾期AR回购未偿还金额
	 */
	@ApiModelProperty(value="商户逾期AR回购未偿还金额")
	private BigDecimal mchOvdOrderAmt;

	/**
	 * 商户AR回购未偿率
	 */
	@ApiModelProperty(value="商户AR回购未偿率")
	private String buybackOutstandingRate;

	/**
	 * 商户信息日期
	 */
	@ApiModelProperty(value="商户信息日期")
	private LocalDateTime mchDetailDate;
}
