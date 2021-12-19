package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 进件申请
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "进件请求DTO")
public class UserIncomeApplyReqDto implements Serializable,Validate {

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

    @ApiModelProperty(value = "支付方式，10=微信，20=支付宝，40=银联")
    private String payWay;

    @ApiModelProperty(value = "行业类别")
    private String category;

    @ApiModelProperty(value = "客服电话（企业用户必传）")
    private String servicePhone;

    @ApiModelProperty(value = "开通支付方式集合")
    private List<AttachPayInfo> attachPayInfoList;

    @Data
    public static class AttachPayInfo{

        @ApiModelProperty(value = "支付类别")
        private String payType;

        @ApiModelProperty(value = "当使用 JSAPI、小程序时此字段必填")
        private String appID;

        @ApiModelProperty(value = "当开通微信公众号支付时此字段必填,最多可填写5个路径，不同的路径使用英文逗号分隔")
        private String authPath;
    }

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}