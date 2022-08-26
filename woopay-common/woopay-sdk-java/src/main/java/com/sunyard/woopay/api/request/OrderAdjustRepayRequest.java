package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.dto.DiscountListDto;
import com.sunyard.woopay.api.response.OrderAdjustResponse;
import lombok.Data;

import java.util.List;

/**
 * @ClassName OrderAdjustPayRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 订单调整请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: zyf
 * @Date: 2022/01/13
 * @Version: V1.0
 */
@Data
public class OrderAdjustRepayRequest implements WoopayRequestContent<OrderAdjustResponse> {

	/**
	 * 订单编号
	 */
	private String orderId;

	/**
	 * 调整列表
	 */
	private List<DiscountListDto> adjustList;


    @Override
    public void validateParam() {

    }

    @Override
    public String getTxnCode() {
        return "2103";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/repayment/adjust";
    }

    @Override
    public Class<OrderAdjustResponse> getResponseClass() {
        return OrderAdjustResponse.class;
    }
}
