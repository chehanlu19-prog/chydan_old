package com.sunyard.woopay.credit.manager;

import cn.hutool.core.util.StrUtil;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerOrderRiskRespDto;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	private final CrUserCreditInfoService crUserCreditInfoService;
	/**
	 * 用户授信信息查询
	 * 1.查询授信信息表
	 * 2.调风控接口（待定）
	 * 3.返回结果
	 */
	public ResponseDto userCreditQuotaQuery(CreditQuotaQueryReqDto req) {
		try{
			log.info("req:{}",req);
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			log.info("crUserCreditInfo:{}",crUserCreditInfo);
			CreditQuotaQueryRespDto creditQuotaQueryRespDto = new CreditQuotaQueryRespDto();

			if(crUserCreditInfo==null){
				return ResponseDto.successResp("F","未查询到该用户的授信记录","");
			}
			//todo 调风控接口获取风控结果

			//必须是客户，额度申请必须是通过，比如存在订单号才有值,是-Y,否-N
			if(req.getQueryType().equals("C")&& StrUtil.isNotEmpty(req.getOrderId())
			&&(crUserCreditInfo.getUsableQuota().compareTo(new BigDecimal(0))==1)){
				creditQuotaQueryRespDto.setCanStage("Y");
			}
			creditQuotaQueryRespDto.setDefaultQuota(crUserCreditInfo.getDefaultQuota().toString());
			creditQuotaQueryRespDto.setUsableQuota(crUserCreditInfo.getUsableQuota().toString());
			return ResponseDto.successResp("S","查询成功",creditQuotaQueryRespDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 客户额度授信
	 * 1.查询授信信息表
	 * 2.新增授信信息表
	 * 3.调风控接口
	 * 4.更新风控结果
	 * 5.调授信额度通知资方服务
	 * 6.返回结果
	 */
	public R customerCreditQuota(CustomerCreditQuotaReqDto req) {
		try{
			//根据客户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo("C",req.getCustomerId());
			if(creditInfo!=null){
				return R.failed("","客户已授信");
			}
			//新增授信信息
			CrUserCreditInfo crUserCreditInfo = new CrUserCreditInfo();
			BeanUtils.copyProperties(req,crUserCreditInfo);
			crUserCreditInfo.setType("C");
			crUserCreditInfo.setCreditStatus("00");//待授信
			crUserCreditInfo.setFreezeQuota(new BigDecimal(0.00));
			crUserCreditInfo.setOverQuota(new BigDecimal(0.00));
			crUserCreditInfoService.saveInfo(crUserCreditInfo);
			//调风控接口授信 todo 接口待定

			//更新授信结果
			crUserCreditInfo.setCreditTime(LocalDateTime.now());
			crUserCreditInfo.setCreditStatus("02");//已授信
			crUserCreditInfo.setDefaultQuota(new BigDecimal(1000));//由风控给出
			crUserCreditInfo.setUsableQuota(new BigDecimal(1000));
			crUserCreditInfoService.updateById(crUserCreditInfo);
			//返回参数
			return R.ok(crUserCreditInfo);
		}catch (Exception e){
			log.error("客户授信额度，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 商户额度授信
	 * 1.查询授信信息表
	 * 2.新增授信信息表
	 * 3.调风控接口
	 * 4.更新风控结果
	 * 5.调授信额度通知资方服务
	 * 6.返回结果
	 */
	public R merchantCreditQuota(MerchantCreditQuotaReqDto req) {
		try{
			//根据商户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo("M",req.getMerchantId());
			if(creditInfo!=null){
				return R.failed("","商户已授信");
			}
			//新增授信信息
			CrUserCreditInfo crUserCreditInfo = new CrUserCreditInfo();
			BeanUtils.copyProperties(req,crUserCreditInfo);
			crUserCreditInfo.setType("M");
			crUserCreditInfo.setCreditStatus("00");//待授信
			crUserCreditInfo.setFreezeQuota(new BigDecimal(0.00));
			crUserCreditInfo.setOverQuota(new BigDecimal(0.00));
			crUserCreditInfoService.saveInfo(crUserCreditInfo);
			//查库表获取授信结果

			//更新授信结果
			crUserCreditInfo.setCreditTime(LocalDateTime.now());
			crUserCreditInfo.setCreditStatus("02");//已授信
			crUserCreditInfo.setDefaultQuota(new BigDecimal(1000));
			crUserCreditInfo.setUsableQuota(new BigDecimal(1000));
			crUserCreditInfoService.updateById(crUserCreditInfo);
			//返回参数
			return R.ok(crUserCreditInfo);
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 客户订单风控
	 * 1.查询授信信息表
	 * 2.调风控接口（待定）
	 * 3.返回结果
	 */
	public ResponseDto customerOrderRisk(CustomerOrderRiskReqDto req) {
		try{

			return ResponseDto.successResp(new CustomerOrderRiskRespDto());
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 授信额度通知资金方
	 * 1.调资金方接口
	 * 2.返回结果
	 */
	public R quotaNotifyFunder(QuotaNotifyFunderReqDto req) {
		try{
			//查询授信信息表

			return R.ok();
		}catch (Exception e){
			log.error("授信额度通知资金方，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 额度变动通知资金方
	 * 1.调资金方接口
	 * 2.返回结果
	 */
	public R quotaChangeNotifyFunder(QuotaChangeNotifyFunderReqDto req) {
		try{
			//查询授信信息表

			return R.ok();
		}catch (Exception e){
			log.error("额度变动通知资金方，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}


	/**
	 * 额度变更
	 */
	public R quotaChange(QuotaChangeReqDto req) {
		try{
			//查询授信信息表

			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			return R.ok();
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}
}
