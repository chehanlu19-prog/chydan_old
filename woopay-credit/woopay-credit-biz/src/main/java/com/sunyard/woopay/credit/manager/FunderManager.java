package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.CustInComeRespDto;
import com.sunyard.woopay.credit.dto.resp.FunderBorrowApplyRespDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.sendFunder.FunderClient;
import com.sunyard.woopay.credit.sendFunder.FunderResponse;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:资方
 * @Auther: ali.lv
 * @create: 2021/12/09
 */
@Slf4j
@Service
@AllArgsConstructor
public class FunderManager {

	private final FunderClient funderClient;

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	/**
	 * 客户进件
	 * @return
	 */
	public CustInComeRespDto customerIncome(CustomerInCome req){
		try {
			//参数校验
			req.validateParam();
			CustInComeRespDto custInComeRespDto = new CustInComeRespDto();
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if("40005".equals(response.getCode())){
				log.info(response.getSubMsg());
				custInComeRespDto.setResult("A");
				custInComeRespDto.setResultMsg(response.getSubMsg());
				return custInComeRespDto;
			}
			if(!"10000".equals(response.getCode())){
				log.info("用户进件调用资方接口失败");
				return null;
			}
			custInComeRespDto =  JSONUtil.toBean((JSONObject) response.getData(),CustInComeRespDto.class);
			return custInComeRespDto;
		} catch (Exception e) {
			log.info("用户进件失败",e);
			return null;
		}
	}

	public ResultRespDto funderInter(FunderInterDto funderInter){
		try {
			FunderResponse response = null;
			if(null != funderInter.getCustBorrowApply()){
				log.info("客户借款申请调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustBorrowApply());
			}
			if(null != funderInter.getCustRefundApply()){
				log.info("客户退款申请调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustRefundApply());
			}
			if(null != funderInter.getCustRefundNotify()){
				log.info("客户退款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustRefundNotify());
			}
			if(null != funderInter.getCustLoanNotify()){
				log.info("放款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustLoanNotify());
			}
			if(null != funderInter.getMchRefundNotify()){
				log.info("商户退款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getMchRefundNotify());
			}
			if(null != funderInter.getRepaymentNotify()){
				log.info("客户还款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getRepaymentNotify());
			}
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if(!"10000".equals(response.getCode())){
				log.info("调用资方接口失败");
				return null;
			}
			ResultRespDto resultRespDto =  JSONUtil.toBean((JSONObject) response.getData(),ResultRespDto.class);
			return resultRespDto;
		} catch (Exception e) {
			log.info("调用资方接口异常",e);
			return null;
		}
	}

	/**
	 * 商户进件
	 * @return
	 */
	public R merchantIncome(MerchantIncome req){
		try {
			//参数校验
			req.validateParam();

			return R.ok();
		} catch (Exception e) {
			log.info("商户进件失败",e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 客户还款
	 * @return
	 */
	public R custRepaymentNotify(CustRepaymentNotifyReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();

			return R.ok();
		} catch (Exception e) {
			log.info("客户还款通知异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}


	/**
	 * 资方申请借款
	 * @return
	 */
	public R funderBorrowApply(FunderBorrowApplyReqDto reqDto){
		try {
			log.info("开始该订单的资方申请借款：{}",reqDto);
			FunderBorrowApplyRespDto respDto = new FunderBorrowApplyRespDto();
			//查询订单表信息
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(reqDto.getOrderId());
			R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
			if(r.isFail()){
				return R.failed("订单信息查询失败！");
			}
			PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
			BigDecimal repayAmt = new BigDecimal(0);
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = new ArrayList<>();
			if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())){
				stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
				// 首付
				CaclStageRuleRespDto.RepayListDto repayListDto = stageInfoDtos.get(0);
				// 计算借款总金额
				repayAmt = orderLogPay.getOrderSumAmt().subtract(new BigDecimal(repayListDto.getPlanRepayAmt()));
			}else {
				return R.failed("订单信息中的分期信息不存在！");
			}
			log.info("该订单借款总金额：{}",repayAmt);
			//组装借款申请报文
			CustBorrowApply custBorrowApply = new CustBorrowApply();
			BeanUtils.copyProperties(orderLogPay,custBorrowApply);
			custBorrowApply.setBorrowAmt(String.valueOf(repayAmt));
			String devcInfo = StringEscapeUtils.unescapeJavaScript(orderLogPay.getDevcInfo());
			if(devcInfo.startsWith("\"{")){
				devcInfo = devcInfo.substring(1,devcInfo.length());
			}
			if(devcInfo.endsWith("}\"")){
				devcInfo = devcInfo.substring(0,devcInfo.length()-1);
			}
			AntifraudDataDto antifraudDataDto = JSONUtil.toBean(devcInfo,AntifraudDataDto.class);
			custBorrowApply.setDevcInfo(antifraudDataDto);
			//场景信息
			ScenesInfo scenesInfo = new ScenesInfo();
			scenesInfo.setStoreId(orderLogPay.getStoreId());//门店编号
			scenesInfo.setStoreName(orderLogPay.getStoreName());//门店名称
			custBorrowApply.setScenesInfo(scenesInfo);
			//订单信息
			OrderInfoDto orderInfoDto = new OrderInfoDto();
			BeanUtils.copyProperties(orderLogPay,orderInfoDto);
			orderInfoDto.setSumAmt(orderLogPay.getOrderSumAmt().toString());
			orderInfoDto.setCreatedTime(orderLogPay.getCreatedTime());
			custBorrowApply.setOrderInfo(orderInfoDto);
			log.info("客户借款申请入参：{}",custBorrowApply);
			FunderInterDto funderInterDto = new FunderInterDto();
			funderInterDto.setCustBorrowApply(custBorrowApply);
			ResultRespDto resultRespDto = funderInter(funderInterDto);
			log.info("客户借款申请出参：{}",resultRespDto);
			if(null == resultRespDto){
				respDto.setCanStage("N");
			}else if("F".equals(resultRespDto.getResult())){
				respDto.setCanStage("N");
				respDto.setApplyResult(resultRespDto.getResult());
				respDto.setApplyResultMsg(resultRespDto.getResultMsg());
			}else {
				respDto.setCanStage("Y");
				respDto.setApplyResult(resultRespDto.getResult());
				respDto.setApplyResultMsg(resultRespDto.getResultMsg());
				//更新订单表
				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(reqDto.getOrderId());
				payOrderUpdateReqDto.setBizType(BizTypeEnum.STAGE.getCode());
				payOrderUpdateReqDto.setOrderPayAmt(new BigDecimal(stageInfoDtos.get(0).getPlanRepayAmt()));
				payOrderUpdateReqDto.setPayAmt(new BigDecimal(stageInfoDtos.get(0).getPlanRepayAmt()));
				R result = woopayOrderFeign.updateById(payOrderUpdateReqDto);
				if(result.isFail()){
					return R.failed("订单信息更新失败！");
				}
			}
			return R.ok(respDto);
		} catch (Exception e) {
			log.info("资方申请借款失败",e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}
}
