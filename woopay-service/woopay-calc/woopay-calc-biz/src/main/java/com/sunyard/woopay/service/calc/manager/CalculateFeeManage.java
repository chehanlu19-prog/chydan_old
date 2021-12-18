package com.sunyard.woopay.service.calc.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.fee.FeeUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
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

	public R<String> calculate(CalcuFeeReqDto reqDto) {
		// 参数校验
		if (reqDto == null || StringUtils.isEmpty(reqDto.getType())) {
			return R.failed(CalcFeeError.MISSING_TYPE.getMsg());
		}
		if (reqDto == null || StringUtils.isEmpty(reqDto.getBlingSrcId())) {
			return R.failed(CalcFeeError.MISSING_BLNG_SRC_ID.getMsg());
		}
		if (reqDto == null || StringUtils.isEmpty(reqDto.getOrderPayAmt())) {
			return R.failed(CalcFeeError.MISSING_ORDER_PAY_AMT.getMsg());
		}

		BigDecimal feeAmount = null;
		CalcCostRule calcCostRule = null;
		QueryWrapper<CalcCostRule> queryWrapper = new QueryWrapper<>();

		// 根据计费类型选择不同计费规则
		if ("01".equals(reqDto.getType())) {
			queryWrapper.eq("BLNG_SRC_TYPE", "02");
			queryWrapper.eq("BLNG_SRC_ID", reqDto.getBlingSrcId());
			queryWrapper.eq("TYPE", reqDto.getType());
			queryWrapper.eq("STATUS", "00");
			queryWrapper.eq("DELETED_FLAG", "0");
			calcCostRule = calcCostRuleService.getOne(queryWrapper);

			if (calcCostRule == null || StringUtils.isEmpty(calcCostRule.getFormula())) {
				log.info("商户 {} 计费规则未配置，使用平台默认计费规则", reqDto.getBlingSrcId());
				queryWrapper.clear();
				queryWrapper.eq("BLNG_SRC_TYPE", "01");
				queryWrapper.eq("TYPE", "01");
				queryWrapper.eq("STATUS", "00");
				queryWrapper.eq("DELETED_FLAG", "0");
				calcCostRule = calcCostRuleService.getOne(queryWrapper);
			}

		} else if ("02".equals(reqDto.getType())) {
			queryWrapper.eq("BLNG_SRC_TYPE", "01");
			queryWrapper.eq("TYPE", "02");
			queryWrapper.eq("STATUS", "00");
			queryWrapper.eq("DELETED_FLAG", "0");
			calcCostRule = calcCostRuleService.getOne(queryWrapper);
		} else if ("03".equals(reqDto.getType())) {
			queryWrapper.eq("BLNG_SRC_TYPE", "01");
			queryWrapper.eq("TYPE", "03");
			queryWrapper.eq("STATUS", "00");
			queryWrapper.eq("DELETED_FLAG", "0");
			calcCostRule = calcCostRuleService.getOne(queryWrapper);
		} else {
			return R.failed(CalcFeeError.NO_CALC_TYPE.getMsg());
		}

		if (calcCostRule == null || StringUtils.isEmpty(calcCostRule.getFormula())) {
			return R.failed(CalcFeeError.NO_CALC_RULE.getMsg());
		}

		// 根据公式计算费用
		BigDecimal payAmt = new BigDecimal(reqDto.getOrderPayAmt());
		feeAmount = FeeUtils.getFeeAmt(calcCostRule.getFormula(), payAmt);
		log.info("商户 {} 计费成功，计费金额 {}", reqDto.getBlingSrcId(), feeAmount.toPlainString());
		return R.ok(feeAmount.toPlainString(), "计费成功");

	}
}
