package com.sunyard.woopay.service.calc.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.calc.dto.CalcuFeeReqDto;
import com.sunyard.woopay.service.calc.dto.CalcuFeeRespDto;
import com.sunyard.woopay.service.calc.service.CalculateFeeService;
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
@Slf4j
public class CalculateFeeManage {

	@Autowired
	private CalculateFeeService calculateFeeService;

	public R calculate(CalcuFeeReqDto reqDto) {
		try {
			// 查询对应计费规则
			String rule = "";

			// 根据公式计算
			BigDecimal feeAmount = calculateFeeService.calculate(reqDto.getOrderPayAmt(), rule);
			CalcuFeeRespDto respDto = new CalcuFeeRespDto();
			respDto.setFeeAmt(feeAmount);

			return R.ok(respDto, "计费成功");
		} catch (Exception e) {
			log.error("计费失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}
}
