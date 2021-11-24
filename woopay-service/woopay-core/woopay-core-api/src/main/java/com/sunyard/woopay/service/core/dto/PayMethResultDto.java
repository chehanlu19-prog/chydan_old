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

    @ApiModelProperty(value = "支付方式列表")
    List<PayMeth> payMethList;

}
