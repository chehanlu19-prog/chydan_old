package com.sunyard.woopay.service.calc.service;

import java.math.BigDecimal;

public interface CalculateFeeService {

	BigDecimal calculate(BigDecimal orderPayAmt, String rule);
}
