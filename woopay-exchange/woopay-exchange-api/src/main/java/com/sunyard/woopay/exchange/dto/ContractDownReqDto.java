package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ApiError;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 根据合同id下载分期合同
 * @version 1.0
 * @Description
 * @Author: taoye
 * @Date: 2022/4/1 4:23
 */
@Data
@NoArgsConstructor
public class ContractDownReqDto implements ApiReqContentDto {

	@NotNull
	@MaxLength(64)
	private String contractId;


	@Override
	public void validateParam() {

	}
}

