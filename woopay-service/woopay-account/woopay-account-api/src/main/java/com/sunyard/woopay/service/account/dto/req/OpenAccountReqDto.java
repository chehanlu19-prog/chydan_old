package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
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

    @NotNull
    @ApiModelProperty(value="请求申请编号")
    private String reqApplyId;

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

    /**
     * 企业开户域
     */
    @ApiModelProperty(value="企业信息")
    private CorporationInfo corporationInfo;

    @ApiModelProperty(value="营业执照信息")
    private BusinessInfo businessInfo;

    @ApiModelProperty(value="经办人信息")
    private ConsigneePersonInfo consigneePersonInfo;

    @ApiModelProperty(value="法人信息")
    private LegalPersonInfo legalPersonInfo;

    /*@ApiModelProperty(value="控股人信息")
    private ControlerPersonInfo controlerPersonInfo;*/

    /**
     *个体户开户域
     */
    @ApiModelProperty(value="经营者信息")
    private OperatorInfo operatorInfo;

    @ApiModelProperty(value="个体工商信息")
    private RetailerInfo retailerInfo;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}