package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.*;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Description:额度授信相关服务
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Slf4j
@Service
@AllArgsConstructor
public class CreditQuotaManager {
	@Autowired
	private RiskManager riskManager;

	@Autowired
	private FunderManager funderManager;

	private final CrUserCreditInfoService crUserCreditInfoService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	/**
	 * 用户授信信息查询
	 * 1.查询授信信息表
	 * 3.返回结果
	 */
	public ResponseDto userCreditQuotaQuery(CreditQuotaQueryReqDto req) {
		try{
			req.validateParam();
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			CreditQuotaQueryRespDto respDto = new CreditQuotaQueryRespDto();
			if(crUserCreditInfo==null){
				return ResponseDto.successResp(new ApiRespContentDto("F","未查询到该用户的授信记录"));
			}
			BeanUtils.copyProperties(crUserCreditInfo,respDto);
			respDto.setDefaultQuota(String.valueOf(crUserCreditInfo.getDefaultQuota()));
			respDto.setSpecifyQuota(String.valueOf(crUserCreditInfo.getSpecifyQuota()));
			respDto.setUsableQuota(String.valueOf(crUserCreditInfo.getUsableQuota()));
			respDto.setOverQuota(String.valueOf(crUserCreditInfo.getOverQuota()));
			respDto.setCreditTime(String.valueOf(crUserCreditInfo.getCreditTime()));
			respDto.setEffectTime(String.valueOf(crUserCreditInfo.getEffectTime()));
			respDto.setInvalidTime(String.valueOf(crUserCreditInfo.getInvalidTime()));
			respDto.setCreatedTime(String.valueOf(crUserCreditInfo.getCreatedTime()));
			respDto.setUpdatedTime(String.valueOf(crUserCreditInfo.getUpdatedTime()));
			respDto.setResult("S");
			respDto.setResultMsg("查询成功");
			return ResponseDto.successResp(respDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 客户额度授信
	 * 1.查询授信信息表
	 * 2.新增授信信息表
	 * 3.调风控接口 准入
	 * 4.调资金方接口
	 * 5.更新风控结果
	 * 6.调授信额度通知资方服务
	 * 7.返回结果
	 */
	public R customerCreditQuota(CustomerCreditQuotaReqDto req) {
		try{
 			req.validateParam();
			String CUST_TYPE = CreditStatusEnum.CUST_TYPE.getCode();
			CustomerCreditQuotaRespDto respDto = new CustomerCreditQuotaRespDto();
			CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
			BigDecimal usedQuota = new BigDecimal(0.00);//已用额度
			//根据客户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(CUST_TYPE,req.getCustomerId());
			if(creditInfo==null){
				BeanUtils.copyProperties(req,crUserInfo);
				saveCrUserInfo(crUserInfo,CUST_TYPE);
			}else{
				BeanUtils.copyProperties(creditInfo,crUserInfo);
				usedQuota = creditInfo.getDefaultQuota().subtract(creditInfo.getUsableQuota());
			}
			//更新授信状态为授信中
			updateCrUserInfo(crUserInfo, CreditStatusEnum.CREDITING.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
			//风控
			RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
			riskInterfaceReqDto.setProdCode("WoopayAdmit");
			riskInterfaceReqDto.setScene("0");
			riskInterfaceReqDto.setRequestNo(sequence.nextNo());
			CommonDateDto commonDateDto = new CommonDateDto();
			commonDateDto.setCustomerName(req.getCustomerName());
			commonDateDto.setIdNo(req.getIdNo());
			commonDateDto.setIdType(req.getIdType());//身份证
			commonDateDto.setMobile(req.getPhoneNumber());
			riskInterfaceReqDto.setCommonData(commonDateDto);
			riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
			//调风控接口授信
			RiskInterfaceRespDto result = riskManager.risk(riskInterfaceReqDto);
			//TODO 风控接口返回拒绝 先不进行风控结果判断
//			if(result == null || !result.getRecode().equals("00000000")){
//				updateCrUserInfo(crUserInfo,CreditStatusEnum.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
//				return R.failed(respDto,"风控准入未通过");
//			}
			//返回参数
			ObjectMapper oj = new ObjectMapper();
			AccessRespDto accessRespDto =oj.convertValue(result.getData(),AccessRespDto.class);
//			if(!accessRespDto.getDecisionResult().equals("1")){//1 通过 2 拒绝 3 人工（暂不输出）
//				updateCrUserInfo(crUserInfo,CreditStatusEnum.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
//				return R.failed(respDto,"接入风控成功，风控结果为{}"+accessRespDto.getDecisionResult());
//			}
			accessRespDto.setAdviseAmount("2000.00");
			BigDecimal creditAmt = new BigDecimal(accessRespDto.getAdviseAmount());//授信额度
			BigDecimal usableAmt = creditAmt.subtract(usedQuota);//可用额度
			//更新授信结果 -已授信
			updateCrUserInfo(crUserInfo,CreditStatusEnum.CREDITED.getCode(),creditAmt,usableAmt);

			//客户进件（资方）
			CustomerInCome customerInCome = new CustomerInCome();
			BeanUtils.copyProperties(req,customerInCome);
			customerInCome.setName(req.getCustomerName());
			customerInCome.setApplyQuota(String.valueOf(creditAmt));
			CustInComeRespDto custInComeRespDto = funderManager.customerIncome(customerInCome);
			if("F".equals(custInComeRespDto.getResult())){
				updateCrUserInfo(crUserInfo,CreditStatusEnum.CREDIT_FUNDER_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				return R.failed(respDto,"授信成功，通知资金方失败");
			}
			if(null != custInComeRespDto.getDefaultQuota()){
				usableAmt = new BigDecimal(custInComeRespDto.getDefaultQuota()).subtract(usedQuota);
			}
			//授信额度小于已使用额度 授信失败
			if(usableAmt.compareTo(new BigDecimal(0.00)) == -1){
				return R.failed(respDto,"授信失败，授信额度小于已使用额度");
			}
			if(null != custInComeRespDto.getDefaultQuota()){
				updateCrUserInfo(crUserInfo,CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode(),new BigDecimal(custInComeRespDto.getDefaultQuota()),usableAmt);
			}else{
				updateCrUserInfo(crUserInfo,CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode(),creditAmt,usableAmt);
			}
			respDto.setUsableAmt(String.valueOf(usableAmt));
			return R.ok(respDto);
		}catch (Exception e){
			log.error("客户授信额度，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	//新增授信信息
	public boolean saveCrUserInfo(CrUserCreditInfo req,String type) {
		CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
		BeanUtils.copyProperties(req,crUserInfo);
		crUserInfo.setType(type);
		crUserInfo.setCreditStatus(ParamResolver.getStr("WAIT_CREDIT"));//待授信
		crUserInfo.setFreezeQuota(new BigDecimal(0.00));
		crUserInfo.setOverQuota(new BigDecimal(0.00));
		crUserCreditInfoService.saveInfo(crUserInfo);
		return true;
	}

	//更新授信信息
	public boolean updateCrUserInfo(CrUserCreditInfo crUserInfo,String status,BigDecimal defaultAmt,BigDecimal usableAmt) {
		//更新授信结果
		crUserInfo.setCreditTime(LocalDateTime.now());
		crUserInfo.setCreditStatus(status);//已授信
		crUserInfo.setDefaultQuota(defaultAmt);//由风控或资方给出
		crUserInfo.setUsableQuota(usableAmt);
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
			String MCH_TYPE = ParamResolver.getStr("MCH_TYPE");
			MerchantCreditQuotaRespDto respDto = new MerchantCreditQuotaRespDto();
			//根据商户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(MCH_TYPE,req.getMerchantId());
			if(creditInfo==null){
				return R.failed("未查询到商户授信信息！");
			}
			if(creditInfo.getDefaultQuota()==null){
				return R.failed("该商户无授信额度！");
			}
			respDto.setCreditQuota(creditInfo.getDefaultQuota().toString());
			return R.ok(respDto);
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 额度变更
	 */
	public R quotaChange(QuotaChangeReqDto req) {
		try{
			req.validateParam();
			String MCH_TYPE = ParamResolver.getStr("MCH_TYPE");
			String CUST_TYPE = ParamResolver.getStr("CUST_TYPE");
			//根据商户号查询授信信息表
			CrUserCreditInfo mchCreditInfo =crUserCreditInfoService.queryUserCrInfo(MCH_TYPE,req.getMerchantId());
			if(mchCreditInfo==null){
				return R.failed("未查询到商户授信信息");
			}
			//根据客户号查询授信信息表
			CrUserCreditInfo custCreditInfo =crUserCreditInfoService.queryUserCrInfo(CUST_TYPE,req.getCustomerId());
			if(custCreditInfo==null){
				return R.failed("未查询到客户授信信息");
			}
			switch (req.getChangeType()) {
				case "00":
					return freezeQuota(req.getChangeAmout(),mchCreditInfo,custCreditInfo);
				case "01":
					return dismissQuota(req.getChangeAmout(),mchCreditInfo,custCreditInfo);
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
	public R freezeQuota(BigDecimal freezeAmt,CrUserCreditInfo mchCreditInfo,CrUserCreditInfo custCreditInfo) {
		try{
			//判断商户可用额度必须大于等于冻结额度
			if(mchCreditInfo.getUsableQuota().compareTo(freezeAmt)==-1){
				return R.failed("商户可用额度不足");
			}
			//判断客户可用额度必须大于等于冻结额度
			if(custCreditInfo.getUsableQuota().compareTo(freezeAmt)==-1){
				return R.failed("客户可用额度不足");
			}
			//商户可用额度=原可用额度-冻结额度，冻结额度=原冻结额度+冻结额度
			mchCreditInfo.setUsableQuota(mchCreditInfo.getUsableQuota().subtract(freezeAmt));
			mchCreditInfo.setFreezeQuota(mchCreditInfo.getFreezeQuota().add(freezeAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户可用额度=原可用额度-冻结额度，冻结额度=原冻结额度+冻结额度
			custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().subtract(freezeAmt));
			custCreditInfo.setFreezeQuota(custCreditInfo.getFreezeQuota().add(freezeAmt));
			crUserCreditInfoService.updateById(custCreditInfo);
			return R.ok();
		}catch (Exception e){
			log.error("冻结额度失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 解除额度冻结
	 */
	public R dismissQuota(BigDecimal dismissAmt,CrUserCreditInfo mchCreditInfo,CrUserCreditInfo custCreditInfo) {
		try{
			//商户可用额度=原可用额度+解除冻结额度，冻结额度=原冻结额度-解除冻结额度
			mchCreditInfo.setUsableQuota(mchCreditInfo.getUsableQuota().add(dismissAmt));
			mchCreditInfo.setFreezeQuota(mchCreditInfo.getFreezeQuota().subtract(dismissAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户可用额度=原可用额度+解除冻结额度，冻结额度=原冻结额度-解除冻结额度
			custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().add(dismissAmt));
			custCreditInfo.setFreezeQuota(custCreditInfo.getFreezeQuota().subtract(dismissAmt));
			crUserCreditInfoService.updateById(custCreditInfo);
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
			if(mchCreditInfo.getFreezeQuota().subtract(deductAmt).compareTo(BigDecimal.ZERO)<0){
				return R.failed("扣除额度大于冻结额度！");
			}
			//商户冻结额度=原冻结额度-扣除额度
			mchCreditInfo.setFreezeQuota(mchCreditInfo.getFreezeQuota().subtract(deductAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户冻结额度=原冻结额度-扣除额度
			custCreditInfo.setFreezeQuota(custCreditInfo.getFreezeQuota().subtract(deductAmt));
			crUserCreditInfoService.updateById(custCreditInfo);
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
			//商户可用额度=原可用额度+恢复额度
			mchCreditInfo.setUsableQuota(mchCreditInfo.getUsableQuota().add(recoverAmt));
			crUserCreditInfoService.updateById(mchCreditInfo);
			//客户可用额度=原可用额度+恢复额度
			custCreditInfo.setUsableQuota(custCreditInfo.getUsableQuota().add(recoverAmt));
			crUserCreditInfoService.updateById(custCreditInfo);
			return R.ok();
		}catch (Exception e){
			log.error("冻结额度失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 *客户借款申请
	 * @param reqDto
	 * @return
	 */
	public R makeLoan(CustBorrowApplyReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			CustBorrowApply custBorrowApply = new CustBorrowApply();
			BeanUtils.copyProperties(reqDto,custBorrowApply);
			String deviceInfo = reqDto.getDevcInfo();
			if(null != deviceInfo){
				AntifraudDataDto antifraudDataDto = JSONUtil.toBean(deviceInfo,AntifraudDataDto.class);
				custBorrowApply.setDevcInfo(antifraudDataDto);
			}
			//todo 对接资方
			ResultRespDto resultRespDto = funderManager.custBorrowApply(custBorrowApply);
			if("F".equals(resultRespDto.getResult())){
				return R.failed("客户借款申请失败");
			}
			//冻结额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(reqDto.getCustomerId());
			quotaChangeReqDto.setMerchantId(reqDto.getMerchantId());
			quotaChangeReqDto.setChangeType("00");
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getBorrowAmt()));
			R result = quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				return R.failed("客户借款申请成功后冻结额度失败");
			}
			return R.ok();
		} catch (Exception e) {
			log.info("向资方申请放款异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

}
