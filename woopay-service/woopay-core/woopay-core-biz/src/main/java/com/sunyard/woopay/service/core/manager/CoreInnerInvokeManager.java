package com.sunyard.woopay.service.core.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.core.api.feign.ChydanNewCoreFeign;
import com.kuye.chydan.service.core.dto.card.*;
import com.kuye.chydan.service.core.dto.req.*;
import com.kuye.chydan.service.core.dto.resp.*;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.CalcStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.CalcTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.data.po.OrgNameResultDto;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.req.CorporationInfo;
import com.sunyard.woopay.service.core.dto.req.PayMethQueryDto;
import com.sunyard.woopay.service.core.entity.ConsigneePo;
import com.sunyard.woopay.service.core.entity.RetailerBussPo;
import com.sunyard.woopay.service.core.entity.RetailerCertPo;
import com.sunyard.woopay.service.core.enums.CoreBizError;
import com.sunyard.woopay.service.core.service.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

	private final CoreCodeInfoService coreCodeInfoService;

	private final CoreCodeBindInfoService coreCodeBindInfoService;

	private final CoreStoreInfoService coreStoreInfoService;

	private final CoreOrganExpandInfoMapper coreOrganExpandInfoMapper;

	private final CoreOrganBizConfMapper coreOrganBizConfMapper;

	private final ChydanNewCoreFeign chydanNewCoreFeign;

	@Autowired(required = false)
	private CoreStoreInfoMapper coreStoreInfoMapper;

	@Autowired(required = false)
	private CalcCostRuleMapper calcCostRuleMapper;

	@Autowired(required = false)
	private AcctLogApplyMapper acctLogApplyMapper;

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

	public Rresult<CoreStoreResultDto> queryStoreByCode(CodeStoreDto reqDto) {
		QueryWrapper<CoreCodeInfo> queryWrapperCode = new QueryWrapper<>();
		queryWrapperCode.eq("DELETED_FLAG", "0");
		queryWrapperCode.eq("CODE_ID", reqDto.getCodeId());
		CoreCodeInfo resultCode = coreCodeInfoService.getBaseMapper().selectOne(queryWrapperCode);
		log.info("二维码信息,{}",JSONUtil.toJsonStr(resultCode));
		if (resultCode == null) {
			return Rresult.failed("CODE_NOT_FIND","该二维码不存在!");
		}
		if(resultCode.getStatus().equals("01")){
			return Rresult.failed("CODE_IS_EXPIRE","该二维码已失效！");
		}
		QueryWrapper<CoreCodeBindInfo> queryWrapperBind=new QueryWrapper<>();
		queryWrapperBind.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		queryWrapperBind.eq("CODE_ID",resultCode.getId());
		CoreCodeBindInfo resultBind=coreCodeBindInfoService.getBaseMapper().selectOne(queryWrapperBind);
		log.info("根据二维码信息查询绑定关系，【{}】",JSONUtil.toJsonStr(resultBind));
		if(resultBind == null){
			return Rresult.failed("STORE_CODE_IS_EXPIRE","门店绑定二维码信息已失效!");
		}
		QueryWrapper<CoreStoreInfo> queryWrapperStore=new QueryWrapper<>();
		queryWrapperStore.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		queryWrapperStore.eq("ID",resultBind.getStoreId());
		CoreStoreInfo resultStore=coreStoreInfoService.getBaseMapper().selectOne(queryWrapperStore);
		log.info("根据绑定关系查询门店信息，【{}】",JSONUtil.toJsonStr(resultStore));
		if(resultStore == null){
			return Rresult.failed("STORE_NO_FIND","该门店不存在!");
		}
		if(resultStore.getStatus().equals("01")){
			return Rresult.failed("STORE_IS_COLSE","门店已关闭!");
		}
		if(resultStore==null){
			return Rresult.failed("CODE_QUERY_FAIL","二维码查询门店信息失败");
		}
		//查询机构信息
		CoreOrganInfo coreOrganInfo = coreOrganInfoService.getOrganInfo(resultStore.getOrganId());
		if(coreOrganInfo == null){
			return Rresult.failed("ORGAN_QUERY_FAIL","机构信息失败");
		}
		//组装返回数据
		CoreStoreResultDto coreStoreResultDto=new CoreStoreResultDto();
		coreStoreResultDto.setStoreId(resultStore.getStoreId());
		coreStoreResultDto.setStoreName(resultStore.getStoreName());
		coreStoreResultDto.setOrganId(resultStore.getOrganId());
		coreStoreResultDto.setOrganName(coreOrganInfo.getName());
		Long cardId = null;
		Long contentLibraryId = null;
		//查询门店卡片信息
		CoreStoreInfo coreStoreInfo = coreStoreInfoService.getCoreStore(resultStore.getStoreId(),resultStore.getOrganId(),null);
		//获取门店的卡片信息，若门店没有则取机构的卡片信息
		if(coreStoreInfo.getCardId() !=null){
			cardId = coreStoreInfo.getCardId();
		}else {
			cardId = coreOrganInfo.getCardId();
		}
		//获取门店的商品库信息，若门店没有则取机构的商品库信息
		if(coreStoreInfo.getContentLibraryId() !=null){
			contentLibraryId = coreStoreInfo.getContentLibraryId();
		}else {
			contentLibraryId = coreOrganInfo.getContentLibraryId();
		}
		if(cardId != null){
			//调新核心接口，根据卡片id查询卡片信息
			log.info("根据卡片id查询卡片信息入参：{}",cardId);
			Rresult<CardQueryRespDto> result = chydanNewCoreFeign.getCardInfo(cardId, SecurityConstants.FROM_IN);
			log.info("根据卡片id查询卡片信息出参：{}",result);
			if(!result.isSuccess()){
				return Rresult.failed(result.getCode(),result.getMsg());
			}
			CardQueryRespDto cardQueryRespDto = result.getData();
			CardDto cardDto = new CardDto();
			BeanUtils.copyProperties(cardQueryRespDto,cardDto);
			coreStoreResultDto.setCardDto(cardDto);
		}
		coreStoreResultDto.setContentLibraryId(contentLibraryId);
		return Rresult.ok(coreStoreResultDto);
	}

	public R<CoreStoreInfo> queryStaticStore(CoreStoreInfo coreStoreInfo){
		log.info("内部接口查询门店信息入参 {}", JSONUtil.toJsonStr(coreStoreInfo));
		if(StringUtils.isEmpty(coreStoreInfo.getStoreId())){
			R.failed(RespCode.FAIL.value(), "门店编号不能为空");
		}
		if(StringUtils.isEmpty(coreStoreInfo.getOrganId())){
			R.failed(RespCode.FAIL.value(), "机构编号不能为空");
		}
		CoreStoreInfo result=coreStoreInfoService.getCoreStore(coreStoreInfo.getStoreId(),coreStoreInfo.getOrganId(),null);
		if(result==null){
			R.failed("门店不存在！");
		}
		if(result.getStatus().equals("01")){
			R.failed("门店已经关闭！");
		}
		return R.ok(result);
	}

	public R<CoreStoreInfoRespDto> queryStoreById(CoreStoreInfoReqDto coreStoreInfo){
		log.info("内部接口查询门店信息入参 {}", JSONUtil.toJsonStr(coreStoreInfo));
		CoreStoreInfo result = coreStoreInfoService.getOne(Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(CoreStoreInfo::getId, coreStoreInfo.getId())
				.eq(CoreStoreInfo::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode()));
		if(result==null){
			R.failed("门店不存在！");
		}
		if(result.getStatus().equals("01")){
			R.failed("门店已经关闭！");
		}
		CoreStoreInfoRespDto respDto = new CoreStoreInfoRespDto();
		BeanUtils.copyProperties(result,respDto);
		return R.ok(respDto);
	}

	/**
	 * 查询机构信息
	 */
	public R queryOrganInfo(CoreOrganQueryDto queryDto){
		try {
			CoreOrganResultDto organResultDto = new CoreOrganResultDto();
			QueryWrapper organInfo = new QueryWrapper();
			organInfo.eq("type",queryDto.getUserType());
			organInfo.eq("organ_id",queryDto.getUserId());
			CoreOrganInfo coreOrganInfo = coreOrganInfoService.getOne(organInfo);
			if(null == coreOrganInfo){
				return R.failed("查询机构信息失败");
			}
			organResultDto.setOrganName(coreOrganInfo.getName());
			if("00".equals(coreOrganInfo.getUserType())){//企业
				//企业信息
				QueryWrapper organExpInfoQuery = new QueryWrapper();
				organExpInfoQuery.eq("organ_id",queryDto.getUserId());
				organExpInfoQuery.in("param_name","CorporationInfo","Consignee");
				List<CoreOrganExpandInfo> organExpInfoList = coreOrganExpandInfoMapper.selectList(organExpInfoQuery);
				if(organExpInfoList.isEmpty()){
					return R.failed("查询企业拓展信息失败");
				}
				for(CoreOrganExpandInfo organExpInfo:organExpInfoList){
					log.info("{}信息，{}",organExpInfo.getParamValue(),JSONUtil.toJsonStr(JSONUtil.toJsonStr(organExpInfo.getParamValue())));
					if("CorporationInfo".equals(organExpInfo.getParamName())){
						CorporationInfo corporationInfo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfo.getParamValue()), CorporationInfo.class);
						organResultDto.setAddress(corporationInfo.getCorAddress());
						organResultDto.setPhoneNumber(coreOrganInfo.getContactPersonPhone());
						organResultDto.setUnifiedSocialCreditCode(corporationInfo.getUnifiedSocialCreditCode());
						organResultDto.setOrganId(coreOrganInfo.getOrganId());
						organResultDto.setUserName(corporationInfo.getCorporationName());
					}else if("Consignee".equals(organExpInfo.getParamName())){
						ConsigneePo consigneePo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfo.getParamValue()), ConsigneePo.class);
						BeanUtil.copyProperties(consigneePo,organResultDto);
					}
				}
			}else{//个人
				//个人信息
				QueryWrapper organExpInfoQuery = new QueryWrapper();
				organExpInfoQuery.eq("organ_id",queryDto.getUserId());
				organExpInfoQuery.in("param_name","RetailerBussInfo","RetailerCertInfo");
				List<CoreOrganExpandInfo> organExpInfoList = coreOrganExpandInfoMapper.selectList(organExpInfoQuery);
				if(organExpInfoList.isEmpty()){
					return R.failed("查询个人拓展信息失败");
				}
				for(CoreOrganExpandInfo organExpInfo:organExpInfoList){
					log.info("{}信息，{}",organExpInfo.getParamValue(),JSONUtil.toJsonStr(JSONUtil.toJsonStr(organExpInfo.getParamValue())));
					if("RetailerBussInfo".equals(organExpInfo.getParamName())){
						RetailerBussPo retailerBussPo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfo.getParamValue()), RetailerBussPo.class);
						organResultDto.setAddress(retailerBussPo.getRetailerAddress());
						organResultDto.setPhoneNumber(coreOrganInfo.getContactPersonPhone());
						organResultDto.setUnifiedSocialCreditCode(retailerBussPo.getRetailerRegNumber());
						organResultDto.setOrganId(coreOrganInfo.getOrganId());
						organResultDto.setUserName(retailerBussPo.getRetailerName());
					}else if("RetailerCertInfo".equals(organExpInfo.getParamName())){
						RetailerCertPo retailerCertPo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfo.getParamValue()), RetailerCertPo.class);
						organResultDto.setConsigneeCredentialType(retailerCertPo.getManagerCredentialType());
						organResultDto.setConsigneeContactNumber(retailerCertPo.getManagerContactNumber());
						organResultDto.setConsigneeCredentialNumber(retailerCertPo.getManagerCredentialNumber());
						organResultDto.setConsigneeName(retailerCertPo.getManagerName());
					}
				}
			}
			return R.ok(organResultDto);
		}catch (Exception e){
			log.error("查询机构信息异常");
			return R.failed("查询机构信息异常");
		}
	}

	public R<List<MchStoreInfo>> queryStoreList(OrganInfoQueryDto req){
		List<CoreStoreInfo> storeInfos = coreStoreInfoMapper.selectList(Wrappers.lambdaQuery(CoreStoreInfo.class)
				.eq(StringUtils.isNotEmpty(req.getOrganId()), CoreStoreInfo::getOrganId, req.getOrganId())
				.eq(CoreStoreInfo::getStatus, "00")
				.eq(CoreStoreInfo::getDeletedFlag, "0")
		);
		log.info("查到的门店列表信息:{}", JSON.toJSONString(storeInfos));
		if (CollectionUtils.isNotEmpty(storeInfos)){
			ArrayList<MchStoreInfo> resList = new ArrayList<>(storeInfos.size());
			for (CoreStoreInfo storeInfo : storeInfos) {

				MchStoreInfo mchStoreInfo = BeanUtils.copyProperties(storeInfo, MchStoreInfo.class);
				resList.add(mchStoreInfo);
			}
			return R.ok(resList);
		}
		return R.ok(new ArrayList<>(0));
	}

	public List<AppliedMchInfoRespDto> queryApplyMchInfo(AppliedMchInfoReqDto reqDto) {
		List<AppliedMchInfoRespDto> respDtoList = new ArrayList<>();
		QueryWrapper qw = new QueryWrapper();
		qw.eq("type",reqDto.getUserType());
		qw.eq("acct_status","06");
		qw.le("DATE_FORMAT(created_time, '%Y%m%d')",reqDto.getQueryDate());
		List<CoreOrganInfo> coreOrganInfoList = coreOrganInfoService.list(qw);
		if(null == coreOrganInfoList || coreOrganInfoList.isEmpty()){
			return null;
		}
		for(CoreOrganInfo list:coreOrganInfoList){
			if(list.getUpdatedTime().format(DateTimeFormatter.ofPattern("yyyyMMdd")).compareTo(reqDto.getQueryDate())<0
			&& "02".equals(list.getStatus())){
				continue;
			}
			AppliedMchInfoRespDto respDto = new AppliedMchInfoRespDto();
			respDto.setUserId(list.getOrganId());
			respDto.setUserName(list.getName());
			if("M".equals(list.getType())){
				//查询商户主体名称
				CoreOrganQueryDto coreOrganQueryDto =new CoreOrganQueryDto();
				coreOrganQueryDto.setUserId(list.getOrganId());
				coreOrganQueryDto.setUserType(list.getType());
				R organInfo = queryOrganInfo(coreOrganQueryDto);
				if (organInfo.isFail() || null == organInfo.getData()) {
					return null;
				}
				CoreOrganResultDto coreOrganResultDto = (CoreOrganResultDto) organInfo.getData();
				respDto.setUserMainName(coreOrganResultDto.getUserName());
				if(reqDto.getQueryDate().equals(DateUtils.subtractDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),1,DateUtils.STYLE_YYYYMMDD))){
					//查询费率
					QueryWrapper serviceFeeWq = new QueryWrapper();
					serviceFeeWq.eq("blng_src_type","M");
					serviceFeeWq.eq("blng_src_id",list.getOrganId());
					serviceFeeWq.eq("type", CalcTypeEnum.PLAT_FEE.getCode());
					serviceFeeWq.eq("status", "00");
					serviceFeeWq.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
					List<CalcCostRule> mchCalcCostRule = calcCostRuleMapper.selectList(serviceFeeWq);
					if(!mchCalcCostRule.isEmpty()){
						respDto.setServiceFee(mchCalcCostRule.get(0).getFormula().substring(4));//服务费费率
						respDto.setRakeBackFee("0");//返佣费率
						if(mchCalcCostRule.size()>1){
							for(CalcCostRule calcCostRule:mchCalcCostRule){
								if(CalcStatusEnum.STATIC_CODE.getCode().equals(calcCostRule.getCategory())){
									respDto.setServiceFee(calcCostRule.getFormula().substring(4));//服务费费率
									respDto.setRakeBackFee("0");//返佣费率
								}
							}
						}
					}else{
						log.info("商户未配置服务费费率");
						respDto.setServiceFee("0");//服务费费率
						respDto.setRakeBackFee("0");//返佣费率
					}
				}
			}
			respDtoList.add(respDto);
		}
		return respDtoList;
	}


	public R<List<QueryStoreByMerchantRespDto>> queryStoreInfoListByOrganId(String organId){
		log.info("根据商家id查询门店列表信息");
		List<QueryStoreByMerchantRespDto> storeLists = new ArrayList<>();

		List<CoreStoreInfo> storeInfos = coreStoreInfoService.queryStoreInfoListByOrganId(organId);
		if (CollectionUtils.isNotEmpty(storeInfos)){

			storeInfos.stream()
					.filter(coreStoreInfo -> StringUtils.isNotEmpty(coreStoreInfo.getStoreId()))
					.distinct()
					.forEach(coreStoreInfo -> {
						QueryStoreByMerchantRespDto store = new QueryStoreByMerchantRespDto();
						store.setStoreId(coreStoreInfo.getStoreId());
						store.setStoreName(coreStoreInfo.getStoreName());
						storeLists.add(store);
					});
			List<QueryStoreByMerchantRespDto> list = storeLists.stream()
					.distinct()
					.collect(Collectors.toList());

			log.info("查询门店信息响应成功:{}", JSON.toJSONString(list));
			return R.ok(list);
		}else {
			//返回一个空的list

			log.info("查询门店信息响应成功,未查询到门店信息");
			return R.ok(new ArrayList<>(0));
		}
	}

	/**
	 * 批量查询门店信息
	 * @param ids
	 * @return
	 */
	public R<List<CoreStoreInfoRespDto>>getStoreList(List<String> ids){
		List<CoreStoreInfo> list = coreStoreInfoService.list(Wrappers.lambdaQuery(CoreStoreInfo.class)
				.in(CoreStoreInfo::getId,ids)
				.eq(CoreStoreInfo::getStatus,"00")
				.eq(CoreStoreInfo::getDeletedFlag,DeletedFlagEnum.DEFAULT.getCode()));
		if(CollectionUtil.isEmpty(list)){
			R.failed("门店不存在！");
		}
		List<CoreStoreInfoRespDto> respDtos = JSONUtil.toList(JSONUtil.toJsonStr(list),CoreStoreInfoRespDto.class);
		return R.ok(respDtos);
	}
}
