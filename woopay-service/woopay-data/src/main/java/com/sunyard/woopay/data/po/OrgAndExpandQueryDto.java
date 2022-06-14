package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author taoye
 * @description 资方修改信息根据id查询到的dto
 * @date 2022/5/29 10:41
 */

@Data
@ApiModel("资方修改信息")
public class OrgAndExpandQueryDto {

	@ApiModelProperty(value = "开户状态")
	private String acctStatus;

	@ApiModelProperty(value = "联系人")
	private String contactPerson;

	@ApiModelProperty(value = "联系人手机号")
	private String contactPersonPhone;

	@ApiModelProperty(value = "创建时间")
	private String createdTime;

	@ApiModelProperty(value = "删除标记")
	private String deletedFlag;

	@ApiModelProperty(value = "是否是资方")
	private boolean funderType;

	@ApiModelProperty(value = "级别")
	private String level;

	@ApiModelProperty(value = "是否是商户")
	private boolean merchantType;

	@ApiModelProperty(value = "名称")
	private String name;

	@ApiModelProperty(value = "是否是普通用户")
	private boolean normelStatus;

	@ApiModelProperty(value = "编号")
	private String organId;

	@ApiModelProperty(value = "是否是平台")
	private boolean platFormType;

	@ApiModelProperty(value = "星级")
	private String starLevel;

	@ApiModelProperty(value = "状态")
	private String status;

	@ApiModelProperty(value = "类型")
	private String type;

	@ApiModelProperty(value = "唯一识别号")
	private String uniqueId;

	@ApiModelProperty(value = "更新时间")
	private String updatedTime;


	@ApiModelProperty(value = "用户类型")
	private String userType;

	/**
	 * 参数名
	 */
	@ApiModelProperty(value="参数名")
	private String paramName;

	@ApiModelProperty(value="参数值")
	private Object paramValue;



}
