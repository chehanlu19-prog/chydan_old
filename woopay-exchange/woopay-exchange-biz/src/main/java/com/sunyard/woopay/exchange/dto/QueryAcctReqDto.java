package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 电子账簿查询
 * @Author : zyf
 * @Date : 2021/11/25 14:08
 * @Version : 1.0
 */
@Data
@ApiModel(value = "电子账簿查询请求业务参数")
public class QueryAcctReqDto implements ApiReqContentDto {

	/**
	 * 所属源类型
	 */
	@ApiModelProperty(value="所属源类型")
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	@ApiModelProperty(value="所属源编号")
	private String blngSrcId;

	/**
	 * 账簿类型
	 */
	@ApiModelProperty(value="账簿类型")
	private String type;

	/**
	 * 账簿号
	 */
	@ApiModelProperty(value="账簿号")
	private String acctNo;



	@Override
	public void validateParam() {
		//必输性校验
		//所属源类型
		if(StringUtils.isEmpty(blngSrcTp)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_TP_NO_ERROR);
		}
		//所属源编号
		if( StringUtils.isEmpty(blngSrcId)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_ID_NO_ERROR);
		}

	}

}
