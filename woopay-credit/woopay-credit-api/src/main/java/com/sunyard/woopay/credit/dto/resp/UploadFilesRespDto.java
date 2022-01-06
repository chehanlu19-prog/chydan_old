package com.sunyard.woopay.credit.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadFilesRespDto {
	/**
	 * 媒体文件 ID
	 */
	private String mediaId;
}
