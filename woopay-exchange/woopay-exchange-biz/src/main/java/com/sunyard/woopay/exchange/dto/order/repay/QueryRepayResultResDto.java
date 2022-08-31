package com.sunyard.woopay.exchange.dto.order.repay;

import com.sunyard.woopay.exchange.dto.order.query.DiscountInfo;
import lombok.Data;

import java.util.List;

/**
 * @author ：ali.lv
 * @date ：Created in 2022/8/29
 * @description：还款结果查询（支持合并还款）响应参数
 * @modified By：
 * @version: 1.0
 */
@Data
public class QueryRepayResultResDto{

    /**
     * 还款结果信息
	 */
    private List<RepayResultInfoResDto> repayResultInfo;

	/**
	 * 还款金额
	 */
	private String repaymentAmount;

	/**
	 * 营销调整信息
	 */
	private List<DiscountInfo> discountInfo;
}
