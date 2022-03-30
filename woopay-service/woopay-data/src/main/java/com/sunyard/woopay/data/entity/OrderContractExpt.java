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
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异常处理表
 *
 * @author pigx code generator
 * @date 2022-03-29 10:29:16
 */
@Data
@TableName("order_contract_expt")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "异常处理表")
public class OrderContractExpt extends Model<OrderContractExpt> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId
    @ApiModelProperty(value="id")
    private Integer id;

    /**
     * 异常描述
     */
    @ApiModelProperty(value="异常描述")
    private String exptDesc;

    /**
     * 节点
     */
    @ApiModelProperty(value="节点")
    private String exptScences;

    /**
     * 状态：00异常中，02异常已处理，03-异常未解决
     */
    @ApiModelProperty(value="状态：00异常中，02异常已处理，03-异常未解决")
    private String exptStatus;

    /**
     * 重试次数
     */
    @ApiModelProperty(value="重试次数")
    private Integer retryNum;

    /**
     * 合同id
     */
    @ApiModelProperty(value="合同id")
    private String contractId;

    /**
     * 订单id
     */
    @ApiModelProperty(value="订单id")
    private String orderId;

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
	 * 节点信息
	 */
	@ApiModelProperty(value="节点信息")
	private String nodeMsg;

}
