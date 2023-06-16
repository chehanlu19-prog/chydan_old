package com.sunyard.woopay.service.core.controller;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.*;
import com.kuye.chydan.service.core.dto.resp.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.req.PayMethQueryDto;
import com.sunyard.woopay.service.core.manager.CoreInnerInvokeManager;
import com.sunyard.woopay.service.core.service.CoreCustFirstOrderLogService;
import com.sunyard.woopay.service.core.service.PayMethodService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @description: 核心接口Controller
 * @author: jiy.fang
 * @create: 2021-12-04 09:37
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping(value = "/coreInnerInvoke")
@Api(value = "/核心内部接口调用", tags = "内部接口-核心内部接口调用")
public class CoreInnerInvokeController {

    @Autowired
    private CoreInnerInvokeManager coreInnerInvokeManager;

	@Autowired
	private CoreCustFirstOrderLogService coreCustFirstOrderLogService;

	@Autowired
	private PayMethodService payMethodService;

    @ApiOperation(value = "内部接口-查询机构名称")
    @PostMapping("/queryOrgNameById")
    @Inner(value = false)
    public R<OrgNameResultDto> queryOrgNameById(@RequestBody OrgNameQueryDto reqDto) {
		log.info("查询机构名称 请求参数{}", JSONUtil.toJsonStr(reqDto));
		R<OrgNameResultDto> result = coreInnerInvokeManager.queryOrgNameById(reqDto);
		log.info("查询机构名称 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }

    @ApiOperation(value = "内部接口-查询机构信息")
    @PostMapping(value = "/queryOrgInfoByCondition")
    @Inner(false)
    R<CoreOrganInfo> queryOrgInfoByCondition(@RequestBody OrganInfoQueryDto reqDto) {
		log.info("查询机构信息 请求参数 {}", JSONUtil.toJsonStr(reqDto));
		R<CoreOrganInfo> result = coreInnerInvokeManager.queryOrgInfoByCondition(reqDto);
		log.info("查询机构信息 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }

    @ApiOperation(value = "内部接口-查询客户名称")
    @PostMapping("/queryCustNameById")
    @Inner(value = false)
    public R<CustNameResultDto> queryCustNameById(@RequestBody CustNameQueryDto reqDto) {
		log.info("查询客户名称 请求参数{}", JSONUtil.toJsonStr(reqDto));
		R<CustNameResultDto> result = coreInnerInvokeManager.queryCustNameById(reqDto);
		log.info("查询客户名称 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }

    @ApiOperation(value = "内部接口-查询商户路由")
    @PostMapping(value = "/queryAcqRouteInfByMerchantId")
    @Inner(value = false)
    public R<CoreAcqRoute> queryAcqRouteInfByMerchantId(@RequestBody AcqRuleQueryDto reqDto) {
		log.info("查询商户路由 请求参数 {}", JSONUtil.toJsonStr(reqDto));
		R<CoreAcqRoute> result = coreInnerInvokeManager.queryAcqRouteInfByMerchantId(reqDto);
		log.info("查询商户路由 返回参数 {}", JSONUtil.toJsonStr(result));
		return result;

    }

	@ApiOperation(value = "内部接口-查询商户路由")
	@PostMapping(value = "/queryAcqRouteInfo")
	@Inner(value = false)
	public R<CoreAcqRoute> queryAcqRouteInf(@RequestBody AcqRuleQueryDto reqDto) {
		log.info("查询商户路由 请求参数 {}", JSONUtil.toJsonStr(reqDto));
		R<CoreAcqRoute> result = coreInnerInvokeManager.queryAcqRouteInfByMerchantId(reqDto);
		log.info("查询商户路由 返回参数 {}", JSONUtil.toJsonStr(result));
		return result;

	}

    @ApiOperation(value = "内部接口-支付方式查询")
	@PostMapping(value = "/queryPayMethInfoByConditon")
	@Inner(value = false)
	public R<List<CorePayMethInfo>> queryPayMethodsByCondition(@RequestBody InnerPayMethInfoQueryDto reqDto) {
		log.info("支付方式查询 请求参数 {}", JSONUtil.toJsonStr(reqDto));
		R<List<CorePayMethInfo>> result = coreInnerInvokeManager.queryPayMethodsByCondition(reqDto);
		log.info("支付方式查询 返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}

	@ApiOperation(value = "支付方式查询-内部")
	@PostMapping(value = "/pay/meth/inner")
	@Inner(value = false)
	public R<PayMethResultDto> queryPayMethodsInner(@RequestBody PayMethQueryDto apiReqDto) {
		log.info("支付方式查询 请求参数{}", JSONUtil.toJsonStr(apiReqDto));
		R<PayMethResultDto> result = coreInnerInvokeManager.queryPayMethodsInner(apiReqDto);
		log.info("支付方式查询 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
	}

	@ApiOperation(value = "内部接口-查询机构列表信息")
	@PostMapping(value = "/queryOrgInfoListByCondition")
	@Inner(value = false)
	R<List<CoreOrganInfo>> queryOrgInfoListByCondition(@RequestBody OrganInfoQueryDto reqDto) {
		log.info("查询机构列表信息 请求参数 {}", JSONUtil.toJsonStr(reqDto));
		R<List<CoreOrganInfo>> result = coreInnerInvokeManager.queryOrgInfoListByCondition(reqDto);
		log.info("查询机构列表信息 返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}

	@ApiOperation(value = "内部接口-查询客户信息")
	@PostMapping(value = "/queryCustomerInfByCondition")
	@Inner(value = false)
	R<CoreCustomerInf> queryCustomerInfByCondition(@RequestBody CoreCustomerInf reqDto) {
		log.info("查询客户信息 请求参数 {}", JSONUtil.toJsonStr(reqDto));
		R<CoreCustomerInf> result = coreInnerInvokeManager.queryCustomerInfByCondition(reqDto);
		log.info("查询客户信息 返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}


	@ApiOperation(value = "内部接口-二维码查询门店信息")
	@PostMapping(value = "/queryStoreByCode")
	@Inner(value = false)
	Rresult<CoreStoreResultDto> queryStoreByCode(@RequestBody CodeStoreDto reqDto) {
		log.info("二维码查询门店信息请求参数 {}", JSONUtil.toJsonStr(reqDto));
		Rresult<CoreStoreResultDto> result = coreInnerInvokeManager.queryStoreByCode(reqDto);
		log.info("二维码查询门店信息返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}


	@ApiOperation(value = "内部接口-查询门店信息")
	@PostMapping(value = "/query/store")
	@Inner(value = false)
	R<CoreStoreInfo> queryStaticStore(@RequestBody CoreStoreInfo coreStoreInfo) {
		log.info("查询门店信息请求参数 {}", JSONUtil.toJsonStr(coreStoreInfo));
		R<CoreStoreInfo> result = coreInnerInvokeManager.queryStaticStore(coreStoreInfo);
		log.info("查询门店信息返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}

	@ApiOperation(value = "内部接口-查询门店信息")
	@PostMapping(value = "/query/queryStoreById")
	@Inner(value = false)
	R<CoreStoreInfoRespDto> queryStoreById(@RequestBody CoreStoreInfoReqDto coreStoreInfo) {
		log.info("查询门店信息请求参数 {}", JSONUtil.toJsonStr(coreStoreInfo));
		R<CoreStoreInfoRespDto> result = coreInnerInvokeManager.queryStoreById(coreStoreInfo);
		log.info("查询门店信息返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}

	@ApiOperation(value = "内部接口-查询机构信息")
	@PostMapping(value = "/query/organInfo")
	@Inner(value = false)
	R<CoreStoreInfo> queryOrganInfo(@RequestBody CoreOrganQueryDto queryDto) {
		log.info("查询机构信息请求参数 {}", JSONUtil.toJsonStr(queryDto));
		R<CoreStoreInfo> result = coreInnerInvokeManager.queryOrganInfo(queryDto);
		log.info("查询机构信息返回参数 {}", JSONUtil.toJsonStr(result));
		return result;
	}

	@ApiOperation(value = "内部接口-查询商家下的门店列表信息")
	@PostMapping(value = "/query/StoreList")
	@Inner(value = false)
	R<List<MchStoreInfo>> queryStoreList(@RequestBody OrganInfoQueryDto req) {
		log.info("查询商家下的门店列表信息入参: {}", JSONUtil.toJsonStr(req));
		R result = coreInnerInvokeManager.queryStoreList(req);

		return result;
	}

	/**
	 * 查询签约商户信息
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询签约商户信息(商户)", notes = "查询签约商户信息(商户)")
	@PostMapping("/apply/mch")
	public R<List<AppliedMchInfoRespDto>> applyMchInfo(@RequestBody AppliedMchInfoReqDto reqDto) {
		return R.ok(coreInnerInvokeManager.queryApplyMchInfo(reqDto));
	}

	@Inner(value = false)
	@PostMapping(value = "/get/storeList")
	public R storeList(@RequestBody QueryStoreListDto dto) {
		log.info("根据商家id:{}查询门店信息", JSON.toJSONString(dto));
		return coreInnerInvokeManager.queryStoreInfoListByOrganId(dto.getMerchantId());
	}

	/**
	 * 查询客户是否为新客
	 */
	@Inner(value = false)
	@PostMapping(value = "/custFirstOrder")
	public SingleResponse<CustFirstOrderResp> custFirstOrder(@RequestBody CustFirstOrderReq req) {
		log.info("查询客户是否为新客:{}", JSON.toJSONString(req));
		return coreCustFirstOrderLogService.custFirstOrderQuery(req);
	}
	/**
	 * 批量查询门店信息
	 * @param ids
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/get/storeList/batch")
	public R<List<CoreStoreInfoRespDto>> getStoreList(@RequestBody List<String> ids){
		log.info("批量查询门店信息入参:{}", JSON.toJSONString(ids));
		return coreInnerInvokeManager.getStoreList(ids);
	}
}
