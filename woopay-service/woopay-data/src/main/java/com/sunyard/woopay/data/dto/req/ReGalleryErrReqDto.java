package com.sunyard.woopay.data.dto.req;

import com.sunyard.woopay.data.entity.ReGalleryRsltDtlError;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 通道对账异常结果信息查询请求参数
 * @date 2022-03-10 10:52:17
 * @Version 1.0
 */
@Data
public class ReGalleryErrReqDto extends ReGalleryRsltDtlError {

	private String reconStartDate;

	private String reconEndDate;
}
