package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
@ApiModel(value = "扩展参数")
public class Extra {

    /**
     * 商品信息
     */
    @ApiModelProperty(value = "商品信息")
    private List<ProductInfo> productInfos;

}
