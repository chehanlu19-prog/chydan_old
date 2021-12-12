package com.sunyard.woopay.service.calc.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.fee.FeeUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
import com.sunyard.woopay.service.calc.dto.CalcuFeeRespDto;
import com.sunyard.woopay.service.calc.enums.CalcFeeError;
import com.sunyard.woopay.service.calc.service.CalcCostRuleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/4 16:51
 */

@Service
@AllArgsConstructor
@Slf4j
public class CalculateFeeManage {

	@Autowired
	private CalcCostRuleService calcCostRuleService;

	public R calculate(CalcuFeeReqDto reqDto) {
//		reqDto.validateParam();

		// 查询对应计费规则
		QueryWrapper<CalcCostRule> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("BLNG_SRC_TYPE", reqDto.getBlingSrcType());
		queryWrapper.eq("BLNG_SRC_ID", reqDto.getBlingSrcId());
		queryWrapper.eq("BLNG_GALLERY_NO", reqDto.getBlngGalleryNo());
		queryWrapper.eq("TYPE", reqDto.getType());
		queryWrapper.eq("DELETED_FLAG", "0");
		CalcCostRule calcCostRule = calcCostRuleService.getOne(queryWrapper);

		if (calcCostRule == null || StringUtils.isEmpty(calcCostRule.getFormula())) {
			return R.failed(CalcFeeError.NO_CALC_RULE.getMsg());
		}

		// 根据公式计算
		BigDecimal payAmt = new BigDecimal(reqDto.getOrderPayAmt());
		BigDecimal feeAmount = FeeUtils.getFeeAmt(calcCostRule.getFormula(), payAmt);

		CalcuFeeRespDto respDto = new CalcuFeeRespDto();
		respDto.setFeeAmt(feeAmount.toPlainString());

		return R.ok(respDto, "计费成功");

	}
}
