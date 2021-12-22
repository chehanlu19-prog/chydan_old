package com.sunyard.woopay.service.core.manager;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.service.core.dto.req.*;
import com.sunyard.woopay.service.core.enums.CoreBizError;
import com.sunyard.woopay.service.core.service.CoreAcqRouteService;
import com.sunyard.woopay.service.core.service.CoreOrganBizConfService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import com.sunyard.woopay.service.core.service.CustomerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.apache.commons.lang.StringUtils.isBlank;
import static org.apache.commons.lang.StringUtils.isNotEmpty;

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

	public R<OrgNameResultDto> queryOrgNameById(OrgNameQueryDto reqDto) {
		OrgNameResultDto orgNameResultDto = coreOrganInfoService.queryOrgNameById(reqDto.getOrganId());
		if (orgNameResultDto == null || isBlank(orgNameResultDto.getName())) {
			R.failed(RespCode.FAIL.value(), "机构不存在或机构名为空");
		}
		return R.ok(orgNameResultDto);
	}


	public R<CustNameResultDto> queryCustNameById(CustNameQueryDto reqDto) {
		return R.ok(customerService.queryCustNameById(reqDto.getCustomerId()));
	}

	public R<CoreAcqRoute> queryAcqRouteInfByMerchantId(AcqRuleQueryDto reqDto) {

		QueryWrapper<CoreAcqRoute> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("MERCHANT_ID", reqDto.getMerchantId());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		CoreAcqRoute coreAcqRoute = coreAcqRouteService.getOne(queryWrapper);
		if (coreAcqRoute == null) {
			return R.failed(CoreBizError.NO_CORE_ACQ_RULE.getMsg());
		}

		return R.ok(coreAcqRoute);
	}

	public R<CoreOrganInfo> queryOrgInfoByCondition(OrganInfoQueryDto reqDto) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		BeanUtil.copyProperties(reqDto, coreOrganInfo);
		CoreOrganInfo resultInfo=coreOrganInfoService.queryOrgInfo(coreOrganInfo);
		if (resultInfo == null) {
			return R.failed("机构信息不存在");
		}

		return R.ok(resultInfo);
	}

	public R<List<CorePayMethInfo>> queryPayMethodsByCondition(InnerPayMethInfoQueryDto reqDto) {
		List<CorePayMethInfo> corePayMethInfoList = coreOrganBizConfService.queryPayMethInfoByCondition(reqDto);

		if (corePayMethInfoList.size() == 0) {
			return R.failed("支付信息配置不存在");
		}

		return R.ok(corePayMethInfoList);
	}

	public R<List<CoreOrganInfo>> queryOrgInfoListByCondition(OrganInfoQueryDto reqDto) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		BeanUtil.copyProperties(reqDto,coreOrganInfo);
		List<CoreOrganInfo> coreOrganInfoList = coreOrganInfoService.queryOrgInfoListByCondition(coreOrganInfo);

		return R.ok(coreOrganInfoList);
	}
}
