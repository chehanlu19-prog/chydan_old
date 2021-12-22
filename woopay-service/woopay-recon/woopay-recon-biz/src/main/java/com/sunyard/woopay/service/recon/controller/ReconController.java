package com.sunyard.woopay.service.recon.controller;

import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.service.ReconFileService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * 对账服务
 *
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/recon" )
@Api(value = "recon", tags = "对账服务")
public class ReconController {

    private final ReconFileService reconFileService;

    /**
     * 获取文件
     * @param bucket 桶名称
     * @param fileName 文件空间/名称
     * @param response
     * @return
     */
    @Inner(false)
    @GetMapping("/recon-file/{bucket}/{fileName}")
    public void file(@PathVariable String bucket, @PathVariable String fileName, HttpServletResponse response) {
        reconFileService.getFile(bucket, fileName, response);
    }

}
