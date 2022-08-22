package com.sunyard.woopay.service.core.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class StoreExcelSuccVo {

	@ExcelProperty("导入总笔数")
	private String  titleNum;

	@ExcelProperty("导入成功笔数")
	private String  succNum;

	@ExcelProperty("导入失败笔数")
	private String  faillNum;
}
