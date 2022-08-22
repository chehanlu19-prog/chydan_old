package com.sunyard.woopay.exchange.dto.order.query;

import com.sunyard.woopay.common.core.annotation.IsInteger;
import com.sunyard.woopay.common.core.annotation.NotContainSpecialChar;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 用户订单列表查询
 * @date 2022/8/18 11:25
 */
@Data
public class PayingQueryOrderReqDto implements ApiReqContentDto {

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
	@NotContainSpecialChar
	private String merchantId;

	/**
	 * 查询类型
	 */
	@ApiModelProperty(value="查询类型")
	@NotNull
	private String queryType;

	/**
	 * 当前页数
	 */
	@ApiModelProperty(value="当前页数")
	@IsInteger
	private int pageNo;

	/**
	 * 查询笔数
	 */
	@ApiModelProperty(value="查询笔数")
	@IsInteger
	private int pageSize;

	@Override
	public void validateParam() {
		//必输性校验
		ParamValidateUtils.validate(this);
	}

}
