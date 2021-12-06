package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:用户订单列表查询dto
 * @Auther: li.xiang
 * @create: 2021/12/1
 */
@Data
@ApiModel
public class QueryReqDto implements BaseReqContentDto {

	@ApiModelProperty(value ="客户号")
	private String customerId;

	@ApiModelProperty(value ="商户号")
	private String merchantId;

	@ApiModelProperty(value ="查询类型")
	private String queryType;

	@ApiModelProperty(value ="当前页数")
	private int pageNo;

	@ApiModelProperty(value ="查询笔数")
	private int pageSize;

	@Override
	public void validateParam() {
		OrderException.isEmpty("客户号",customerId);
		OrderException.isEmpty("查询类型",queryType);
/*		if(String.valueOf(pageNo).equals("")){
			throw OrderException.PAGE_NO_ILLEGAL;
		}
		if(String.valueOf(pageSize).equals("")){
			throw OrderException.PAGE_SIZE_ILLEGAL;
		}*/
	}
}
