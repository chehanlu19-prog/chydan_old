package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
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
public class StoreCardDto implements ApiReqContentDto {

	/**
	 * 商户编号
	 */
	@NotNull
	@ApiModelProperty(value="商户编号")
	private String merchantId;

	/**
	 * 门店编号
	 */
	@NotNull
	@ApiModelProperty(value="门店编号")
	private String storeId;

	/**
	 * 卡片编号
	 */
	@ApiModelProperty(value="卡片编号")
	private Long cardId;

	/**
	 * 内容库编号
	 */
	@ApiModelProperty(value="内容库编号")
	private Long contentLibraryId;

	/**
	 * 静态二维码路径
	 */
	@ApiModelProperty(value="静态二维码路径")
	private String staticCodeUrl;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
		if(this.cardId ==null && this.contentLibraryId == null){
			throw new ParamValidateMissException("CARD_IS_NULL","卡片编号和内容库编号不能同时为空");
		}
	}
}
