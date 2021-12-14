package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:用户进件（资方）
 * @author: ali.lv
 * @create: 2021/12/9 10:21 上午
 **/
@Data
@ApiModel(value = "用户进件")
public class CustomerInCome implements ApiReqContentDto {

	@ApiModelProperty("客户id")
	private String customerId;

	@ApiModelProperty("客户姓名")
	private String name;

	@ApiModelProperty("证件类型")
	private String idType;

	@ApiModelProperty("证件号码")
	private String idNo;

	@ApiModelProperty("联系电话")
	private String phoneNumber;

	@ApiModelProperty("住址")
	private String addr;

	@ApiModelProperty("评估额度")
	private String applyQuota;

	@ApiModelProperty("币种")
	private String currency;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Override
	public void validateParam() {
		IntoException.isEmpty("客户id",customerId);
		IntoException.isEmpty("客户姓名",name);
//		IntoException.isEmpty("证件类型",idType);
		IntoException.isEmpty("证件号码",idNo);
		IntoException.isEmpty("联系电话",phoneNumber);
		IntoException.isEmpty("评估额度",applyQuota);
		IntoException.isEmpty("币种",currency);
	}
}
