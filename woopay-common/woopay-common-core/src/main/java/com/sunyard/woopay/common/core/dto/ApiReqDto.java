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
	@ApiModelProperty(value = "版本号", example = "1.0", required = true)
	private String version;

	/**
	 * 签名方式
	 */
	@ApiModelProperty(value = "签名方式", example = "RSA2", required = true)
	private String signType;

	/**
	 * 签名串
	 */
	@ApiModelProperty(value = "签名串", example = "", required = true)
	private String sign;

	/**
	 * 请求日期
	 */
	@ApiModelProperty(value = "请求日期", example = "", required = true)
	private String reqDate;

	/**
	 * 请求时间
	 */
	@ApiModelProperty(value = "请求时间", example = "", required = true)
	private String reqTime;

	/**
	 * 业务系统
	 */
	@ApiModelProperty(value = "业务系统", example = "", required = true)
	private String bizSysId;

	/**
	 * 交易码
	 */
	@ApiModelProperty(value = "交易码", example = "", required = true)
	private String transCode;

	/**
	 * 报文体
	 */
	@ApiModelProperty(value = "报文体", example = "", required = true)
	private T bizContent;

	@Override
	public void validateParam() {
		//非空校验
		if (StringUtils.isEmpty(this.version)) {
			throw new ParamValidateMissException(ApiError.LACK_VERSION);
		}
		if (StringUtils.isEmpty(this.signType)) {
			throw new ParamValidateMissException(ApiError.LACK_SIGN_TYPE);
		}
		if (StringUtils.isEmpty(this.sign)) {
			throw new ParamValidateMissException(ApiError.LACK_SIGN);
		}
		if (StringUtils.isEmpty(this.reqDate)) {
			throw new ParamValidateMissException(ApiError.LACK_REQ_DATE);
		}
		if (StringUtils.isEmpty(this.reqTime)) {
			throw new ParamValidateMissException(ApiError.LACK_REQ_TIME);
		}
		if (StringUtils.isEmpty(this.bizSysId)) {
			throw new ParamValidateMissException(ApiError.BIZ_SYS_ID);
		}
		if (StringUtils.isEmpty(this.transCode)) {
			throw new ParamValidateMissException(ApiError.LACK_SIGN_TRANS_CODE);
		}
		if (this.bizContent == null) {
			throw new ParamValidateMissException(ApiError.LACK_BIZ_CONTENT);
		}

		//合法性校验
		if (!DateUtils.isValidDate(this.reqDate, DateUtils.FORMAT_YYYYMMDD)) {
			throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_DATE);
		}
		if (!DateUtils.isValidDate(this.reqTime, DateUtils.STYLE_HHMMSS_24)) {
			throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_TIME);
		}
//		String reqDateTime = this.reqDate+this.reqTime;
//		//请求时间不能小于当前时间前10分钟,不能大于当前时间
//		if(DateUtils.dateToStamp(reqDateTime)< Calendar.getInstance().getTimeInMillis()-10L*60*1000 || DateUtils.dateToStamp(reqDateTime)>Calendar.getInstance().getTimeInMillis()+5L*60*1000) {
//			throw new ParamValidateIllegalException(ApiError.ILLEGAL_REQ_DATE_TIME);
//		}


        //字段长度校验
		if (StringUtils.getByteLength(this.bizSysId) > 32 ) {
			throw new ParamValidateIllegalException(ApiError.ILLEGAL_BIZ_SYS_ID);
		}
		if(SignTypeEnum.get(this.signType) == null){
			throw new ParamValidateIllegalException(ApiError.ILLEGAL_SIGN_TYPE);
		}
		if(!SignTypeEnum.RSA2.getCode().equals(this.signType)){
			throw new ParamValidateIllegalException(ApiError.SIGNTYPE_ERROR);
		}





	}


}
