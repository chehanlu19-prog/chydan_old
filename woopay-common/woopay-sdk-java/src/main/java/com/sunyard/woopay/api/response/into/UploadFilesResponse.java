package com.sunyard.woopay.api.response.into;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class UploadFilesResponse extends WoopayResponseContent {

	/**
	 * 媒体文件 ID
	 */
	private String mediaId;
}
