package com.sunyard.woopay.exchange.dto.discount;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:尾款营销调整
 * @author: ali.lv
 * @create: 2022/8/25 3:15 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepayDiscountReq implements ApiReqContentDto {

	/**
	 * 订单编号
	 */
	@NotNull
	private String repayOrderId;

	/**
	 * 调整列表
	 */
	private List<DiscountDto> discountList;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
