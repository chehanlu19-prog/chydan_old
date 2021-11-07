package com.sunyard.woopay.service.account.dto.provide.upload;

import lombok.Getter;
import lombok.Setter;

/**
 * 图片上传
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class UploadImgProvideReqDto {

    /**
     * 文件内容
     */
    private byte[] fileData;

    /**
     * 文件名
     */
    private String fileName;

//    private VAccountSystemInfo vAccountSystemInfo;
}
