package com.sunyard.woopay.service.core.dto.req;

import com.kuye.chydan.common.core.constant.PageReq;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:门店卡片信息
 * User: li.xiang
 * Date:2023/5/4 16:20
 */
@Data
@ApiModel(value = "门店卡片信息")
public class QueryStoreCardDto extends PageReq implements ApiReqContentDto  {

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	private String merchantId;

	/**
	 * 门店编号
	 */
	@ApiModelProperty(value="门店编号")
	private String storeId;

	/**
	 * 门店名称
	 */
	@ApiModelProperty(value="门店名称")
	private String storeName;

	/**
	 * 卡片编号
	 */
	@ApiModelProperty(value="卡片编号")
	private Long cardId;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
