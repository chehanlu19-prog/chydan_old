package com.sunyard.woopay.service.core.dto;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 支付方式结果Dto
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:18
 **/
@Data
@ApiModel(value = "支付方式结果Dto")
public class PayMethResultDto extends ApiRespContentDto implements Serializable {

    @ApiModelProperty(value = "支付方式编号")
    private String payMethId;

    @ApiModelProperty(value = "支付方式名称")
    private String payMethName;

    @ApiModelProperty(value = "子支付方式列表")
    private List<PayMethResultDto> subMethList;

}
