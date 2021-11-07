package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.UploadFilesResponse;
import lombok.Data;

/**
 * @Description 上传文件
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
public class UploadFilesRequest implements WoopayRequestContent<UploadFilesResponse> {

    /**
     * 文件名称
     */
	private String fileName;

	/**
	 * 用户Id
	 */
	private String createdUserId;

	/**
	 * 文件字节流转Base64字符串
	 */
	private String fileString;

    @Override
    public String getTxnCode() {
        return "AI0002";
    }

    @Override
    public String getUrl() {
        return "/into/uploadFiles";
    }

    @Override
    public Class<UploadFilesResponse> getResponseClass() {
        return UploadFilesResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
