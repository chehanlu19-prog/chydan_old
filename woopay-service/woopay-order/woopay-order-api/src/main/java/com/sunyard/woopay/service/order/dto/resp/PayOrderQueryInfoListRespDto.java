package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @ClassName: PayOrderQueryInfoListRespDto
 * @Deescription: TODO
 * @Author: guangw.dang
 * @Date: 2022/1/12 22:33
 * @Version: V1.0
 **/
@Data
@ApiModel(value = "支付订单流水表")
public class PayOrderQueryInfoListRespDto {

	@ApiModelProperty(value="支付订单流水列表")
	private List<PayOrderQueryInfoRespDto> payOrderQueryInfoRespDtoList;
}
