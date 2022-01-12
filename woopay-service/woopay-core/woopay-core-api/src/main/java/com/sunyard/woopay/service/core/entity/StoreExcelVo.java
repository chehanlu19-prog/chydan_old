/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.service.core.entity;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

import static org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND;

/**
 * 门店信息表excel导入实体
 *
 * @author pigx code generator
 * @date 2022-01-10 14:37:29
 */
@Data
@EqualsAndHashCode
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(40)
@HeadRowHeight(40)
@ColumnWidth(25)
public class StoreExcelVo  {


//    private String id;

    /**
     * 机构编号
     */
	@ExcelProperty("机构编号")
	@NotBlank(message = "机构编号")
	@ExcelIgnore
	private String organId;

    /**
     * 部门编号
     */
    @ApiModelProperty(value="部门编号")
	@NotBlank(message = "部门编号不能为空")
	@ExcelProperty("部门编号")
    private String deptId;

    /**
     * 门店编号
     */
    @ApiModelProperty(value="门店编号")
	@NotBlank(message = "门店编号不能为空")
	@ExcelProperty("门店编号")
    private String storeId;

    /**
     * 门店名称
     */
    @ApiModelProperty(value="门店名称")
	@NotBlank(message = "门店名称不能为空")
	@ExcelProperty("门店名称")
    private String storeName;

    /**
     * 门店地址
     */
    @ApiModelProperty(value="门店地址")
	@ExcelProperty("门店地址")
    private String storeAddr;

    /**
     * 门店电话
     */
    @ApiModelProperty(value="门店电话")
	@ExcelProperty("门店电话")
    private String storePhone;

    /**
     * 门店联系人
     */
    @ApiModelProperty(value="门店联系人")
	@NotBlank(message = "门店联系人不能为空")
	@ExcelProperty("门店联系人")
    private String contactPerson;

    /**
     * 门店联系人手机号
     */
    @ApiModelProperty(value="门店联系人手机号")
	@NotBlank(message = "门店联系人手机号不能为空")
	@ExcelProperty("门店联系人手机号")
    private String contactPersonPhone;

    /**
     * 状态：00-正常 01-关闭
     */
    @ApiModelProperty(value="状态：00-正常 01-关闭")
	@ExcelIgnore
    private String status;

    /**
     * 删除标记：0 正常 1 删除
     */
    @ApiModelProperty(value="删除标记：0 正常 1 删除")
	@ExcelIgnore
    private String deletedFlag;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
	@ExcelIgnore
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
	@ExcelIgnore
    private LocalDateTime updatedTime;

}
