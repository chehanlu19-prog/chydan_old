package com.sunyard.woopay.credit.dto.resp;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @description:借据还款计划查询
 * @author: ali.lv
 * @create: 2021/11/22 2:11 下午
 **/
@Data
public class PaymentPlanRespDto extends ApiRespContentDto implements Serializable {

	@ApiModelProperty(value="还款计划列表")
	private List<RepayPlanListRespDto> repayPlanList;

}
