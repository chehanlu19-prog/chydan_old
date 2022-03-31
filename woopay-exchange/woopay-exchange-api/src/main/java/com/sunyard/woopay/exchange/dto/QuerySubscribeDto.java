package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.credit.dto.req.SubscribeList;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:订阅通知查询
 * @author: ali.lv
 * @create: 2022/1/7 2:55 下午
 **/
@Data
@ApiModel(value = "订阅通知查询请求业务参数")
public class QuerySubscribeDto implements ApiReqContentDto {

	/**
	 * 用户ID
	 */
	@NotNull
	@ApiModelProperty(value="用户ID")
	private String customerId;

	/**
	 * 微信appid
	 */
	@NotNull
	@ApiModelProperty(value="微信appid")
	private String appId;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}
}
