package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.service.account.dto.data.BusinessInfo;
import com.sunyard.woopay.service.account.dto.data.ContactPersonInfo;
import com.sunyard.woopay.service.account.dto.data.LegalPersonInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 影印件采集
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "影印件采集请求DTO")
public class ImageFileCollectReqDto implements Serializable,Validate {

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="开通账户类型：01-企业 02-个体")
    private String acctType;

    @ApiModelProperty(value="企业信息")
    private BusinessInfo businessInfo;

    @ApiModelProperty(value="法人信息")
    private LegalPersonInfo legalPersonInfo;

    @ApiModelProperty(value="联系人信息")
    private ContactPersonInfo contactPersonInfo;

    @ApiModelProperty(value="基本开户证明")
    private String openProveImageFileCopy;

    @Override
    public void validateParam() {

    }
}