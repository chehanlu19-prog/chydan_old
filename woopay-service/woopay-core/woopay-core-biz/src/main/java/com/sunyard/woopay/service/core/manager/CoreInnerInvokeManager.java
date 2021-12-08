package com.sunyard.woopay.service.core.manager;

import cn.hutool.core.bean.BeanUtil;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.service.core.dto.req.CustNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrgNameQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganBizConfQueryDto;
import com.sunyard.woopay.service.core.dto.resp.OrgNameResultDto;
import com.sunyard.woopay.service.core.dto.resp.OrganBizConfResultDto;
import com.sunyard.woopay.service.core.enums.CoreBizError;
import com.sunyard.woopay.service.core.service.CoreOrganBizConfService;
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
public class CoreInnerInvokeManager {

	private final CoreOrganInfoService coreOrganInfoService;

	private final CustomerService customerService;

	private final CoreOrganBizConfService coreOrganBizConfService;

	public R queryOrgNameById(OrgNameQueryDto reqDto) {
		OrgNameResultDto orgNameResultDto = coreOrganInfoService.queryOrgNameById(reqDto.getOrganId());
		if (orgNameResultDto == null || isBlank(orgNameResultDto.getName())) {
			R.failed(RespCode.FAIL.value(), "机构不存在或机构名为空");
		}
		return R.ok(orgNameResultDto);
	}


	public R queryCustNameById(CustNameQueryDto reqDto) {
		return R.ok(customerService.queryCustNameById(reqDto.getCustomerId()));
	}

	public R queryOrganBizConfByOrgIdAndPayMethId(OrganBizConfQueryDto reqDto) {
		reqDto.validateParam();

		CoreOrganBizConf coreOrganBizConf = coreOrganBizConfService.queryOrganBizConfByOrgIdAndPayMethId(reqDto);
		if (coreOrganBizConf == null) {
			throw new OrderPayDealException(CoreBizError.NO_ORGAN_BIZ_CONF);
		}
		OrganBizConfResultDto resultDto = new OrganBizConfResultDto();
		BeanUtil.copyProperties(coreOrganBizConf,resultDto);
		return R.ok(resultDto);

	}
}
