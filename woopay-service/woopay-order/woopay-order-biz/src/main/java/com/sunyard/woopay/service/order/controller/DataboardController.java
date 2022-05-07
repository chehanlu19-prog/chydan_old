package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.manager.DataboardManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:
 * @author: ali.lv
 * @create: 2022/5/6 5:48 下午
 **/
@RestController
@AllArgsConstructor
@RequestMapping("/databoard" )
@Api(value = "databoard", tags = "数据看板管理")
@Slf4j
public class DataboardController {

	@Autowired
	private DataboardManager databoardManager;

	/**
	 * 保存或更新看板数据
	 */
	@Inner(value = false)
	@ApiOperation(value = "保存或更新看板数据", notes = "保存或更新看板数据")
	@PostMapping( value = "/saveOrUpdate" )
	public R saveOrUpdateDataBoard(@RequestBody DataboradUpdateReqDto req) {
		log.info("保存或更新看板数据请求参数:{}", JSON.toJSON(req));
		return databoardManager.saveOrUpdateDataBoard(req);
	}

}
