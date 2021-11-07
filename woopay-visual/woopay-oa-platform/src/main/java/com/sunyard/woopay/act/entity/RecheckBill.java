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

package com.sunyard.woopay.act.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 复核流程
 * @author 冷冷
 * @date 2018-09-27 15:20:44
 */
@Data
@TableName("oa_recheck_bill")
@EqualsAndHashCode(callSuper = true)
public class RecheckBill extends Model<RecheckBill> {

	private static final long serialVersionUID = 1L;

	/**
	 * ID
	 */
	@TableId(type = IdType.AUTO)
	private Integer recheckId;

	/**
	 * 申请人
	 */
	private String username;

	/**
	 * 详情
	 */
	private String content;

	/**
	 * 0-未提交,1-未审核,2-批准,9-驳回
	 */
	private String state;

	/**
	 * 提交时间
	 */
	private LocalDateTime createTime;

	/**
	 * 修改时间
	 */
	private LocalDateTime updateTime;

	/**
	 * 删除标志
	 */
	@TableLogic
	private String delFlag;

	/**
	 * 租户ID
	 */
	private Integer tenantId;

	/**
	 * 流程实例id
	 */
	private String processId;

	/**
	 * 流程类型
	 */
	private String type;

	private String objId;

	/**
	 * 主键值
	 */
	@Override
	protected Serializable pkVal() {
		return this.recheckId;
	}

}
