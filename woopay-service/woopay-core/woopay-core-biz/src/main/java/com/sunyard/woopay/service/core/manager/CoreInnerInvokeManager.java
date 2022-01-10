package com.sunyard.woopay.service.core.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.CoreOrganBizConfMapper;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.PayMethQueryDto;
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

	private final CoreCustomerInfService coreCustomerInfService;

	private final CoreOrganBizConfMapper coreOrganBizConfMapper;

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

	public R<PayMethResultDto> queryPayMethodsInner(PayMethQueryDto payMethQueryDto) {
		//根据机构号查询支付方式
		CoreOrganBizConf coreOrganBizConf = new CoreOrganBizConf();
		BeanUtil.copyProperties(payMethQueryDto, coreOrganBizConf);
		List<CorePayMethInfo> resultDto = coreOrganBizConfMapper.queryPayMeth(coreOrganBizConf);
		if(!resultDto.isEmpty()){
			PayMethResultDto payMethResultDto = new PayMethResultDto();
			payMethResultDto.setResult("S");
			payMethResultDto.setResultMsg("查询成功");
			payMethResultDto.setPayMethList(resultDto);
			//如果分类为商户
			//TODO 后续还有协议支付相关的需要添加
			if("M".equals(payMethQueryDto.getType())){

			}
			return R.ok(payMethResultDto);
		}
		return R.failed("查询失败");
	}

	public R<List<CoreOrganInfo>> queryOrgInfoListByCondition(OrganInfoQueryDto reqDto) {
		CoreOrganInfo coreOrganInfo = new CoreOrganInfo();
		BeanUtil.copyProperties(reqDto,coreOrganInfo);
		List<CoreOrganInfo> coreOrganInfoList = coreOrganInfoService.queryOrgInfoListByCondition(coreOrganInfo);

		return R.ok(coreOrganInfoList);
	}

	public R<CoreCustomerInf> queryCustomerInfByCondition(CoreCustomerInf reqDto) {
		log.info("内部接口-查询客户信息入参 {}", JSONUtil.toJsonStr(reqDto));
		QueryWrapper<CoreCustomerInf> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("DELETED_FLAG", "0");
		queryWrapper.eq("CUSTOMER_ID", reqDto.getCustomerId());
		CoreCustomerInf result = coreCustomerInfService.getBaseMapper().selectOne(queryWrapper);
		if (result != null) {
			return R.ok(result);
		}
		return R.failed("查询客户信息失败");
	}
}
