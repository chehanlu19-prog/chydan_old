package com.sunyard.woopay.credit.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:分期
 * @author: ali.lv
 * @create: 2021/12/8 4:18 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class StageRuleManager {

	private final CrStageDetailRuleService crStageDetailRuleService;

	/**
	 * 查询分期规则内容
	 * @return
	 * @throws Exception
	 */
	public R getRuleContent() throws Exception {
		List<CrStageDetailRule> crStageDetailRule = crStageDetailRuleService.list();
		Object ruleContent = crStageDetailRule.get(0).getRuleContent();
		return R.ok(ruleContent);
	}
}
