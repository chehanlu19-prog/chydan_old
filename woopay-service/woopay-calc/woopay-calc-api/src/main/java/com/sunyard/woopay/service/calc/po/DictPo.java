package com.sunyard.woopay.service.calc.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
//作为页面动态的查询字典类的传输对象
public class DictPo {
	private String value;
	private String label;
}
