package com.sunyard.woopay.service.core.dto.req;

import cn.hutool.json.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:商户额度授信
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel(value = "商户额度授信")
public class MerchantCreditQuotaReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="资方名称")
	private String funderName;

	@ApiModelProperty(value="支付场景")
	private String payScenes;;

	@ApiModelProperty(value="级别")
	private String level;

	@ApiModelProperty(value="星级")
	private String starLevel;

	@ApiModelProperty(value="拓展信息")
	private JSON extendInfo;
	@Override
	public void validateParam() {
		IntoException.isEmpty("商户编号",merchantId);
//		IntoException.isEmpty("商户名称",merchantName);
		IntoException.isEmpty("资方编号",funderId);
//		IntoException.isEmpty("资方名称",funderName);
	}
}
