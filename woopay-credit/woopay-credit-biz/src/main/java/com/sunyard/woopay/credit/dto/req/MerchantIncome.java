package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.credit.dto.resp.CustInComeRespDto;
import com.sunyard.woopay.credit.exception.IntoException;
import com.sunyard.woopay.credit.sendFunder.FunderRequestContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:商户进件
 * @author: ali.lv
 * @create: 2021/12/9 4:24 下午
 **/
@Data
@ApiModel(value = "商户进件")
public class MerchantIncome implements FunderRequestContent<CustInComeRespDto> {

	@ApiModelProperty("商户ID")
	private String merchantId;

	@ApiModelProperty("商户名称")
	private String merchantName;

	@ApiModelProperty("商户统一社会信用代码")
	private String merchantUscCd;

	@ApiModelProperty("商户地址")
	private String merchantAddr;

	@ApiModelProperty("商户类型")
	private String merchantType;

	@ApiModelProperty("法人姓名")
	private String ownerName;

	@ApiModelProperty("法人证件类型")
	private String ownerIdType;

	@ApiModelProperty("法人证件号码")
	private String ownerIdCode;

	@ApiModelProperty("商户评估额度")
	private String applyQuota;

	@ApiModelProperty("币种")
	private String currency;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Override
	public String getTxnCode() {
		return "4001";
	}

	@Override
	public String getUrl() {
		return "/funder/merchant/incoming/apply";
	}

	@Override
	public Class<CustInComeRespDto> getResponseClass() {
		return null;
	}

	@Override
	public void validateParam() {
		IntoException.isEmpty("商户ID",merchantId);
		IntoException.isEmpty("商户名称",merchantName);
		IntoException.isEmpty("商户统一社会信用代码",merchantUscCd);
		IntoException.isEmpty("商户地址",merchantAddr);
		IntoException.isEmpty("商户类型",merchantType);
		IntoException.isEmpty("法人姓名",ownerName);
		IntoException.isEmpty("法人证件类型",ownerIdType);
		IntoException.isEmpty("法人证件号码",ownerIdCode);
		IntoException.isEmpty("商户评估额度",applyQuota);
		IntoException.isEmpty("币种",currency);
		IntoException.isEmpty("保留字段", String.valueOf(reserved));
	}
}
