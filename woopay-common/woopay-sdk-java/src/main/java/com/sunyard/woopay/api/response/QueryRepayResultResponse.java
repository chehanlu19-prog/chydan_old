package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import com.sunyard.woopay.api.dto.RepayResultInfo;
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
public class QueryRepayResultResponse  extends WoopayResponseContent {

	/**
	 * 还款结果信息
	 */
    private List<RepayResultInfo> repayResultInfo;

	/**
	 * 还款金额
	 */
	private String repaymentAmount;
}
