package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author daoq.c
 * @description 签约入网申请
 * @date 2021/12/12 16:11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "签约入网申请")
public class SignApplyInfoDto {

	@NotNull
    @ApiModelProperty(value = "机构编号", required = true)
    private String organId;

    @NotNull
    @ApiModelProperty(value="协议模板号")
    private String protocolNumber;

    @NotNull
    @ApiModelProperty(value = "协议签署人类型,10-企业法人,20-经办人,30-个体工商户自身")
    private String protocolSignerType;

    @NotNull
    @ApiModelProperty(value = "协议签署人手机号")
    private String protocolSignPhoneNumber;

    /*@NotNull
    @ApiModelProperty(value = "立即签约,10-是,20-否")
    private String immediatelySign;*/

    /*@ApiModelProperty(value="经办人信息")
    private ConsigneePersonInfo consigneePersonInfo;*/
}
