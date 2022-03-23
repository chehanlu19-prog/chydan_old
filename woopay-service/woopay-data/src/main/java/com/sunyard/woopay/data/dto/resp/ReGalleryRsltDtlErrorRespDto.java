package com.sunyard.woopay.data.dto.resp;

import com.sunyard.woopay.data.entity.ReGalleryRsltDtlError;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 通道对账异常结果响应参数
 * @date 2022-03-23 15:00:16
 * @Version 1.0
 */
@Data
public class ReGalleryRsltDtlErrorRespDto extends ReGalleryRsltDtlError {

	/**
	 * 通道名称
	 */
	private String galleryName;

}
