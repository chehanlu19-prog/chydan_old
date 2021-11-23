package com.sunyard.woopay.credit.dto.req;

import cn.hutool.json.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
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

	@ApiModelProperty(value="会员号")
	private String vipId;

	@ApiModelProperty(value="渠道编号")
	private String channelId;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="通道编号")
	private String galleryId;

	@ApiModelProperty(value="证件类型")
	private String idCard;

	@ApiModelProperty(value="证件号码")
	private String idNo;

	@ApiModelProperty(value="手机号码")
	private String phoneNumber;

	@ApiModelProperty(value="人脸识别信息")
	private JSON faceInfo;

	@ApiModelProperty(value="支付订单号")
	private String payOrderId;

	@ApiModelProperty(value="订单金额")
	private String orderAmout;

	@ApiModelProperty(value="其他信息")
	private String otherInfo;

	@Override
	public void validateParam() {

	}
}
