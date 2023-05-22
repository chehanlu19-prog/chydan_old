package com.sunyard.woopay.service.core.controller;

import com.kuye.chydan.common.core.constant.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.core.manager.SysPublicParamManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description:核心公共参数相关
 * User: li.xiang
 * Date:2023/5/22 11:00
 */
@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("/core/param")
@Api(value = "核心公共参数管理", tags = "内部接口-核心公共参数管理")
public class SysPublicParamController {

	@Autowired
	private SysPublicParamManager sysPublicParamManager;

	@GetMapping("/check/camera")
	@ApiOperation("用于人脸核审页面的判断")
	@Inner(value = false)
	public Rresult checkCamera(String flag){
		log.info("用于人脸核审页面的判断入参:{}",flag);
		Rresult result = sysPublicParamManager.checkCamera(flag);
		log.info("用于人脸核审页面的判断出参:{}",result);
		return result;
	}


}



