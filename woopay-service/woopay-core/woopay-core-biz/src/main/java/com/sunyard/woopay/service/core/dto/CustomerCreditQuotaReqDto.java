package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.service.core.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:客户额度授信
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel(value = "客户额度授信")
public class CustomerCreditQuotaReqDto implements ApiReqContentDto{

	@ApiModelProperty(value="客户编号")
	private String customerId;

	@ApiModelProperty(value="客户姓名")
	private String customerName;

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="省份")
	private String province;

	@ApiModelProperty(value="城市")
	private String city;

	@ApiModelProperty(value="会员号")
	private String vipId;

	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	@ApiModelProperty(value="支付场景")
	private String payScenes;

	@ApiModelProperty(value="证件类型")
	private String idType;

	@ApiModelProperty(value="证件号码")
	private String idNo;

	@ApiModelProperty(value="手机号码")
	private String phoneNumber;

	@ApiModelProperty(value="地址")
	private String addr;

	@ApiModelProperty(value="星级")
	private String starLevel;

	@ApiModelProperty(value="订单号")
	private String orderId;

	@ApiModelProperty(value="订单金额")
	private String orderAmout;

	/*@ApiModelProperty(value="授信金额")
	private String creditAmount;

	@ApiModelProperty(value="贷款金额")
	private String loanAmount;

	@ApiModelProperty(value="登陆时间")
	private String loginTime;*/

	@ApiModelProperty("币种")
	private String currency;

	@ApiModelProperty(value="ip及设备信息")
	private String otherInfo;

	@Override
	public void validateParam() {
		IntoException.isEmpty("客户编号",customerId);
		IntoException.isEmpty("客户姓名",customerName);
		IntoException.isEmpty("证件号码",idNo);
		IntoException.isEmpty("手机号码",phoneNumber);
	}
}
