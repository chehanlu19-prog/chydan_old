package com.sunyard.woopay.service.calc.service.Impl;

import com.sunyard.woopay.service.calc.service.CalculateFeeService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CalculateFeeServiceImpl implements CalculateFeeService {

	@Override
	public String calculate(String orderPayAmt,String rule) {
		BigDecimal amount = new BigDecimal(orderPayAmt);
		BigDecimal feeAmount = amount.multiply(new BigDecimal(0.006));
		return feeAmount.toPlainString();
	}
}
