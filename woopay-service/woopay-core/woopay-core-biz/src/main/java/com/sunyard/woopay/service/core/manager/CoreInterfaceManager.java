package com.sunyard.woopay.service.core.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.dto.OrgAndCustNameQueryDto;
import com.sunyard.woopay.service.core.dto.OrgAndCustNameResultDto;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CustomerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static org.apache.commons.lang.StringUtils.isBlank;

/**
 * @description: 核心接口manage
 * @author: jiy.fang
 * @create: 2021-12-04 09:37
 */
@Slf4j
@Service
@AllArgsConstructor
public class CoreInterfaceManager {

	private final CoreOrganInfoService coreOrganInfoService;

	private final CustomerService customerService;

	public R OrgAndCustNameQuery(OrgAndCustNameQueryDto reqDto) {

		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getById(reqDto.getOrganId());
		if (coreOrganInfo == null || isBlank(coreOrganInfo.getName())) {
			return R.failed(RespCode.FAIL.value(), "机构不存在或机构名为空");
		}
		CoreCustomerInf coreCustomerInf = customerService.queryById(reqDto);
		if (coreCustomerInf == null || isBlank(coreCustomerInf.getCustomerName())) {
			return R.failed(RespCode.FAIL.value(), "客户不存在或客户名为空");
		}

		OrgAndCustNameResultDto respDto = new OrgAndCustNameResultDto();
		respDto.setOrgName(coreOrganInfo.getName());
		respDto.setCustomerName(coreCustomerInf.getCustomerName());

		return R.ok(respDto);
	}
}
