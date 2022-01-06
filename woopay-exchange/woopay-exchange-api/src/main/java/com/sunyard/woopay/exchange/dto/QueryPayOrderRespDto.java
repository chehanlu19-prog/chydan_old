package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 支付订单查询
 * @Author : zyf
 * @Date : 2021/11/23 17:32
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单查询响应业务参数")
public class QueryPayOrderRespDto extends ApiRespContentDto {

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value="平台订单号")
	private String orderId;

	/**
	 * 业务渠道
	 */
	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	/**
	 * 支付类型
	 */
	@ApiModelProperty(value="支付类型")
	private String bizType;

	/**
	 * 业务场景
	 */
	@ApiModelProperty(value="业务场景")
	private String bizScenes;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

	/**
	 * ip及其他设备信息
	 */
	@ApiModelProperty(value="ip及其他设备信息")
	private DevcInfo devcInfo;

	/**
	 * 返回地址
	 */
	@ApiModelProperty(value="返回地址")
	private String returnUrl;

	/**
	 * 中断地址
	 */
	@ApiModelProperty(value="中断地址")
	private String quitUrl;

	/**
	 * 通知地址
	 */
	@ApiModelProperty(value="通知地址")
	private String notifyUrl;

	/**
	 * 客户信息
	 */
	@ApiModelProperty(value="客户信息")
	private CustomerInfoDto customerInfoDto;

	/**
	 * 订单信息
	 */
	@ApiModelProperty(value="订单信息")
	private QueryPayOrderRespOrderInfoDto orderInfoDto;

	/**
	 * 商品信息
	 */
	@ApiModelProperty(value="商品信息")
	private List<GoodInfo> goodInfoList;

	/**
	 * 商户备用字段
	 */
	@ApiModelProperty(value="商户备用字段")
	private MerchantRemarkDto merchantRemark;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;

	/**
	 * 订单创建时间
	 */
	@ApiModelProperty(value="订单创建时间")
	private String createdTime;
	/**
	 * 订单支付时间
	 */
	@ApiModelProperty(value = "订单支付时间")
	private String orderPayTime;
	/**
	 * 借据号
	 */
	@ApiModelProperty(value="借据号")
	private String iouId;

	/**
	 * 场景信息
	 */
	@ApiModelProperty(value="场景信息")
	private ScenesInfoDto scenesInfoDto;

	/**
	 * 分期信息
	 */
	@ApiModelProperty(value="分期信息")
	private List<StageInfoDto> stageInfoDtos;


}
