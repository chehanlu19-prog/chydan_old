package com.sunyard.woopay.service.recon.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.calc.entity.SysFile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description 交易基础服务
 * @Author : daoq.c
 * @Date : 2021/2/2 14:25
 * @Version : 1.0
 */
@FeignClient(value = "woopay-recon-biz", contextId = "21")
public interface WoopayTxnBaseFeign {

    /**
     * 记录文件上传
     *
     * @param sysFile
     * @return
     */
    @PostMapping("/sysfileinfo")
    R filerecordSave(@RequestBody SysFile sysFile);

	/**
	 * 记录文件查询
	 * @param id
	 * @return
	 */
	@PostMapping("/sysfileinfo/getById")
	R<SysFile> filerecordGetById(@RequestBody String id);

	/**
	 * 根据桶名和文件名查询文件
	 * @param bucketName
	 * @param fileName
	 * @return
	 */
	@PostMapping("/sysfileinfo/findFileByBucketAndFileName")
	R<SysFile> findFileByBucketAndFileName(@RequestParam("bucketName") String bucketName, @RequestParam("fileName")String fileName);

	/**
	 * 记录文件查询
	 * @param id
	 * @return
	 */
	@PostMapping("/sysfileinfo/findById")
	R<SysFile> findById(@RequestParam("id") String id, @RequestHeader(SecurityConstants.FROM_IN) String from);

}
