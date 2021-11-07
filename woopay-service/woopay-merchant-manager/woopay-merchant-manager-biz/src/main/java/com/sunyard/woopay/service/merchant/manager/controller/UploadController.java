package com.sunyard.woopay.service.merchant.manager.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.CommonApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/10 0010 13:59
 * @Description: 上传类接口
 */
@Slf4j
@RestController
public class UploadController {

    @Autowired
    private CommonApplyService commonApplyService;

    /**
     * 图片文件上传
     * @param req
     * @return
     */
    @Inner(false)
    @PostMapping("/upload/img")
    public ResponseDto<UploadImgProvideRespDto> uploadImg(@RequestBody UploadImgProvideReqDto req){
        return commonApplyService.mediaImages(req);
    }
}
