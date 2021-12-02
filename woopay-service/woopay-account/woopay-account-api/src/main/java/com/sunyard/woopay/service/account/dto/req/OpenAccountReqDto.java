package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.service.account.dto.data.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 开户申请
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "开户申请请求DTO")
public class OpenAccountReqDto implements Serializable,Validate {

    @ApiModelProperty(value="请求申请编号")
    private String reqApplyId;

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="账户类型：00-企业 01-个体")
    private String acctType;

    @ApiModelProperty(value="开通方式：00-开户 01-绑卡")
    private String openType;

    @ApiModelProperty(value="企业信息")
    private BusinessInfo businessInfo;

    @ApiModelProperty(value="行业类别信息")
    private IndustryCategoryInfo industryCategoryInfo;

    @ApiModelProperty(value="联系人信息")
    private ContactPersonInfo contactPersonInfo;

    @ApiModelProperty(value="法人信息")
    private LegalPersonInfo legalPersonInfo;

    @ApiModelProperty(value="经办人信息")
    private ConsigneePersonInfo consigneePersonInfo;

    @ApiModelProperty(value="绑定银行账户信息")
    private BindBankCardInfo bindBankCardInfo;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}