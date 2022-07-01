package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.codingapi.tx.annotation.TxTransaction;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.enums.credit.PlatDepositEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.QuotaChangeDto;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.*;
import com.sunyard.woopay.credit.entity.CrCustomerOperateLog;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.entity.CrUserQuotaLog;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.event.DepositPlatEventPublisher;
import com.sunyard.woopay.credit.mapper.CrUserCreditInfoMapper;
import com.sunyard.woopay.credit.service.CrCustomerOperateLogService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import com.sunyard.woopay.credit.service.CrUserQuotaLogService;
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.data.entity.RepayPlan;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:额度授信相关服务
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Slf4j
@Service
public class CreditQuotaManager {
	@Autowired
	private RiskManager riskManager;

	@Autowired
	private FunderManager funderManager;

	private final CrUserCreditInfoService crUserCreditInfoService;

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired
	private CrUserCreditInfoMapper crUserCreditInfoMapper;

	@Autowired
	private CrRepaymentPlanService crRepaymentPlanService;

	@Autowired
	private CrUserQuotaLogService crUserQuotaLogService;

	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${riskPass.merchantId}")
	private String riskPassMchId;
	@Value("${riskPass.amount}")
	private String riskPassAmount;

	@Autowired
	private DepositPlatEventPublisher depositPlatEventPublisher;


	public CreditQuotaManager(CrUserCreditInfoService crUserCreditInfoService) {
		this.crUserCreditInfoService = crUserCreditInfoService;
	}

