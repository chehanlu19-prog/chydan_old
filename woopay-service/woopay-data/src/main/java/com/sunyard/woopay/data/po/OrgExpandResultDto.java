package com.sunyard.woopay.data.po;

import com.sunyard.woopay.common.core.constant.enums.OrganStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author taoye
 * @version 1.0
 * @desc 管理端返回资方基本加计费规则信息
 * @date 2022/5/29 18:36
 */
@Data
@ApiModel("资方修改信息")
public class OrgExpandResultDto {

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

	@ApiModelProperty(value = "保证金比例")
	private String depositRatio;

	@ApiModelProperty(value = "资金充足率")
	private String minUsableAmt;

	@ApiModelProperty(value = "可用金额预警")
	private String interestRatio;

	@ApiModelProperty(value = "息费费率")
	private String depositPrerevRatio;


	@ApiModelProperty(value = "息费折扣系数")
	private String depositAdequateRatio;


	public boolean isNormelStatus() {
		if (OrganStatusEnum.NORMAL.getStatus().equals(this.status)) {
			return true;
		}
		return false;
	}

	public boolean isMerchantType() {
		if (OrganTypeEnum.MERCHANT.getType().equals(this.type)) {
			return true;
		}
		return false;
	}

	public boolean isFunderType() {
		if (OrganTypeEnum.FUNDER.getType().equals(this.type)) {
			return true;
		}
		return false;
	}

	public boolean isPlatFormType() {
		if (OrganTypeEnum.PLATFORM.getType().equals(this.type)) {
			return true;
		}
		return false;
	}

}
