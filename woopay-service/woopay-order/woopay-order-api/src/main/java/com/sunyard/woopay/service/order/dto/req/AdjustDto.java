package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 订单调整 dto
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class AdjustDto implements BaseReqContentDto {

	@ApiModelProperty("调整流水源")
	private String adjustSource;

	@ApiModelProperty("调整流水号")
	private String adjustMktId;

	@ApiModelProperty("调整流水调整值")
	private String adjustMktAmt;

	@ApiModelProperty("调整金额")
	private BigDecimal adjustAmt;

	@ApiModelProperty("调整方向")
	private String adjustDrctn;

	@ApiModelProperty("出账账簿号")
	private String outAcctNo;

	@Override
	public void validateParam() {
		OrderException.isEmpty("调整流水源",adjustSource);
		OrderException.isEmpty("调整流水号",adjustMktId);
		OrderException.isEmpty("调整流水调整值",adjustMktAmt);
		OrderException.isEmpty("调整方向",adjustDrctn);
		OrderException.isEmpty("出账账簿号",outAcctNo);
	}
}
