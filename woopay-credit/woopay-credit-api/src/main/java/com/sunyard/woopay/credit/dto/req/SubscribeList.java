package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:
 * @author: ali.lv
 * @create: 2022/1/10 12:37 下午
 **/
@Data
public class SubscribeList implements ApiReqContentDto {
	/**
	 * 订阅类型
	 */
	@NotNull
	@MaxLength(1)
	@ApiModelProperty(value = "订阅类型")
	private String subscribeType;

	/**
	 * 用户编号
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "用户编号")
	private String customerId;


	@NotNull
	@MaxLength(64)
	private String appId;

	/**
	 * 小程序唯一凭证密钥，即 AppSecret，获取方式同appid
	 */
	@NotNull
	@MaxLength(512)
	@ApiModelProperty(value = "凭证密钥")
	private String secret;

	@NotNull
	@MaxLength(64)
	private String openId;

	/**
	 * 所需下发的订阅模板id
	 */
	@NotNull
	@MaxLength(64)
	@ApiModelProperty(value = "订阅模板id")
	private String templateId;

	/**
	 * 操作类型
	 */
	@NotNull
	@MaxLength(1)
	@ApiModelProperty(value = "操作类型")
	private String operationType;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}
}
