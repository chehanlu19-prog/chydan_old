package com.sunyard.woopay.service.calc.service.Impl;

import com.sunyard.woopay.service.calc.service.CalculateFeeService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CalculateFeeServiceImpl implements CalculateFeeService {

	@Override
	public BigDecimal calculate(BigDecimal orderPayAmt,String rule) {
		BigDecimal feeAmount = orderPayAmt.multiply(new BigDecimal(0.006));
		return feeAmount.setScale(2,BigDecimal.ROUND_HALF_UP);
	}
}
