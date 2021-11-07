package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 合并支付订单
 * @Author : daoq.c
 * @Date : 2021/2/1 10:20
 * @Version : 1.0
 */
@Data
@ApiModel(value = "合单支付响应业务参数")
public class MergeOrderRespDto extends ApiRespContentDto {

    /**
     * 请求订单号
     */
	@ApiModelProperty(value="请求订单号")
    private String reqOrdId;

    /**
     * 支付订单号
     */
	@ApiModelProperty(value="支付订单号")
    private String payOrdId;

    /**
     * 收银台链接
     */
	@ApiModelProperty(value="收银台链接")
    private String cashierUrl;
}
