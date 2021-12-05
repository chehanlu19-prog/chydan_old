package com.sunyard.woopay.service.calc.service;

import com.baomidou.mybatisplus.extension.service.IService;

public interface CalculateFeeService {

	String calculate(String orderPayAmt,String rule);
}
