package com.sunyard.woopay.credit.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.manager.WechatManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author taoye
 * @version 1.0
 * @desc 调微信获取urllink
 * @date 2022/5/11 15:30
 */
@Slf4j
@RestController
@RequestMapping("/wechat")
public class WechatController {

	@Autowired
	private WechatManager wechatManager;
	/**
	 * 查询链接地址
	 * @return
	 */

	@PostMapping("/linkUrl")
	public R getLinkUrl(){
		return R.ok(wechatManager.getUrlLink());
	}
}
