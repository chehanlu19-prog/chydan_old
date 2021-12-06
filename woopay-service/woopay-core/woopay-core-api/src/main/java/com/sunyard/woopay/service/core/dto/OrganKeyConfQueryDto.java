package com.sunyard.woopay.service.core.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description 查询密钥信息
 * @createTime 2021/12/4 10:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrganKeyConfQueryDto {

    /**
     * 机构类型
     */
    @ApiModelProperty(value = "机构类型", required = true)
    private String organType;

    /**
     * 机构编号
     */
    @ApiModelProperty(value = "机构编号", required = true)
    private String organId;

    /**
     * 签名类型
     */
    @ApiModelProperty(value = "签名类型", required = true)
    private String signType;
}
