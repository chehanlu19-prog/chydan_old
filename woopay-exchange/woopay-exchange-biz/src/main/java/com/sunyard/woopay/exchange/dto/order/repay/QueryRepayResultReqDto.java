package com.sunyard.woopay.exchange.dto.order.repay;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * @author ：ali.lv
 * @date ：Created in 2022/8/30
 * @description：还款结果查询（支持合并还款）
 * @modified By：
 * @version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryRepayResultReqDto implements ApiReqContentDto {

    /**
     * 外部订单号
     */
    @NonNull
    private String repayOrderId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}

}
