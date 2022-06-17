package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.sunyard.woopay.credit.dto.resp.DepositQueryRespDto;
import com.sunyard.woopay.credit.sendFunder.FunderRequestContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方4015接口-查询资方保证金可用余额，冻结余额的请求参数
 * @date 2022/6/10 13:40
 */
@Data
public class DepositQueryReqDto implements FunderRequestContent<DepositQueryRespDto> {
	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty("保留字段")
	private Object reserved;

	@Override
	public String getTxnCode() {
		return "4015";
	}

	@Override
	public String getUrl() {
		return "/funder/balance/query";
	}

	@Override
	public Class<DepositQueryRespDto> getResponseClass() {
		return null;
	}
}
