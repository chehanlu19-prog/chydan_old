package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 场景信息
 * @Author : zyf
 * @Date : 2021/11/22 10:51:00
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "场景信息")
public class ScenesInfoDto {

    /**
     * 门店编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "门店编号")
    private String storeId;

    /**
     * 门店名称
     */
    @NotNull
    @MaxLength(256)
    @ApiModelProperty(value = "门店名称")
    private String storeName;
}
