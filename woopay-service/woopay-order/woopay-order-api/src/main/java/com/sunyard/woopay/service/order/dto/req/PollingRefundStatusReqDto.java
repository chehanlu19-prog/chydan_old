package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:轮询退款备付金账户
 * @author: ali.lv
 * @create: 2021/12/2 1:44 下午
 **/
@Slf4j
@Data
@ApiModel(value = "轮询退款备付金账户")
public class PollingRefundStatusReqDto implements BaseReqContentDto {


	@Override
	public void validateParam() {

	}
}
