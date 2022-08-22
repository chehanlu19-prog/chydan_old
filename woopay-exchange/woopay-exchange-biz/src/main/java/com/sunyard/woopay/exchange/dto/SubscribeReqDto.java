package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @description:订阅通知
 * @author: ali.lv
 * @create: 2022/1/7 2:55 下午
 **/
@Data
@ApiModel(value = "订阅通知请求业务参数")
public class SubscribeReqDto implements ApiReqContentDto {

	@NotNull
	private List<SubscribeList> subscribeList;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}
}
