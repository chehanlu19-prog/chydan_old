package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import com.sunyard.woopay.api.dto.DiscountListRespDto;
import lombok.Data;

import java.util.List;

/**
 * @ClassName OrderAdjustResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 订单调整响应业务参数
 * @Author: ali.lv
 * @Date: 2022/01/13
 * @Version: V1.0
 */
@Data
public class OrderAdjustResponse extends WoopayResponseContent {

	private List<DiscountListRespDto> discountList;

}
