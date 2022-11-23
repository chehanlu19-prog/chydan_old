package com.sunyard.woopay.exchange.dto.discount;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:首款营销调整
 * @author: ali.lv
 * @create: 2022/8/25 3:15 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayDiscountResDto {

	/**
	 * 调整列表
	 */
	private List<DiscountRespListDto> discountList;
}
