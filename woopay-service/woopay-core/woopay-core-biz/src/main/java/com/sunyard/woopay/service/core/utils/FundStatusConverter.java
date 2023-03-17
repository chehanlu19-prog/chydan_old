package com.sunyard.woopay.service.core.utils;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.sunyard.woopay.service.core.enums.FundStatusEnum;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;

/**
 * @author ：hwx
 * @date ：Created in 2023/2/6 15:08
 * @description：
 * @modified By：
 * @version:
 */
public class FundStatusConverter implements Converter<String> {

    @Override
    public Class supportJavaTypeKey() {
        return Integer.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public String convertToJavaData(CellData cellData, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return null;
    }

    @Override
    public CellData convertToExcelData(String key, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return new CellData(FundStatusEnum.getValue(key));
    }
}
