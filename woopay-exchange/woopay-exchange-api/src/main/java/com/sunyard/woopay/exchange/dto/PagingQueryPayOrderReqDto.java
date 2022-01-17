package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.IsInteger;
import com.sunyard.woopay.common.core.annotation.NotContainSpecialChar;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 支付订单分页查询
 * @Author : zyf
 * @Date : 2021/12/01 16:41
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单分页查询请求业务参数")
public class PagingQueryPayOrderReqDto implements ApiReqContentDto {

	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id")
	@NotNull
	@NotContainSpecialChar
	private String userId;

	/**
	 * 商户号
	 */
	@ApiModelProperty(value ="商户号")
	@NotNull
	@NotContainSpecialChar
	private String merchantId;

	/**
	 * 查询类型
	 */
	@ApiModelProperty(value="查询类型")
	@NotNull
	@RangeValues({"0","1","4","7","8"})
	@NotContainSpecialChar
	private String queryType;

	/**
	 * 当前页数
	 */
	@ApiModelProperty(value="当前页数")
	@NotNull
	@IsInteger
	private int pageNo;

	/**
	 * 查询笔数
	 */
	@ApiModelProperty(value="查询笔数")
	@NotNull
	@IsInteger
	private int pageSize;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}

}
