package com.sunyard.woopay.credit.manager;

import cn.hutool.core.util.StrUtil;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.MerchantCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.credit.dto.resp.AccessRespDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerCreditQuotaRespDto;
import com.sunyard.woopay.credit.dto.resp.MerchantCreditQuotaRespDto;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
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

	/**
	 * 用户授信信息查询
	 * 1.查询授信信息表
	 * 2.调风控接口（待定）
	 * 3.返回结果
	 */
	public ResponseDto userCreditQuotaQuery(CreditQuotaQueryReqDto req) {
		try{
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			CreditQuotaQueryRespDto respDto = new CreditQuotaQueryRespDto();
			if(crUserCreditInfo==null){
				return ResponseDto.successResp(new ApiRespContentDto("F","未查询到该用户的授信记录"));
			}
			//todo 调风控接口获取风控结果

			//必须是客户，额度申请必须是通过，比如存在订单号才有值,是-Y,否-N
			if(req.getQueryType().equals(ParamResolver.getStr("CUST_TYPE"))&& StrUtil.isNotEmpty(req.getOrderId())
			&&(crUserCreditInfo.getUsableQuota().compareTo(new BigDecimal(0))==1)){
				respDto.setCanStage("Y");
			}

			respDto.setUsableQuota(crUserCreditInfo.getUsableQuota().toString());
			respDto.setDefaultQuota(crUserCreditInfo.getDefaultQuota().toString());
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
			String CUST_TYPE = ParamResolver.getStr("");
			CustomerCreditQuotaRespDto respDto = new CustomerCreditQuotaRespDto();
			CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
			//根据客户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(CUST_TYPE,req.getCustomerId());
			if(creditInfo==null){
				BeanUtils.copyProperties(req,crUserInfo);
				saveCrUserInfo(crUserInfo,CUST_TYPE);
			}else{
				BeanUtils.copyProperties(creditInfo,crUserInfo);
			}
			//调风控接口授信
			R result = riskManager.access(crUserInfo,req);
			if(!result.isSuccess()){
				updateCrUserInfo(crUserInfo,"CREDIT_FAILD",new BigDecimal(0.00));
				respDto.setDecisionResult("2");//授信失败
				return R.failed(respDto,result.getMsg());
			}

			ObjectMapper oj = new ObjectMapper();
			AccessRespDto accessRespDto =oj.convertValue(result.getData(),AccessRespDto.class);
			if(!accessRespDto.getDecisionResult().equals("1")){//1 通过 2 拒绝 3 人工（暂不输出）
				updateCrUserInfo(crUserInfo,"CREDIT_FAILD",new BigDecimal(0.00));
				respDto.setDecisionResult(accessRespDto.getDecisionResult());//1 成功 2 失败 3 人工
				return R.failed(respDto,"风控准入未通过");
			}

			//todo 调风控进行评分处理 评分接口及规则待定
			BigDecimal creditAmt = new BigDecimal(10001);

			respDto.setDecisionResult(accessRespDto.getDecisionResult());//1 成功 2 失败 3 人工
			respDto.setCreditQuota(creditAmt.toString());

			//额度变动通知资金方
			R result1 = funderManager.quotaNotifyFunder(creditInfo,creditAmt);
			if(result1.isFail()){
				updateCrUserInfo(crUserInfo,"FUNDER_FAILD",creditAmt);
				return R.failed(respDto,"授信成功，通知资金方失败");
			}
			updateCrUserInfo(crUserInfo,"CREDITED",creditAmt);
			return R.ok(respDto);
		}catch (Exception e){
			log.error("客户授信额度，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}
	/**
	 * 商户额度授信
	 * 1.查询授信信息表
	 * 2.新增授信信息表
	 * 3.调资金方接口
	 * 4.更新风控结果
	 * 5.调授信额度通知资方服务
	 * 6.返回结果
	 */
	public R merchantCreditQuota(MerchantCreditQuotaReqDto req) {
		try{
			String MCH_TYPE = ParamResolver.getStr("MCH_TYPE");
			MerchantCreditQuotaRespDto respDto = new MerchantCreditQuotaRespDto();
			CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
			//根据商户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(MCH_TYPE,req.getMerchantId());
			if(creditInfo==null){
				BeanUtils.copyProperties(req,crUserInfo);
				saveCrUserInfo(crUserInfo,MCH_TYPE);
			}else{
				BeanUtils.copyProperties(creditInfo,crUserInfo);
			}

			//todo 查数据库获取授信金额
			BigDecimal creditAmt = new BigDecimal(1000);

			respDto.setDecisionResult("1");//1 成功 2 失败 3 人工
			respDto.setCreditQuota(creditAmt.toString());

			//额度变动通知资金方
			R result1 = funderManager.quotaNotifyFunder(crUserInfo,creditAmt);
			if(result1.isFail()){
				updateCrUserInfo(creditInfo,"FUNDER_FAILD",creditAmt);
				return R.failed(respDto,"授信成功，通知资金方失败");
			}
			updateCrUserInfo(creditInfo,"CREDITED",creditAmt);
			return R.ok(respDto);
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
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
	public boolean updateCrUserInfo(CrUserCreditInfo crUserInfo,String status,BigDecimal creditAmt) {
		//更新授信结果
		crUserInfo.setCreditTime(LocalDateTime.now());
		crUserInfo.setCreditStatus(ParamResolver.getStr(status));//已授信
		crUserInfo.setDefaultQuota(creditAmt);//由风控给出
		crUserInfo.setUsableQuota(creditAmt);
		crUserCreditInfoService.updateById(crUserInfo);
		return true;
	}
	/**
	 * 额度变更
	 */
	public R quotaChange(QuotaChangeReqDto req) {
		try{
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
}
