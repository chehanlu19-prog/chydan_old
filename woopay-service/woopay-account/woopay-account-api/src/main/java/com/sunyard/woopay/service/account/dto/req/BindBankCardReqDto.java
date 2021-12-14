package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.service.account.dto.data.BindBankCardInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 绑定银行卡
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "绑定银行卡请求DTO")
public class BindBankCardReqDto implements Serializable,Validate {

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="所属源名称")
    private String blngSrcName;

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="账户类型：00-企业，01-个体户")
    private String acctType;

    /*@ApiModelProperty(value="操作标识，10=绑卡，20=解绑，30=升级")
    private String operationFlag;*/

    @ApiModelProperty(value="绑定银行账户信息")
    private BindBankCardInfo bindBankCardInfo;

    @ApiModelProperty(value="证件类型，0=身份证")
    private String credentialType;

    @ApiModelProperty(value="证件号码")
    private String credentialNumber;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}