package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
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
	private String userId;

	/**
	 * 商户号
	 */
	@ApiModelProperty(value ="商户号")
	private String merchantId;

	/**
	 * 查询类型
	 */
	@ApiModelProperty(value="查询类型")
	private String queryType;

	/**
	 * 当前页数
	 */
	@ApiModelProperty(value="当前页数")
	private int pageNo;

	/**
	 * 查询笔数
	 */
	@ApiModelProperty(value="查询笔数")
	private int pageSize;

	@Override
	public void validateParam() {
		//必输性校验
		//用户id
		if(StringUtils.isEmpty(userId)){
			throw new ParamValidateMissException(ParamValidateError.USER_ID_NO_ERROR);
		}
		//查询类型
		if( StringUtils.isEmpty(queryType)){
			throw new ParamValidateMissException(ParamValidateError.QUERY_TYPE_NO_ERROR);
		}else{
			if(!"0".equals(queryType) && !"1".equals(queryType) && !"4".equals(queryType) && !"5".equals(queryType)
			&& !"7".equals(queryType) && !"8".equals(queryType)){
				throw new ParamValidateMissException(ParamValidateError.QUERY_TYPE_NO_EXIST);
			}
		}
		if(pageNo<0){
			throw new ParamValidateMissException(ParamValidateError.PAGE_NO_ILL);
		}
		//查询笔数
		if(pageSize<0){
			throw new ParamValidateMissException(ParamValidateError.PAGE_SIZE_ILL);
		}
	}

}
