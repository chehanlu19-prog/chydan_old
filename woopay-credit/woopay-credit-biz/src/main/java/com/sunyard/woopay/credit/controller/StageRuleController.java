package com.sunyard.woopay.credit.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.manager.StageRuleManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 分期管理
 * @author: ali.lv
 * @create: 2021/12/8 4:17 下午
 **/
@Slf4j
@RestController
@RequestMapping("/credit" )
public class StageRuleController {

	@Autowired
	private StageRuleManager stageRuleManager;

	/**
	 * 获取分期规则内容
	 * @return
	 */
	@Inner(value = false)
	@RequestMapping("/getRuleContent")
	public R getRuleContent(){
		try {
			return stageRuleManager.getRuleContent();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}

}
