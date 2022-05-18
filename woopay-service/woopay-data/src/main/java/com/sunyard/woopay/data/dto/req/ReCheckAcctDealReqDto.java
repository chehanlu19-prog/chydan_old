package com.sunyard.woopay.data.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账处理请求参数
 * @date 2022-03-07 16:57:29
 * @Version 1.0
 */
@Data
public class ReCheckAcctDealReqDto implements Validate{

	private String galleryDtlErrId;

	private String orderDtlId;

	private String handlerStatus;

	@Override
	public void validateParam() {

	}
}
