package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:商户额度调整
 * @author: ali.lv
 * @create: 2021/12/10 11:08 上午
 **/
@Data
public class MchAdjustApply implements ApiReqContentDto {
	@ApiModelProperty("商户id")
	private String merchantId;

	@ApiModelProperty("当前额度")
	private String currentQuota;

	@ApiModelProperty("调整后额度")
	private String adjustedQuota;

	@ApiModelProperty("调整原因")
	private String adjustReason;

	@ApiModelProperty("操作者名称")
	private String operatorName;

	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Override
	public void validateParam() {
		IntoException.isEmpty("商户id",merchantId);
		IntoException.isEmpty("当前额度",currentQuota);
		IntoException.isEmpty("调整后额度",adjustedQuota);
		IntoException.isEmpty("操作者名称",operatorName);
	}
}
