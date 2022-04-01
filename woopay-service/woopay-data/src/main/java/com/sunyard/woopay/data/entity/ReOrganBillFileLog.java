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

package com.sunyard.woopay.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 机构对账单文件表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Data
@TableName("re_organ_bill_file_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "机构对账单文件表")
public class ReOrganBillFileLog extends Model<ReOrganBillFileLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @ApiModelProperty(value="主键")
    private String billId;

    /**
     * 机构号
     */
    @ApiModelProperty(value="机构号")
    private String organId;

    /**
     * 机构类型
     */
    @ApiModelProperty(value="机构类型")
    private String organType;

    /**
     * 文件类型
     */
    @ApiModelProperty(value="文件类型")
    private String fileType;

    /**
     * 账单日期
     */
    @ApiModelProperty(value="账单日期")
    private String billDate;

    /**
     * 生成日期
     */
    @ApiModelProperty(value="生成日期")
    private String generateDate;

    /**
     * 交易总笔数
     */
    @ApiModelProperty(value="交易总笔数")
    private String payCnt;

    /**
     * 交易总金额
     */
    @ApiModelProperty(value="交易总金额")
    private BigDecimal payAmt;

    /**
     * 商家退款总笔数
     */
    @ApiModelProperty(value="商家退款总笔数")
    private String refundCnt;

    /**
     * 商家退款总金额
     */
    @ApiModelProperty(value="商家退款总金额")
    private BigDecimal refundAmt;

    /**
     * 商家优惠总笔数
     */
    @ApiModelProperty(value="商家优惠总笔数")
    private String mktCnt;

    /**
     * 商家优惠总金额
     */
    @ApiModelProperty(value="商家优惠总金额")
    private BigDecimal mktAmt;

    /**
     * 实收总金额
     */
    @ApiModelProperty(value="实收总金额")
    private BigDecimal actualAmt;

	/**
	 * 在途结算总金额
	 */
	@ApiModelProperty(value="在途结算总金额")
	private BigDecimal settleAmt;

    /**
     * 文件编号
     */
    @ApiModelProperty(value="文件编号")
    private String billFileId;

	/**
	 * 文件名称
	 */
	@ApiModelProperty(value="文件名称")
	private String billFileName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 修改时间
     */
    @ApiModelProperty(value="修改时间")
    private LocalDateTime updatedTime;

    /**
     * 退款备付金额
     */
    @ApiModelProperty(value="退款备付金额")
    private BigDecimal preRefundAmt;

	/**
	 * 商家实收净额
	 */
	@ApiModelProperty(value="商家实收净额")
	private BigDecimal actualNetAmt;

}
