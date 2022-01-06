package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 绑卡确认
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "绑卡确认请求DTO")
public class BindBankCardConfirmReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

	@ApiModelProperty(value="所属源名称")
	private String blngSrcName;

    @NotNull
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @NotNull
    @ApiModelProperty(value="账户类型：00-企业 01-个体户")
    private String acctType;

    @ApiModelProperty(value="短信验证码")
    private String smsCode;

    @ApiModelProperty(value="打款验证金额")
    private String verifyAmount;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}