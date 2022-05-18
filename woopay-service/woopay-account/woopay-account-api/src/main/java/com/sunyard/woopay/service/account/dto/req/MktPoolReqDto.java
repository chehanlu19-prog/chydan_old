package com.sunyard.woopay.service.account.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author ：hwx
 * @date ：Created in 2022/4/27 17:06
 * @description：营销池资金申请/释放/追加请求dto
 * @modified By：
 * @version: 1.0
 */
@Data
public class MktPoolReqDto {

    @ApiModelProperty(value="机构号")
    private String organId;

    @ApiModelProperty(value="机构类型")
    private String organType;

    @ApiModelProperty(value="营销池id")
    private String mktId;

    @ApiModelProperty(value="通道id")
    private String galleryId;


    @ApiModelProperty(value="营销池操作类型 1=申请 2=追加 3=释放")
    private String mktType;

    @ApiModelProperty(value="申请额度")
    private BigDecimal applyAmount;

    @ApiModelProperty(value="追加额度")
    private BigDecimal appendAmount;

    @ApiModelProperty(value="释放额度")
    private BigDecimal releaseAmount;
}
