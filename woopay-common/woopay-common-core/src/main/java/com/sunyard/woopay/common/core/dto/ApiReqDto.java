package com.sunyard.woopay.common.core.dto;

import com.sunyard.woopay.common.core.annotation.SignField;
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
    @SignField
    @ApiModelProperty(value = "版本号", example = "0.1", required = true)
    private String version;

    /**
     * 签名方式
     */
    @SignField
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
    @SignField
    @ApiModelProperty(value = "请求日期", example = "yyyyMMdd", required = true)
    private String reqDate;

    /**
     * 请求时间
     */
    @SignField
    @ApiModelProperty(value = "请求时间", example = "HHmmss", required = true)
    private String reqTime;


    /**
     * 源类型
     */
    @SignField
    @ApiModelProperty(value = "请求源类型", example = "M-商户,P-平台,C-前端,F-资方", required = true)
    private String sourceType;

    /**
     *
     */
    @SignField
    @ApiModelProperty(value = "请求源编号", example = "M-商户,P-平台")
    private String sourceId;

    /**
     * 交易码
     */
    @SignField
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
    @SignField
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
        // 签名类型是否非法 TODO 修改为字典判断  增加测试生产环境参数配置
        if (!(StringUtils.equalsIgnoreCase(this.signType, "RSA") ||
                StringUtils.equalsIgnoreCase(this.signType, "MD5") ||
                StringUtils.equalsIgnoreCase(this.signType, "TOKEN") ||
                StringUtils.equalsIgnoreCase(this.signType, "NA"))) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_SIGN_TYPE);
        }
        // RSA/MD5必须有签名 TODO 修改为字典判断
        if ((StringUtils.equalsIgnoreCase(this.signType, "RSA") ||
                StringUtils.equalsIgnoreCase(this.signType, "MD5")) &&
                StringUtils.isEmpty(this.sign)) {
            throw new ParamValidateMissException(ApiError.LACK_SIGN);
        }
        if (StringUtils.isEmpty(this.reqDate)) {
            throw new ParamValidateMissException(ApiError.LACK_REQ_DATE);
        }
        if (StringUtils.isEmpty(this.reqTime)) {
            throw new ParamValidateMissException(ApiError.LACK_REQ_TIME);
        }
        // 请求源类型必输
        if (StringUtils.isEmpty(this.sourceType)) {
            throw new ParamValidateMissException(ApiError.SOURCE_TYPE);
        }
        // 请求源类型必须合法 TODO 修改为字典判断
        if (!(StringUtils.equalsIgnoreCase(this.sourceType, "M") ||
                StringUtils.equalsIgnoreCase(this.sourceType, "P") ||
				StringUtils.equalsIgnoreCase(this.sourceType, "F"))) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_SOURCETYPE);
        }
        // 交易码必输 TODO 增加交易码合法性判断
        if (StringUtils.isEmpty(this.transCode)) {
            throw new ParamValidateMissException(ApiError.LACK_SIGN_TRANS_CODE);
        }
        // 合法性校验
        if (!DateUtils.isValidDate(this.reqDate, DateUtils.FORMAT_YYYYMMDD)) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_DATE);
        }
        if (!DateUtils.isValidDate(this.reqTime, DateUtils.STYLE_HHMMSS_24)) {
            throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_TIME);
        }
        if (StringUtils.isEmpty(this.bizContent)) {
            throw new ParamValidateMissException(ApiError.LACK_BIZ_CONTENT);
        }
    }
}
