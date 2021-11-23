package com.sunyard.woopay.credit.manager;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerCreditQuotaRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerOrderRiskRespDto;
import com.sunyard.woopay.credit.dto.resp.MerchantCreditQuotaRespDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Slf4j
@Service
@AllArgsConstructor
public class CreditQuotaManager {

	/**
	 * 用户授信信息查询
	 * 1.查询授信信息表
	 * 2.调风控接口（待定）
	 * 3.返回结果
	 */
	public ResponseDto userCreditQuotaQuery(CreditQuotaQueryReqDto req) {
		try{
			//查询授信信息表

			CreditQuotaQueryRespDto creditQuotaQueryRespDto = new CreditQuotaQueryRespDto();
			//必须是客户，额度申请必须是通过，比如存在订单号才有值,是-Y,否-N
			creditQuotaQueryRespDto.setCanStage("Y");
			creditQuotaQueryRespDto.setDefaultQuota("100");
			creditQuotaQueryRespDto.setUsableQuota("50");
			return ResponseDto.successResp(creditQuotaQueryRespDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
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
			//查询授信信息表

			return ResponseDto.successResp(new CustomerOrderRiskRespDto());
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
			//查询授信信息表

			CustomerCreditQuotaRespDto customerCreditQuotaRespDto = new CustomerCreditQuotaRespDto();
			customerCreditQuotaRespDto.setCreditQuota("100");
			return R.ok(customerCreditQuotaRespDto);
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
			//查询授信信息表

			MerchantCreditQuotaRespDto merchantCreditQuotaRespDto = new MerchantCreditQuotaRespDto();
			merchantCreditQuotaRespDto.setCreditQuota("100");
			return R.ok(merchantCreditQuotaRespDto);
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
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
