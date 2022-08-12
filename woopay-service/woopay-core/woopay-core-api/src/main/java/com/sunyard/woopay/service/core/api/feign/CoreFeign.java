package com.sunyard.woopay.service.core.api.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.CodeStoreDto;
import com.sunyard.woopay.service.core.dto.CustomerPhoneUpdDto;
import com.sunyard.woopay.service.core.dto.PayMethQueryDto;
import com.sunyard.woopay.service.core.dto.req.*;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganResultDto;
import com.sunyard.woopay.service.core.dto.resp.CoreStoreResultDto;
import com.sunyard.woopay.service.core.dto.resp.QueryFeeRespDto;
import com.sunyard.woopay.service.core.dto.resp.EntEsealQueryRespDto;
import com.sunyard.woopay.service.core.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.service.core.dto.resp.CustEsealQueryRespDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import com.sunyard.woopay.service.core.entity.SysFile;

import java.util.List;

/**
 * @description: 核心feign
 * @author: jiaB.Jin
 * @create: 2021-11-24 16:09
 **/
@FeignClient(name = "woopay-core-biz", contextId = "1")
public interface CoreFeign {

    @PostMapping(value = "/core/plat/info/get")
    R getPTDetail(@RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping(value = "/core/organ/key/conf/getOne")
    R<String> findOneKeyConf(@RequestParam("organType") String organType, @RequestParam("organId") String organId, @RequestParam("signType") String signType);

    @PostMapping(value = "/coreInnerInvoke/queryCustNameById")
    R<CustNameResultDto> queryCustNameById(@RequestBody CustNameQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryOrgNameById")
    R queryOrgNameById(@RequestBody OrgNameQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryOrgInfoByCondition")
    R<CoreOrganInfo> queryOrgInfoByCondition(@RequestBody OrganInfoQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryAcqRouteInfByMerchantId")
    R<CoreAcqRoute> queryAcqRouteInfByMerchantId(@RequestBody AcqRuleQueryDto reqDto);

    @PostMapping(value = "/coreInnerInvoke/queryPayMethInfoByConditon")
    R<List<CorePayMethInfo>> queryPayMethodsByCondition(@RequestBody InnerPayMethInfoQueryDto reqDto);

	@PostMapping(value = "/core/organ/query/list")
	R<List<CoreOrganInfo>> queryCoreOrganInfos(@RequestHeader(SecurityConstants.FROM) String from);

	@PostMapping(value = "/coreInnerInvoke/queryOrgInfoListByCondition")
	R<List<CoreOrganInfo>> queryOrgInfoListByCondition(@RequestHeader(SecurityConstants.FROM) String from, @RequestBody OrganInfoQueryDto reqDto);

	/**
	 * 查询客户信息
	 * @param reqDto
	 * @return
	 */
	@PostMapping(value = "/coreInnerInvoke/queryCustomerInfByCondition")
	R<CoreCustomerInf> queryCustomerInfByCondition(@RequestBody CoreCustomerInf reqDto);

	@PostMapping(value = "/coreInnerInvoke/queryCustomerInfByCondition")
	R<CoreCustomerInf> queryCustomerInfByConditionAddFromIn(@RequestBody CoreCustomerInf reqDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据静态码查询门店信息
	 * @param reqDto
	 * @return
	 */
	@PostMapping(value = "/coreInnerInvoke/queryStoreByCode")
	R<CoreStoreResultDto> queryStoreByCode(@RequestBody CodeStoreDto reqDto);

	@PostMapping(value = "/coreInnerInvoke/pay/meth/inner")
	R<PayMethResultDto> queryPayMethodsInner(@RequestBody PayMethQueryDto apiReqDto);

	@PostMapping(value = "/coreInnerInvoke/query/store")
	R<CoreStoreInfo> queryStaticStore(@RequestBody CoreStoreInfo coreStoreInfo,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询通道信息
	 * @param reqDto
	 * @param from
	 * @return
	 */
	@PostMapping(value = "/coreInnerInvoke/queryAcqRouteInfo")
	R<CoreAcqRoute> queryAcqRouteInfo(@RequestBody AcqRuleQueryDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询通道信息
	 * @param from
	 * @return
	 */
	@PostMapping(value = "/core/query/gallery/infos")
	R<List<CoreAcqGalleryInfo>> queryGalleryInfos( @RequestHeader(SecurityConstants.FROM) String from);


	/**
	 * 获取机构信息
	 * @param
	 * @return
	 */
	@PostMapping(value = "/coreInnerInvoke/query/organInfo")
	R<CoreOrganResultDto> queryOrganInfo(@RequestBody CoreOrganQueryDto queryDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新客户信息表
	 */
	@PostMapping(value = "/core/customer/update")
	R updateCustomerInfo(@RequestBody CoreCustomerInf customerInf, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 修改手机号-1108
	 */
	@PostMapping(value = "/core/customer/phone/update")
	R<ApiRespContentDto> customerPhoneUpdate(@RequestBody CustomerPhoneUpdDto customerPhoneUpdDto);

	/**
	 * 根据机构id，类型 获取扩展表信息
	 * @param dto
	 * @return
	 */
	@PostMapping(value = "/coreorganexpandinfo/getOrganExpandParamByName")
	R<CoreOrganExpandInfo> getOrganExpandParamByName(@RequestBody OrganExpendInfoQueryDto dto, @RequestHeader(SecurityConstants.FROM) String from);

	@PostMapping(value = "/core/customer/login")
	R customerLogin(@RequestBody CustomerLoginDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询企业签章信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/query")
	R<EntEsealQueryRespDto> entEsealQuery(@RequestBody EntEsealQueryReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询所有未下载签章图片的企业信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/query/undownload")
	R<List<AcctEsealEntInfo>> unDownloadEnt(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 批量更新企业签章信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/update/batch")
	R updateBatch(@RequestBody List<AcctEsealEntInfo> list, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新企业签章信息
	 * @return
	 */
	@PostMapping("/acctesealentinfo/update")
	R updateEntEseal(@RequestBody AcctEsealEntInfo reqDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 用户授信信息查询
	 * @return
	 */
	@PostMapping("/core/user/quota/query")
	ResponseDto<CreditQuotaQueryRespDto> userCreditQuotaQuery(@RequestBody CreditQuotaQueryReqDto req);

	/**
	 * 生成个人签章
	 * @return
	 */
	@PostMapping("/core/eseal/query")
	R<CustEsealQueryRespDto> custEsealQuery(@RequestBody CustEsealQueryReqDto req);



	/**
	 * 计费计算接口
	 * @param calcuFeeReqDto
	 * @return
	 */
	//GalleryOrderManager
	@PostMapping(value = "/corecalculate/calcfee")
	R calclateFee(@RequestBody CalcuFeeReqDto calcuFeeReqDto);

	/**
	 * 计费计算接口
	 * @param
	 * @return
	 */
	//未使用，建议保留
	@PostMapping(value = "/corecalculate/query/calcfeeinfo")
	R<QueryFeeRespDto> feeQuery(@RequestBody QueryFeeReqDto queryFeeReqDto, @RequestHeader(SecurityConstants.FROM_IN) String from);

	/**
	 * 通过系统编号和用户编号查询黑名单信息
	 * @param bizSysId
	 * @param bizUsrId
	 * @return
	 */
	//exchange模块的LogAspect，但是该方法没有对应controller
	@GetMapping("/bizblacklist/selectBlacklistByBizSysIdAndBizUsrId" )
	R selectBlacklistByBizSysIdAndBizUsrId(@RequestParam("bizSysId" ) String bizSysId,@RequestParam("bizUsrId" ) String bizUsrId);

	/**
	 * 记录文件上传
	 *
	 * @param sysFile
	 * @return
	 */
	//credit模块IntoManager引入了该方法，但是并未真正使用，而且该方法没有对应的controller方法，没有真正实现
	@PostMapping("/sysfileinfo")
	R filerecordSave(@RequestBody SysFile sysFile);
}
