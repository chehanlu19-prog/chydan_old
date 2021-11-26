package com.sunyard.woopay.common.core.dto;

import com.sunyard.woopay.common.core.constant.enums.SignTypeEnum;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description Api 统一请求基类
 * @Author : diao.w
 * @Date : 2021/1/19 11:10
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "API统一请求数据格式")
public class ApiReqDto<T extends ApiReqContentDto> implements Validate, Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 版本号
     */
    @ApiModelProperty(value = "版本号", example = "0.1", required = true)
    private String version;

    /**
     * 签名方式
     */
    @ApiModelProperty(value = "签名方式", example = "RSA, MD5,TOKEN", required = true)
    private String signType;

    /**
     * 签名串
     */
    @ApiModelProperty(value = "签名串")
    private String sign;

    /**
     * 请求日期
     */
    @ApiModelProperty(value = "请求日期", example = "yyyyMMdd", required = true)
    private String reqDate;

    /**
     * 请求时间
     */
    @ApiModelProperty(value = "请求时间", example = "HHmmss", required = true)
    private String reqTime;


    /**
     * 源类型
     */
    @ApiModelProperty(value = "请求源类型", example = "M-商户,P-平台,C-前端", required = true)
    private String sourceType;

    /**
     *
     */
    @ApiModelProperty(value = "请求源编号", example = "M-商户,P-平台")
    private String sourceId;

    /**
     * 交易码
     */
    @ApiModelProperty(value = "交易码", required = true)
    private String transCode;

    /**
     * 报文体
     */
    @ApiModelProperty(hidden = true)
    private T content;

    /**
     * 报文体密文
     */
    @ApiModelProperty(value = "报文体密文", required = true)
    private String bizContent;

    @Override
    public void validateParam() {
        // 版本号不能为空
        if (StringUtils.isEmpty(this.version)) {
            throw new ParamValidateMissException(ApiError.LACK_VERSION);
        }
        // 签名类型不能为空
        if (StringUtils.isEmpty(this.signType)) {
            throw new ParamValidateMissException(ApiError.LACK_SIGN_TYPE);
        }
        // 签名类型是否非法

        // 签名
        if (StringUtils.isEmpty(this.sign)) {
            throw new ParamValidateMissException(ApiError.LACK_SIGN);
        }
        if (StringUtils.isEmpty(this.reqDate)) {
            throw new ParamValidateMissException(ApiError.LACK_REQ_DATE);
        }
        if (StringUtils.isEmpty(this.reqTime)) {
            throw new ParamValidateMissException(ApiError.LACK_REQ_TIME);
        }
        if (StringUtils.isEmpty(this.sourceType)) {
            throw new ParamValidateMissException(ApiError.SOURCE_TYPE);
        }
        if (StringUtils.isEmpty(this.transCode)) {
            throw new ParamValidateMissException(ApiError.LACK_SIGN_TRANS_CODE);
        }

        //合法性校验
        if (!DateUtils.isValidDate(this.reqDate, DateUtils.FORMAT_YYYYMMDD)) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_DATE);
        }
        if (!DateUtils.isValidDate(this.reqTime, DateUtils.STYLE_HHMMSS_24)) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_TIME);
        }

        if (SignTypeEnum.get(this.signType) == null) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_SIGN_TYPE);
        }
        if (!SignTypeEnum.RSA2.getCode().equals(this.signType)) {
            throw new ParamValidateIllegalException(ApiError.SIGNTYPE_ERROR);
        }


    }


}
