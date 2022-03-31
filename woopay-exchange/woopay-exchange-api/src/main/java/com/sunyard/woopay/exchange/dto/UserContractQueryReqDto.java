package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 用户合同查询
 * @Author : taoye
 * @Date : 2022/03/31 09:52
 * @Version : 1.0
 * 请求报文体
 */

@Data
@ApiModel(value = "用户合同查询")
public class UserContractQueryReqDto implements ApiReqContentDto {

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private String custormerId;

	/**
	 * 当前页数
	 */
	@ApiModelProperty(value = "当前页数")
	private String pageNo;

	/**
	 * 每页条数
	 */
	@ApiModelProperty(value = "每页条数")
	private String pageSize;


	@Override
	public void validateParam() {

		//必输性校验
		ParamValidateUtils.validate(this);

	}
}
