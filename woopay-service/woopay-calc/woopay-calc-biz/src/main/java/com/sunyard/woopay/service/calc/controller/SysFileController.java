package com.sunyard.woopay.service.calc.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.calc.entity.SysFile;
import com.sunyard.woopay.service.calc.service.SysFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/sysfileinfo")
@Api(value = "sysfileinfo", tags = "文件管理接口")
public class SysFileController {
    private final SysFileService sysFileService;

    /**
     * 通过id查询 文件上传表
     * @param id
     * @return R
     */
    @ApiOperation(value = "通过id查询", notes = "通过id查询")
    @PostMapping("/getById")
    public R getById(@RequestBody String id) {

    	return R.ok(sysFileService.getById(id));
    }

    /**
     * 新增 统一文件上传表
     * @param sysFile  文件上传表
     * @return R
     */
    @ApiOperation(value = "新增 统一文件上传表", notes = "新增 统一文件上传表")
    @SysLog("新增 统一文件上传表" )
    @PostMapping
    public R save(@RequestBody SysFile sysFile) {
		log.info("开始保存文件:{}", sysFile.getFileName());
        return R.ok(sysFileService.save(sysFile));
    }


	/**
	 * 根据桶名和文件名查询文件
	 * @param bucketName
	 * @param fileName
	 * @return
	 */
	@PostMapping("/findFileByBucketAndFileName")
	R<SysFile> findFileByBucketAndFileName(@RequestParam("bucketName")String bucketName, @RequestParam("fileName")String fileName){
		log.info("开始查询文件：{}-{}", bucketName, fileName);
		return R.ok(sysFileService.findFileByBucketAndFileName(bucketName,fileName));
	}

	/**
	 * 通过id查询 文件上传表
	 * @param id
	 * @return R
	 */
	@Inner(false)
	@ApiOperation(value = "通过id查询", notes = "通过id查询")
	@PostMapping("/findById")
	public R findById(@RequestParam("id") String id) {

		return R.ok(sysFileService.getById(id));
	}
}
