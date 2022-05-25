package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

	@Autowired(required = false)
	private CoreFeign coreFeign;

	/**
	 * 新增计费规则
	 * 1.先判断该资方有无记录
	 * 2.有就先逻辑删除原纪录,再新增一条
	 * 3.无，就直接新增一条
	 *
	 * @param crFunderCntFeeRule
	 * @return
	 */
	public Rresult<ApiRespContentDto> addCntFeeRule(CrFunderCntFeeRule crFunderCntFeeRule) {
		BaseMapper<CrFunderCntFeeRule> baseMapper = cntFeeRuleService.getBaseMapper();

		OrganInfoQueryDto organInfoQueryDto = new OrganInfoQueryDto();
		organInfoQueryDto.setOrganId(crFunderCntFeeRule.getFunderId());
		organInfoQueryDto.setType("F");
		R<CoreOrganInfo> coreOrganInfoR = coreFeign.queryOrgInfoByCondition(organInfoQueryDto);
		if (coreOrganInfoR != null){
			if (coreOrganInfoR.isSuccess()) {
				CoreOrganInfo coreOrganInfo = coreOrganInfoR.getData();
				if (coreOrganInfo != null){
					crFunderCntFeeRule.setFunderName(coreOrganInfo.getName());
					int i = baseMapper.insert(crFunderCntFeeRule);
					if (i > 0) {
						return Rresult.ok();
					}
				}
			}else if (coreOrganInfoR.isFail()){
				return Rresult.failed(ResultCode.FAIL.getCode(),coreOrganInfoR.getMsg());
			}
		}

		return Rresult.failed(ResultCode.FAIL.getCode(),"添加失败");
	}

}
