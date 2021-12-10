package com.sunyard.woopay.service.core.manager;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.service.core.dto.req.*;
import com.sunyard.woopay.service.core.enums.CoreBizError;
import com.sunyard.woopay.service.core.service.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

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

	private final CoreAcqRouteService coreAcqRouteService;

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

	public R queryAcqRouteInfByMerchantId(AcqRuleQueryDto reqDto) {

		QueryWrapper<CoreAcqRoute> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("MERCHANT_ID", reqDto.getMerchantId());
		queryWrapper.eq("DELETED_FLAG", "Y");
		CoreAcqRoute coreAcqRoute = coreAcqRouteService.getOne(queryWrapper);
		if (coreAcqRoute == null) {
			throw new OrderPayDealException(CoreBizError.NO_CORE_ACQ_RULE);
		}

		return R.ok(coreAcqRoute);
	}

	public R<CoreOrganInfo> queryOrgInfoByCondition(OrganInfoQueryDto reqDto) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		BeanUtil.copyProperties(reqDto, coreOrganInfo);
		CoreOrganInfo resultInfo=coreOrganInfoService.queryOrgInfo(coreOrganInfo);
		if (resultInfo == null) {
			throw new OrderPayDealException(CoreBizError.NO_ORGAN_BIZ_CONF);
		}

		return R.ok(resultInfo);
	}

	public R<List<CorePayMethInfo>> queryPayMethodsByCondition(InnerPayMethInfoQueryDto reqDto) {
		List<CorePayMethInfo> corePayMethInfoList = coreOrganBizConfService.queryPayMethInfoByCondition(reqDto);

		if (corePayMethInfoList.size() == 0) {
			throw new OrderPayDealException(CoreBizError.NO_PAY_METH_INFO);
		}

		return R.ok(corePayMethInfoList);
	}
}
