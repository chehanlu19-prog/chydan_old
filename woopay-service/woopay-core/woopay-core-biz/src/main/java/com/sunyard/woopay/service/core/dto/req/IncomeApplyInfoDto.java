package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author daoq.c
 * @description 商户进件申请
 * @date 2021/12/12 16:11
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商户进件申请")
public class IncomeApplyInfoDto {

	@NotNull
    @ApiModelProperty(value = "机构编号", required = true)
    private String organId;

    /*@ApiModelProperty(value = "支付方式，10=微信，20=支付宝，40=银联")
    private String payWay;*/

    @ApiModelProperty(value = "行业类别")
    private String category;

    @ApiModelProperty(value = "客服电话（企业用户必传）")
    private String servicePhone;

    /*@ApiModelProperty(value = "支付类别")
    private String payType;

    @ApiModelProperty(value = "当使用 JSAPI、小程序时此字段必填")
    private String appId;

    @ApiModelProperty(value = "当开通微信公众号支付时此字段必填,最多可填写5个路径，不同的路径使用英文逗号分隔")
    private String authPath;*/
}
