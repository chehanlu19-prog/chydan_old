package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/5/22 20:27
 */
@Slf4j
@Service
public class FunderCntFeeRuleManager {


	@Autowired
	private CrFunderCntFeeRuleService cntFeeRuleService;

	/**
	 * 新增计费规则
	 * 1.先判断该资方有无记录
	 * 2.有就先逻辑删除原纪录,再新增一条
	 * 3.无，就直接新增一条
	 *
	 * @param crFunderCntFeeRule
	 * @return
	 */
	public Rresult addCntFeeRule(CrFunderCntFeeRule crFunderCntFeeRule) {
		String funderId = crFunderCntFeeRule.getFunderId();
		BaseMapper<CrFunderCntFeeRule> baseMapper = cntFeeRuleService.getBaseMapper();
		QueryWrapper<CrFunderCntFeeRule> wrapper = new QueryWrapper<>();
		if (StringUtils.isNotEmpty(crFunderCntFeeRule.getFunderId())) {
			wrapper.eq("funder_id", crFunderCntFeeRule.getFunderId())
					.eq("deleted_flag", "0");
		}
		List<CrFunderCntFeeRule> crFunderCntFeeRules = baseMapper.selectList(wrapper);
		if (crFunderCntFeeRules != null) {

			if (crFunderCntFeeRules.size() > 0) {

				UpdateWrapper<CrFunderCntFeeRule> updateWrapper = new UpdateWrapper<>();
				updateWrapper.set("deleted_flag", "1")
						.eq("funder_id", crFunderCntFeeRule.getFunderId())
						.eq("deleted_flag", "0");
				int i = baseMapper.update(null, wrapper);

			}
		}
		int i = baseMapper.insert(crFunderCntFeeRule);
		if (i > 0){
			return Rresult.ok();
		}
		return Rresult.failed("F","添加失败");

	}


}
