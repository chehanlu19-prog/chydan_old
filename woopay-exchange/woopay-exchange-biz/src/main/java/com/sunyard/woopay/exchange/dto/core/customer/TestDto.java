package com.sunyard.woopay.exchange.dto.core.customer;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description 登录时间
 * @Author: lvzhen
 * @Date: 2022/6/13 13:52
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "测试加签")
public class TestDto {

	private String data;

	private String sign;

}