	/**
	 * 用户授信信息查询
	 * 1.查询授信信息表
	 * 3.返回结果
	 */
	public ResponseDto userCreditQuotaQuery(CreditQuotaQueryReqDto req) {
		try{
			DevcInfo devcInfo = req.getDevcInfo();
			if (devcInfo != null) {
				devcInfo.validateParam();
			}
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			CreditQuotaQueryRespDto respDto = new CreditQuotaQueryRespDto();
			if(crUserCreditInfo==null){
				return ResponseDto.successResp(new ApiRespContentDto("NO","未查询到该用户的授信记录"));
			}
			if(!CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(crUserCreditInfo.getCreditStatus())){
				return ResponseDto.successResp(new ApiRespContentDto("NO","授信状态非最终状态"));
			}

			/*if(StringUtils.isNotEmpty(req.getOrderId()) && UserTypeEnum.CUST_TYPE.getCode().equals(req.getQueryType())){
				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(req.getOrderId());
				payOrderUpdateReqDto.setCustomerId(crUserCreditInfo.getCustomerId());
				payOrderUpdateReqDto.setCustomerName(crUserCreditInfo.getCustomerName());
				payOrderUpdateReqDto.setDevcInfo(JSONUtil.toJsonStr(req.getDevcInfo()));
				R result = woopayOrderFeign.updateById(payOrderUpdateReqDto);
				if(result.isFail()){
					return ResponseDto.failureResp(RespCode.FAIL.value(),"用户授信查询，更新订单信息失败！");
				}

				//修改内容：用户授信信息查询时，若查询授信通过，则修改订单表的应付金额为分期后的金额，及支付类型：分期付
				R res = updatePayOrderInfoBizType(req.getOrderId(),crUserCreditInfo.getUsableQuota());
				if(res.isFail()){
					return ResponseDto.failureResp(RespCode.FAIL.value(),"客户额度充足时，更新订单支付类型失败！");
				}
				PayOrderQueryInfoRespDto orderLogPay = (PayOrderQueryInfoRespDto)res.getData();
				if(!StringUtils.equals(orderLogPay.getBizType(), BizTypeEnum.STAGE.getCode())){
					respDto.setCanStage("N");
				}
			}*/
			//BeanUtils.copyProperties(crUserCreditInfo,respDto);
			//respDto.setCanStage("Y");
			respDto.setDefaultQuota(String.valueOf(crUserCreditInfo.getDefaultQuota()));
			respDto.setUsableQuota(String.valueOf(crUserCreditInfo.getUsableQuota()));
			respDto.setResult("S");
			respDto.setResultMsg("查询成功");
			return ResponseDto.successResp(respDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 查询用户授信信息
	 * @return
	 */
	public R userCreditQuery(UserCreditQueryReqDto reqDto){
		try{
			reqDto.validateParam();
			log.info("查询用户授信信息入参{}",reqDto);
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(reqDto.getQueryType(),reqDto.getUserId());
			UserCreditQueryRespDto userCreditQueryRespDto = new UserCreditQueryRespDto();
			if(crUserCreditInfo==null){
				return R.failed("未查询到用户授信信息");
			}
			BeanUtils.copyProperties(crUserCreditInfo,userCreditQueryRespDto);
			return R.ok(userCreditQueryRespDto);
		}catch (Exception e){
			log.error("查询用户授信信息失败", e);
			return R.failed("查询用户授信信息失败");
		}
	}


	//客户授信或查询授信通过时，将订单置为分期付
	public R updatePayOrderInfoBizType(String orderId , BigDecimal usableQuota) {
		//查询订单表信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(orderId);
		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(r.isFail()){
			return R.failed("订单信息查询失败！");
		}
		PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		//通过订单分期信息，判断客户额度是否充足
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			if(stageInfoDtos.size()>0){
				// TODO 营销金额需要减掉
				BigDecimal needQuato = orderLogPay.getOrderSumAmt().subtract(new BigDecimal(stageInfoDtos.get(0).getPlanRepayAmt()));
				if (usableQuota.compareTo(needQuato) >= 0) {
					//客户可用额度充足，修改订单表为分期付
					PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
					payOrderUpdateReqDto.setOrderId(orderId);
					payOrderUpdateReqDto.setBizType(BizTypeEnum.STAGE.getCode());
					payOrderUpdateReqDto.setOrderPayAmt(new BigDecimal(stageInfoDtos.get(0).getPlanRepayAmt()));
					payOrderUpdateReqDto.setPayAmt(new BigDecimal(stageInfoDtos.get(0).getPlanRepayAmt()));
					R result = woopayOrderFeign.updateById(payOrderUpdateReqDto);
					if(result.isFail()){
						return R.failed("订单信息更新失败！");
					}
					orderLogPay.setBizType(BizTypeEnum.STAGE.getCode());
				}
			}
		}
		return R.ok(orderLogPay);
	}


	/**
	 * 客户额度授信
	 * 1.查询授信信息表
	 * 2.新增授信信息表
	 * 3.调风控接口 准入
	 * 4.更新结果
	 * 5.调资金方客户授信接口
	 * 6.更新结果
	 * 7.返回结果
	 */
	public R customerCreditQuota(CustomerCreditQuotaReqDto req) {
		try{
			log.info("入参校验");
			req.validateParam();
			//返回参数
			CustomerCreditQuotaRespDto respDto = new CustomerCreditQuotaRespDto();
			//判断客户一段时间（30天）内的准入次数 排除系统异常情况
			QueryWrapper operate = new QueryWrapper();
			operate.eq("customer_id",req.getCustomerId());
			operate.eq("invoke_type",InvokeTypeEnum.ADMIN.getCode());
			operate.eq("invoke_drctn",InvokeTypeEnum.PAY_TO_RISK.getCode());
			operate.ne("resp_code","CR_SYS_RISK_ERROR");
			operate.ge("DATE_FORMAT(created_time,'%Y%m%d')",LocalDateTime.now().minus(30, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			List<CrCustomerOperateLog> customerOperateLogs = crCustomerOperateLogService.list(operate);
			if(!customerOperateLogs.isEmpty() && customerOperateLogs.size()>=3){
				log.info("该客户30天内准入次数已达到三次，不可再做准入");
				return R.failed("该客户30天内准入次数已达到三次，不可再做准入！");
			}
			log.info("根据客户号查询授信信息表");
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(UserTypeEnum.CUST_TYPE.getCode(),req.getCustomerId());
			if(creditInfo==null){
				log.info("客户授信信息不存在则新增一条记录!");
				creditInfo =crUserInfoDto(req,sequence.nextNo(),UserTypeEnum.CUST_TYPE.getCode());
				if(!crUserCreditInfoService.saveInfo(creditInfo)){
					return R.failed("登记授信信息表失败！");
				}
			}else{
				log.info("客户授信信息已存在!");
				if(CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(creditInfo.getCreditStatus())){
					log.info("该客户已授信!");
					respDto.setDefaultQuota(creditInfo.getDefaultQuota().toString());
					respDto.setUsableQuota(creditInfo.getUsableQuota().toString());
					return R.ok(respDto);
				}
			}
			log.info("更新授信状态为授信中");
			updateCrUserInfo(creditInfo, CreditStatusEnum.CREDITING.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
			//调风控接口授信
			RiskInterfaceReqDto riskInterfaceReqDto =riskInterfaceReqDto(req,"0");
			CustOperateReqDto custOperateReqDto = new CustOperateReqDto();
			custOperateReqDto.setCustomerId(req.getCustomerId());
			custOperateReqDto.setInvokeType(InvokeTypeEnum.ADMIN.getCode());
			riskInterfaceReqDto.setCustOperateReqDto(custOperateReqDto);
			log.info("调风控接口授信入参：{}",riskInterfaceReqDto);
			RiskInterfaceRespDto result = riskManager.risk(riskInterfaceReqDto);

			if(!result.getRecode().equals("00000000")){
				updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				respDto.setCanStage("N");
				return R.ok(respDto);
			}
			AccessRespDto accessRespDto = ConvertUtils.convertData(result.getData(),AccessRespDto.class);
			log.info("调风控接口授信出参：{}",accessRespDto);

			BigDecimal creditAmt = BigDecimal.ZERO;
			if(!accessRespDto.getDecisionResult().equals("1")){//1 通过 2 拒绝 3 人工（暂不输出）
				//判断是否为特定商户，如果为特定商户 为准入成功
				if(!riskPassMchId.equals(req.getMerchantId())){
					updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
					respDto.setCanStage("Y");
					return R.ok(respDto);
				}else{
					creditAmt = new BigDecimal(riskPassAmount);
				}
			}else{
				creditAmt = new BigDecimal(accessRespDto.getAdviseAmount());//授信额度
			}
			log.info("更新授信结果及授信金额");
			updateCrUserInfo(creditInfo,CreditStatusEnum.CREDITED.getCode(),creditAmt,creditAmt);

			//客户进件（资方）
			CustomerInCome customerInCome = new CustomerInCome();
			BeanUtils.copyProperties(req,customerInCome);
			customerInCome.setName(req.getCustomerName());
			customerInCome.setApplyQuota(String.valueOf(creditAmt));
			if(StringUtils.isEmpty(req.getCurrency())){
				customerInCome.setCurrency("CNY");
			}
			customerInCome.setIdType("0");
			log.info("调资方客户进件入参：{}",customerInCome);
			CustInComeRespDto custInComeRespDto = funderManager.customerIncome(customerInCome);
			log.info("调资方客户进件出参：{}",custInComeRespDto);
			if("A".equals(custInComeRespDto.getResult())){
				//todo 资方重复进件是否基于上次进件成功
				respDto.setDefaultQuota(String.valueOf(creditAmt));
				respDto.setUsableQuota(String.valueOf(creditAmt));
				updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				return R.ok(respDto);
			}
			if(null == custInComeRespDto || "F".equals(custInComeRespDto.getResult()) ){
				updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FUNDER_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
//				return R.failed("风控准入成功，通知资金方失败");
				respDto.setCanStage("Y");
				return R.ok(respDto);
			}
			log.info("更新状态为通知资金方成功");
			if(StringUtils.isNotEmpty(custInComeRespDto.getDefaultQuota())){
				creditAmt = new BigDecimal(custInComeRespDto.getDefaultQuota());
			}
			updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode(),creditAmt,creditAmt);

			//TODO 更新数据看板
			DataboradUpdateReqDto updateReqDto = new DataboradUpdateReqDto();//更新看板数据请求Dto
			DataboardCusum databoardCusum = new DataboardCusum();
			databoardCusum.setCusumCreditSuccNum(1);
			updateReqDto.setDataboardCusum(databoardCusum);
			//更新看板数据
			log.info("更新看板数据入参{}",updateReqDto);
			woopayOrderFeign.saveDataBoard(updateReqDto, SecurityConstants.FROM_IN);

			respDto.setDefaultQuota(String.valueOf(creditAmt));
			respDto.setUsableQuota(String.valueOf(creditAmt));
			return R.ok(respDto);
		}catch (Exception e){
			log.error("客户授信额度，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	public RiskInterfaceReqDto riskInterfaceReqDto(CustomerCreditQuotaReqDto req,String type){
		RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
		if("0".equals(type)){//准入
			riskInterfaceReqDto.setProdCode("WoopayAdmit");
			riskInterfaceReqDto.setScene("0");
		}else{//支用
			riskInterfaceReqDto.setProdCode("WoopayDisburse");
			riskInterfaceReqDto.setScene("2");
		}
		riskInterfaceReqDto.setRequestNo(sequence.nextNo());
		CommonDateDto commonDateDto = new CommonDateDto();
		commonDateDto.setCustomerName(req.getCustomerName());
		commonDateDto.setIdNo(req.getIdNo());
		commonDateDto.setIdType(req.getIdType());//身份证
		commonDateDto.setMobile(req.getPhoneNumber());
		riskInterfaceReqDto.setCommonData(commonDateDto);
		riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
		if(StringUtils.isNotEmpty(req.getMerchantId())){
			PersonalDataDto personalDataDto = new PersonalDataDto();
			personalDataDto.setMerchantId(req.getMerchantId());
			riskInterfaceReqDto.setPersonalData(personalDataDto);
		}
		if(StringUtils.isNotEmpty(req.getPayScenes())){
			StatDataDto statDataDto = new StatDataDto();
			statDataDto.setBizScenes(req.getPayScenes());
			riskInterfaceReqDto.setStatData(statDataDto);
		}
		return riskInterfaceReqDto;
	}
	//新增授信信息
	public CrUserCreditInfo crUserInfoDto(CustomerCreditQuotaReqDto req,String id,String type) {
		CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
		BeanUtils.copyProperties(req,crUserInfo);
		crUserInfo.setUserCreditId(id);
		crUserInfo.setType(type);
		crUserInfo.setCreditStatus(CreditStatusEnum.WAIT_CREDIT.getCode());//待授信
		crUserInfo.setUsableQuota(new BigDecimal(0.00));
		crUserInfo.setDefaultQuota(new BigDecimal(0.00));
		crUserInfo.setSpecifyQuota(new BigDecimal(0.00));
		crUserInfo.setFreezeQuota(new BigDecimal(0.00));
		crUserInfo.setOverQuota(new BigDecimal(0.00));
		return crUserInfo;
	}

	//更新授信信息
	public boolean updateCrUserInfo(CrUserCreditInfo updateCreditInfo,String status,BigDecimal defaultAmt,BigDecimal usableAmt) {
		//更新授信结果
		CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
		crUserInfo.setUserCreditId(updateCreditInfo.getUserCreditId());
		crUserInfo.setUpdatedTime(LocalDateTime.now());
		crUserInfo.setCreditStatus(status);//已授信
		if(defaultAmt.compareTo(BigDecimal.ZERO)>0){
			crUserInfo.setDefaultQuota(defaultAmt);//由风控或资方给出
		}
		if(usableAmt.compareTo(BigDecimal.ZERO)>0){
			crUserInfo.setUsableQuota(usableAmt);;//由风控或资方给出
		}
		crUserCreditInfoService.updateById(crUserInfo);
		return true;
	}
	/**
	 * 商户额度授信
	 * 1.查询授信信息表
	 * 2.返回结果
	 */
	public R merchantCreditQuota(MerchantCreditQuotaReqDto req) {
		try{
			req.validateParam();
			String MCH_TYPE = UserTypeEnum.MCH_TYPE.getCode();
			MerchantCreditQuotaRespDto respDto = new MerchantCreditQuotaRespDto();
			//根据商户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(MCH_TYPE,req.getMerchantId());
			if(creditInfo==null){
				return R.failed("未查询到商户授信信息！");
			}
			if(creditInfo.getDefaultQuota()==null){
				return R.failed("该商户无授信额度！");
			}
			respDto.setDefaultQuota(creditInfo.getDefaultQuota().toString());
			respDto.setUsableQuota(creditInfo.getUsableQuota().toString());
			if(null != creditInfo.getInvalidTime()){
				respDto.setInvalidTime(creditInfo.getInvalidTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
			}
			respDto.setCanStage("Y");
			return R.ok(respDto);
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 用户额度变更
	 * @param req
	 * @return
	 */
	@TxTransaction
	@Transactional(rollbackFor = {Exception.class} )
	public R quotaChange(QuotaChangeReqDto req) {
		try{
			req.validateParam();
			log.info("额度变更入参{}"+req);
			//额度变更日志
			UserQuotaLogReqDto userQuotaLog = new UserQuotaLogReqDto();
			BeanUtils.copyProperties(req,userQuotaLog);
			String MCH_TYPE = UserTypeEnum.MCH_TYPE.getCode();
			String CUST_TYPE = UserTypeEnum.CUST_TYPE.getCode();
			if(StringUtils.isEmpty(req.getMerchantId()) && StringUtils.isEmpty(req.getCustomerId())){
				return R.failed("客户号和商户号不能同时为空！");
			}
			//根据商户号查询授信信息表
			CrUserCreditInfo mchCreditInfo = null;
			if(StringUtils.isNotEmpty(req.getMerchantId())){
				mchCreditInfo =crUserCreditInfoService.queryUserCrInfo(MCH_TYPE,req.getMerchantId());
				if(mchCreditInfo==null){
					return R.failed("未查询到商户授信信息");
				}
				userQuotaLog.setMerchantId(mchCreditInfo.getMerchantId());
				userQuotaLog.setMerchantName(mchCreditInfo.getMerchantName());
			}
			if(!CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(mchCreditInfo.getCreditStatus())){
				return R.failed("该商户授信状态不正常，不能进行额度变更！");
			}
			CrUserCreditInfo custCreditInfo = null;
			if(StringUtils.isNotEmpty(req.getCustomerId())){
				//根据客户号查询授信信息表
				custCreditInfo =crUserCreditInfoService.queryUserCrInfo(CUST_TYPE,req.getCustomerId());
				if(custCreditInfo==null){
					return R.failed("未查询到客户授信信息");
				}
				userQuotaLog.setCustomerId(custCreditInfo.getCustomerId());
				userQuotaLog.setCustomerName(custCreditInfo.getCustomerName());
			}
			if(!CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(custCreditInfo.getCreditStatus())){
				return R.failed("该客户授信状态不正常，不能进行额度变更！");
			}
			userQuotaLog.setChangeDrctn(req.getChangeType());
			userQuotaLog.setChangeAmt(req.getChangeAmout());
			//保存额度变更日志表
			R saveRes = saveUserQuotaLog(userQuotaLog);
			if(saveRes.isFail()){
				return R.failed(RespCode.FAIL.value(),saveRes.getMsg());
			}
			switch (req.getChangeType()) {
				case "00":
					return freezeQuota(req.getChangeAmout(),mchCreditInfo);
				case "01":
					return dismissQuota(req.getChangeAmout(),mchCreditInfo);
				case "02":
					return deductQuota(req.getChangeAmout(),mchCreditInfo,custCreditInfo);
				case "03":
					return recoverQuota(req.getChangeAmout(),mchCreditInfo,custCreditInfo);
				default:
					return R.failed("错误的变更类型！");
			}
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 冻结额度
	 */
	public R freezeQuota(BigDecimal freezeAmt,CrUserCreditInfo mchCreditInfo) {
		try{
			if(null == mchCreditInfo) {
				return R.ok();
			}
			//判断商户可用额度必须大于等于冻结额度
			if(mchCreditInfo.getUsableQuota().compareTo(freezeAmt)==-1){
				return R.failed("商户可用额度不足");
			}
			QuotaChangeDto quotaChangeDto = new QuotaChangeDto();
			quotaChangeDto.setUserCreditId(mchCreditInfo.getUserCreditId());
			quotaChangeDto.setChangeAmout(freezeAmt);
			crUserCreditInfoMapper.quotaChangeByMchFreeze(quotaChangeDto);

			/*//判断客户可用额度必须大于等于冻结额度 后期修改---无需冻结客户额度
			if(custCreditInfo.getUsableQuota().compareTo(freezeAmt)==-1){
				return R.failed("客户可用");
			}
			//商户可用额度=原可用额度-冻结额度，冻结额度=原冻结额度+冻结额度
			mchCreditInfo.setUsableQuota(mchCreditInfo.getUsableQuota().subtract(freezeAmt));
			mchCreditInfo.setFreezeQuota(mchCreditInfo.getFreezeQuota().add(freezeAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户可用额度=原可用额度-冻结额度，冻结额度=原冻结额度+冻结额度 后期修改---无需冻结客户额度
			custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().subtract(freezeAmt));
			custCreditInfo.setFreezeQuota(custCreditInfo.getFreezeQuota().add(freezeAmt));
			crUserCreditInfoService.updateById(custCreditInfo);*/
			return R.ok();
		}catch (Exception e){
			log.error("冻结额度失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 解除额度冻结
	 */
	public R dismissQuota(BigDecimal dismissAmt,CrUserCreditInfo mchCreditInfo) {
		try{
			if(mchCreditInfo.getFreezeQuota().subtract(dismissAmt).compareTo(BigDecimal.ZERO)<0){
				log.info("解除额度大于冻结额度");
				return R.failed("解除额度大于冻结额度！");
			}
			if(null != mchCreditInfo) {
				QuotaChangeDto quotaChangeDto = new QuotaChangeDto();
				quotaChangeDto.setUserCreditId(mchCreditInfo.getUserCreditId());
				quotaChangeDto.setChangeAmout(dismissAmt);
				crUserCreditInfoMapper.quotaChangeByMchDismiss(quotaChangeDto);
			}
			/*//商户可用额度=原可用额度+解除冻结额度，冻结额度=原冻结额度-解除冻结额度
			mchCreditInfo.setUsableQuota(mchCreditInfo.getUsableQuota().add(dismissAmt));
			mchCreditInfo.setFreezeQuota(mchCreditInfo.getFreezeQuota().subtract(dismissAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户可用额度=原可用额度+解除冻结额度，冻结额度=原冻结额度-解除冻结额度 后期修改---无需解除冻结客户额度
			custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().add(dismissAmt));
			custCreditInfo.setFreezeQuota(custCreditInfo.getFreezeQuota().subtract(dismissAmt));
			crUserCreditInfoService.updateById(custCreditInfo);*/
			return R.ok();
		}catch (Exception e){
			log.error("冻结额度失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 扣除额度
	 */
	public R deductQuota(BigDecimal deductAmt,CrUserCreditInfo mchCreditInfo,CrUserCreditInfo custCreditInfo) {
		try{
			if(StringUtils.isNotEmpty(mchCreditInfo.getMerchantId())){
				if(mchCreditInfo.getFreezeQuota().subtract(deductAmt).compareTo(BigDecimal.ZERO)<0){
					log.info("商户扣除额度大于冻结额度");
					return R.failed("商户扣除额度大于冻结额度！");
				}
			}
			if(StringUtils.isNotEmpty(mchCreditInfo.getMerchantId())){
				if(mchCreditInfo.getUsableQuota().subtract(deductAmt).compareTo(BigDecimal.ZERO)<0){
					log.info("客户扣除额度大于可用额度");
					return R.failed("客户扣除额度大于可用额度！");
				}
			}
			if(null != mchCreditInfo) {
				QuotaChangeDto quotaChangeDtoMch = new QuotaChangeDto();
				quotaChangeDtoMch.setUserCreditId(mchCreditInfo.getUserCreditId());
				quotaChangeDtoMch.setChangeAmout(deductAmt);
				crUserCreditInfoMapper.quotaChangeByMchDeduct(quotaChangeDtoMch);
			}
			if(null != custCreditInfo) {
				QuotaChangeDto quotaChangeDtoCust = new QuotaChangeDto();
				quotaChangeDtoCust.setUserCreditId(custCreditInfo.getUserCreditId());
				quotaChangeDtoCust.setChangeAmout(deductAmt);
				crUserCreditInfoMapper.quotaChangeByCustDeduct(quotaChangeDtoCust);
			}

	/*		//商户冻结额度=原冻结额度-扣除额度
			mchCreditInfo.setFreezeQuota(mchCreditInfo.getFreezeQuota().subtract(deductAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户冻结额度=原冻结额度-扣除额度----》变更 客户可用额度=原可用额度-扣除额度
			//custCreditInfo.setFreezeQuota(custCreditInfo.getFreezeQuota().subtract(deductAmt));
			custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().subtract(deductAmt));
			crUserCreditInfoService.updateById(custCreditInfo);*/
			return R.ok();
		}catch (Exception e){
			log.error("冻结额度失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 恢复额度
	 */
	public R recoverQuota(BigDecimal recoverAmt,CrUserCreditInfo mchCreditInfo,CrUserCreditInfo custCreditInfo) {
		try{
			List<QuotaChangeDto> quotaChangeDtoList = new ArrayList<>();
			if(null != mchCreditInfo) {
				QuotaChangeDto quotaChangeDtoMch = new QuotaChangeDto();
				quotaChangeDtoMch.setUserCreditId(mchCreditInfo.getUserCreditId());
				quotaChangeDtoMch.setChangeAmout(recoverAmt);
				quotaChangeDtoList.add(quotaChangeDtoMch);
			}
			if(null != custCreditInfo) {
				QuotaChangeDto quotaChangeDtoCust = new QuotaChangeDto();
				quotaChangeDtoCust.setUserCreditId(custCreditInfo.getUserCreditId());
				quotaChangeDtoCust.setChangeAmout(recoverAmt);
				quotaChangeDtoList.add(quotaChangeDtoCust);

			}
			crUserCreditInfoMapper.quotaChangeByRecover(quotaChangeDtoList);

		/*	if(null != mchCreditInfo){
				//商户可用额度=原可用额度+恢复额度
				mchCreditInfo.setUsableQuota(mchCreditInfo.getUsableQuota().add(recoverAmt));
				crUserCreditInfoService.updateById(mchCreditInfo);
			}
			if(null != custCreditInfo){
				//客户可用额度=原可用额度+恢复额度
				custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().add(recoverAmt));
				crUserCreditInfoService.updateById(custCreditInfo);
			}*/
			return R.ok();
		}catch (Exception e){
			log.error("冻结额度失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 保存额度变更日志
	 * @param quotaLogReqDto
	 * @return
	 */
	public R saveUserQuotaLog(UserQuotaLogReqDto quotaLogReqDto){
		try {
			log.info("保存额度变更日志入参{}"+quotaLogReqDto);
			quotaLogReqDto.validateParam();
			quotaLogReqDto.setCurrency("CNY");
			List<CrUserQuotaLog> userQuotaLogList = new ArrayList<>();
			CrUserQuotaLog userQuotaLogCust = new CrUserQuotaLog();
			CrUserQuotaLog userQuotaLogMch = new CrUserQuotaLog();
			if(StringUtils.isNotEmpty(quotaLogReqDto.getMerchantId())){
				log.info("保存商户额度变更日志");
				BeanUtils.copyProperties(quotaLogReqDto,userQuotaLogMch);
				userQuotaLogMch.setUserType("M");
				userQuotaLogMch.setUserId(quotaLogReqDto.getMerchantId());
				userQuotaLogMch.setUserName(quotaLogReqDto.getMerchantName());
				userQuotaLogMch.setChangeDate(LocalDateTime.now());
				userQuotaLogList.add(userQuotaLogMch);
			}
			if(QuotaChangeEnum.DEDUCT.getCode().equals(quotaLogReqDto.getChangeDrctn())
					|| QuotaChangeEnum.RECOVER.getCode().equals(quotaLogReqDto.getChangeDrctn())){
				if(StringUtils.isNotEmpty(quotaLogReqDto.getCustomerId())){
					log.info("保存客户额度变更日志");
					BeanUtils.copyProperties(quotaLogReqDto,userQuotaLogCust);
					userQuotaLogCust.setUserType("C");
					userQuotaLogCust.setUserId(quotaLogReqDto.getCustomerId());
					userQuotaLogCust.setUserName(quotaLogReqDto.getCustomerName());
					userQuotaLogCust.setChangeDate(LocalDateTime.now());
					userQuotaLogList.add(userQuotaLogCust);
				}
			}
			crUserQuotaLogService.saveBatch(userQuotaLogList);
//			//todo 更新商户资产看板
//			DataboradUpdateReqDto updateReqDto = new DataboradUpdateReqDto();//更新看板数据请求Dto
//			List<DataboardMchDetail> mchDetailList = new ArrayList<>();
//			DataboardMchDetail databoardMchDetail = new DataboardMchDetail();
//			QueryWrapper qw = new QueryWrapper();
//			qw.eq("type","M");
//			qw.eq("merchant_id",quotaLogReqDto.getMerchantId());
//			CrUserCreditInfo crUserCreditInfo = crUserCreditInfoService.getOne(qw);
//			databoardMchDetail.setMerchantId(quotaLogReqDto.getMerchantId());
//			databoardMchDetail.setUsableQuota(crUserCreditInfo.getUsableQuota());
//			databoardMchDetail.setDefaultQuota(crUserCreditInfo.getDefaultQuota());
//			databoardMchDetail.setInvalidTime(crUserCreditInfo.getInvalidTime());
//			mchDetailList.add(databoardMchDetail);
//			updateReqDto.setDataboardMchDetail(mchDetailList);
//			//更新看板数据
//			log.info("更新看板数据入参{}",updateReqDto);
//			woopayOrderFeign.saveDataBoard(updateReqDto, SecurityConstants.FROM_IN);
			return R.ok();
		} catch (Exception e) {
			log.error("保存额度变更日志失败！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 *客户借款申请
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R borrowApply(CustBorrowApplyReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			reqDto.getDevcInfo().validateParam();
			log.info("客户借款申请入参{}"+reqDto);
			//判断客户号是否已经做过授信
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("customer_id",reqDto.getCustomerId());
			CrUserCreditInfo crUserCreditInfo = crUserCreditInfoService.getOne(wrapper);
			if(null == crUserCreditInfo){
				return R.failed("该客户未做授信，无法申请借款");
			}
			//冻结额度
			/*QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(reqDto.getCustomerId());
			quotaChangeReqDto.setMerchantId(reqDto.getMerchantId());
			quotaChangeReqDto.setChangeType(QuotaChangeEnum.FREEZE.getCode());
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getBorrowAmt()));
			R result = quotaChange(quotaChangeReqDto);
			log.info("冻结额度出参：{}",result);
			if(result.isFail()){
				throw new CreditException(CreditError.FREEZE_QUOTA_FAILD);
			}*/
			CustBorrowApply custBorrowApply = new CustBorrowApply();
			if(StringUtils.isEmpty(reqDto.getCurrency())){
				custBorrowApply.setCurrency("CNY");
			}
			BeanUtils.copyProperties(reqDto,custBorrowApply);
			//订单信息
			OrderInfoDto orderInfoDto= new OrderInfoDto();
			BeanUtils.copyProperties(reqDto.getOrderInfo(),orderInfoDto);
			orderInfoDto.setCreatedTime(DateUtils.yy_MM_ddToyyMMdd(reqDto.getOrderInfo().getCreatedTime()));
			custBorrowApply.setOrderInfo(orderInfoDto);
			String scenesInfo = reqDto.getScenesInfo();
			if(null != scenesInfo){
				ScenesInfo scenesInfoDto = JSONUtil.toBean(scenesInfo,ScenesInfo.class);
				custBorrowApply.setScenesInfo(scenesInfoDto);
			}
			log.info("客户借款申请入参：{}",custBorrowApply);
			FunderInterDto funderInterDto = new FunderInterDto();
			funderInterDto.setCustBorrowApply(custBorrowApply);
			ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
			log.info("客户借款申请出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				throw new CreditException(CreditError.BORROW_APPLY_FAILD);
			}

			// 添加借款申请事件
			depositPlatEventPublisher.publish(DepositDTO.builder()
					.orderId(reqDto.getOrderId())
					.changeType(PlatDepositEnum.BORROW.getCode())
					.amt(new BigDecimal(reqDto.getBorrowAmt())).build());

			return R.ok();
		} catch (Exception e) {
			log.error("向资方申请放款异常", e);
			throw new CreditException("",e.getMessage());
		}
	}


	/**
	 * 判断额度是否足够及是否存在逾期订单
	 * 1.查询支付订单信息
	 * 2.查询商户授信额度和客户授信额度
	 * 3.比较额度，额度充足则客分期，否则全额
	 */
	public ResponseDto quatoIsEnough(QuatoIsEnoughReqDto reqDto) {
		log.info("开始判断该订单额度是否足够：{}",reqDto);
	/*	QuatoIsEnoughRespDto respDto = new QuatoIsEnoughRespDto();*/
		//查询订单表信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqDto.getOrderId());
		R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(r.isFail()){
			return ResponseDto.failureResp(BizDealError.ORDER_QUERY_ERROR.getCode(),BizDealError.ORDER_QUERY_ERROR.getMsg());
		}
		PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);

		//新需求--若该客户存在已逾期订单，则返回全额支付 by xiangli
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("customer_id",orderLogPay.getCustomerId());
		queryWrapper.eq("repay_status", CreditRepayStatusEnum.OVERDUE.getCode());
		List<RepayPlan> repayPlanList = crRepaymentPlanService.list(queryWrapper);
		if(!repayPlanList.isEmpty()){
			log.info("存在逾期订单，需全额支付！");
			//respDto.setCanStage("N");
			//return R.ok(respDto);
			return ResponseDto.failureResp(BizDealError.CR_ALL_IS_EXIST_OVERDUE.getCode(),BizDealError.CR_ALL_IS_EXIST_OVERDUE.getMsg());
		}
		//取借款总金额
		BigDecimal repayAmt = new BigDecimal(0);
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			// 首付
			CaclStageRuleRespDto.RepayListDto repayListDto = stageInfoDtos.get(0);
			// 计算借款总金额
			repayAmt = orderLogPay.getOrderSumAmt().subtract(new BigDecimal(repayListDto.getPlanRepayAmt()));
		}else {
			return ResponseDto.failureResp(BizDealError.CR_STAGE_IS_NULL.getCode(), BizDealError.CR_STAGE_IS_NULL.getMsg());
		}
		log.info("该订单借款总金额：{}",repayAmt);
		//客户授信额度判断
		CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(UserTypeEnum.CUST_TYPE.getCode(),orderLogPay.getCustomerId());
		log.info("该客户的额度信息：{}",crUserCreditInfo);
		if(crUserCreditInfo!=null && crUserCreditInfo.getUsableQuota().compareTo(repayAmt) >= 0){
			//respDto.setCanStage("Y");
			return ResponseDto.successResp(new ApiRespContentDto("S","额度足够"));
		}else {
			return ResponseDto.failureResp(BizDealError.CR_ALL_QUOTA_NO_ENOUGH.getCode(),BizDealError.CR_ALL_QUOTA_NO_ENOUGH.getMsg());
			//respDto.setCanStage("N");
		}
		//return R.ok(respDto);
	}



	/**
	 * 可支付时更新订单信息
	 * @return
	 */
	public R updateOrderInfoBeforePay(UpdateOrderInfoBeforePayReqDto reqDto){
		try {
			log.info("开始该订单的资方申请借款：{}",reqDto);
			UpdateOrderInfoBeforePayRespDto respDto = new UpdateOrderInfoBeforePayRespDto();
			//查询订单表信息
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(reqDto.getOrderId());
			R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
			if(r.isFail()){
				return R.failed("订单信息查询失败！");
			}
			if(reqDto.getCanStage().equals("N")){
				log.info("全额付则更新ip及设备信息");
				//更新订单表
				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(reqDto.getOrderId());
				payOrderUpdateReqDto.setDevcInfo(reqDto.getDevcInfo());
				R result = woopayOrderFeign.updateById(payOrderUpdateReqDto);
				if(result.isFail()){
					return R.failed("订单信息更新失败！");
				}
				return R.ok();
			}

			log.info("分期付则向资方申请借款");
			PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
			// 计算借款总金额
			BigDecimal repayAmt = orderLogPay.getOrderSumAmt().subtract(reqDto.getOrderPayAmt());
			log.info("该订单借款总金额：{}",repayAmt);

			CustBorrowApplyReqDto custBorrowApplyReqDto = new CustBorrowApplyReqDto();
			BeanUtils.copyProperties(orderLogPay,custBorrowApplyReqDto);
			//设备信息
			AntifraudDataDto antifraudDataDto = JSONUtil.toBean(reqDto.getDevcInfo(),AntifraudDataDto.class);
			custBorrowApplyReqDto.setDevcInfo(antifraudDataDto);
			custBorrowApplyReqDto.setBorrowAmt(repayAmt.toString());
			//场景信息
			ScenesInfo scenesInfo = new ScenesInfo();
			scenesInfo.setStoreId(orderLogPay.getStoreId());//门店编号
			scenesInfo.setStoreName(orderLogPay.getStoreName());//门店名称
			custBorrowApplyReqDto.setScenesInfo(JSONUtil.toJsonStr(scenesInfo));
			//订单信息
			OrderInfoDto orderInfoDto = new OrderInfoDto();
			BeanUtils.copyProperties(orderLogPay,orderInfoDto);
			orderInfoDto.setSumAmt(orderLogPay.getOrderSumAmt().toString());
			orderInfoDto.setCreatedTime(orderLogPay.getCreatedTime());
			custBorrowApplyReqDto.setOrderInfo(orderInfoDto);
			log.info("客户借款申请入参：{}",custBorrowApplyReqDto);
			R resultRespDto = borrowApply(custBorrowApplyReqDto);
			log.info("客户借款申请出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.isFail())){
				return R.failed("客户借款申请失败！");
			}else {
				respDto.setCanStage("Y");
				//更新订单表
				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(reqDto.getOrderId());
				payOrderUpdateReqDto.setBizType(BizTypeEnum.STAGE.getCode());
				payOrderUpdateReqDto.setOrderPayAmt(reqDto.getOrderPayAmt());
				payOrderUpdateReqDto.setPayAmt(reqDto.getOrderPayAmt());
				payOrderUpdateReqDto.setDevcInfo(reqDto.getDevcInfo());
				R result = woopayOrderFeign.updateById(payOrderUpdateReqDto);
				if(result.isFail()){
					return R.failed("订单信息更新失败！");
				}
			}
			return R.ok(respDto);
		} catch (Exception e) {
			log.info("资方申请借款失败",e);
			return R.failed("客户借款申请失败！");
		}
	}


	/**
	 * 借款申请取消通知
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class})
	public R borrowCancel(CustBorrowCancelReqDto reqDto) {
		try {
			log.info("开始借款申请取消通知：{}",reqDto);
			log.info("借款申请取消通知入参：{}",reqDto.getOrderId());
			FunderInterDto funderInterDto = new FunderInterDto();
			CustBorrowCancel custBorrowCancel = new CustBorrowCancel();
			custBorrowCancel.setOrderId(reqDto.getOrderId());
			funderInterDto.setCustBorrowCancel(custBorrowCancel);
			ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
			log.info("借款申请取消通知出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				throw new CreditException(CreditError.NOTIFY_FUNDER_FAILD);
			}


			// 添加借款申请取消事件
			depositPlatEventPublisher.publish(DepositDTO.builder()
					.orderId(reqDto.getOrderId())
					.changeType(PlatDepositEnum.BORROW_CANCEL.getCode()).build());

			return R.ok();
		} catch (Exception e) {
			log.info("借款申请取消通知失败",e);
			return R.failed("借款申请取消通知失败！");
		}
	}


	/**
	 * 客户授信查询--提供给客户信息查询接口
	 * @param req
	 * @return
	 */
	public ResponseDto customerCreditQuery(CreditQuotaQueryReqDto req) {
		try{
			DevcInfo devcInfo = req.getDevcInfo();
			if (devcInfo != null) {
				devcInfo.validateParam();
			}
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			CreditQuotaQueryRespDto respDto = new CreditQuotaQueryRespDto();
			if(crUserCreditInfo==null){
				return ResponseDto.successResp(new ApiRespContentDto("NO","未查询到该用户的授信记录"));
			}
			if(!CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(crUserCreditInfo.getCreditStatus())){
				return ResponseDto.successResp(new ApiRespContentDto(crUserCreditInfo.getCreditStatus(),"授信状态非最终状态"));
			}

			respDto.setDefaultQuota(String.valueOf(crUserCreditInfo.getDefaultQuota()));
			respDto.setUsableQuota(String.valueOf(crUserCreditInfo.getUsableQuota()));
			respDto.setResult("S");
			respDto.setResultMsg("查询成功");
			return ResponseDto.successResp(respDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

}