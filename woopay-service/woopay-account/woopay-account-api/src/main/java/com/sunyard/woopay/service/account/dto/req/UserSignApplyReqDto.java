package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.service.account.dto.data.ConsigneePersonInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户签约申请
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "签约申请请求DTO")
public class UserSignApplyReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @NotNull
    @ApiModelProperty(value="所属源名称")
    private String blngSrcName;

    @NotNull
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @NotNull
    @ApiModelProperty(value="账户类型：00-企业 01-个体")
    private String acctType;

    @NotNull
    @ApiModelProperty(value="协议模板号")
    private String protocolNumber;

    @ApiModelProperty(value = "协议签署人类型,10-企业法人,20-经办人,30-个体工商户自身")
    private String protocolSignerType;

    @ApiModelProperty(value = "协议签署人手机号")
    private String protocolSignPhoneNumber;

    /*@ApiModelProperty(value = "立即签约,10-是,20-否")
    private String immediatelySign;*/

    @ApiModelProperty(value="经办人信息")
    private ConsigneePersonInfo consigneePersonInfo;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}