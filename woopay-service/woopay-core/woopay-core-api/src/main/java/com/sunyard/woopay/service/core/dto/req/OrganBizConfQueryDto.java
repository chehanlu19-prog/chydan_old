package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/8 9:51
 */

@Data
@ApiModel(value = "机构业务查询")
public class OrganBizConfQueryDto implements Validate {

	@ApiModelProperty(value = "机构编号",required = true)
	private String organId;

	@ApiModelProperty(value = "支付方式编号")
	private String payMethId;

	@Override
	public void validateParam() {
		if (StringUtils.isEmpty(organId)) {
			throw new ParamValidateMissException("MISS_ORGAN_ID", "机构编号不能为空");
		}

		if (StringUtils.isEmpty(payMethId)) {
			throw new ParamValidateMissException("MISS_PAY_METH_ID", "支付方式编号不能为空");
		}
	}
}
