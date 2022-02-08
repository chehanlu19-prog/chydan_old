package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.CanStageEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditBillStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditRepayStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.AccessRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerOrderRiskRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskSpendRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.exception.IntoException;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description:风控相关接口
 * @Auther: li.xiang
 * @create: 2021/11/26
 */
@Slf4j
@Service
public class RiskManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${risk.riskUrl}")
	private String riskurl;

	@Autowired
	private CrIouInfoService crIouInfoService;

	/**
	 * 风控支用总入口
	 * @param req
	 * @return
	 */
	public R<RiskSpendRespDto> riskSpend(RiskSpendReqDto req) {
		try {
			RiskSpendRespDto respDto = new RiskSpendRespDto();
			respDto.setCanStage(CanStageEnum.NO.getCode());
			respDto.setAllowPay(CanStageEnum.NO.getCode());
			if(!riskSpendByBizType(req,"00")){//风控 + 全额
				return R.ok(respDto);
			}
			respDto.setAllowPay(CanStageEnum.YES.getCode());
			if(CanStageEnum.NO.getCode().equals(req.getCanStage())){
				return R.ok(respDto);
			}
			if(!riskSpendByBizType(req,"01")){ //风控 + 分期主动
				respDto.setAllowPay(CanStageEnum.NO.getCode());
				return R.ok(respDto);
			}
			if(riskSpendByBizType(req,"02")) { //风控 + 分期被动
				respDto.setCanStage(CanStageEnum.YES.getCode());
			}
			return R.ok(respDto);
		}catch (Exception e) {
			log.error("调信贷支用服务失败！", e);
			return R.failed("调信贷支用服务失败！");
		}
	}

	/**
	 * 根据支付类型，调风控支用接口
	 * @param req
	 * @return
	 */
	public boolean riskSpendByBizType(RiskSpendReqDto req,String type){
		try {
			RiskInterfaceReqDto riskReqDto =riskInterfaceReqDto(req,type);
			RiskInterfaceRespDto result = risk(riskReqDto);
			if(result == null || !result.getRecode().equals("00000000")){
				throw new IntoException("调风控接口支用失败!");
			}
			AccessRespDto accessRespDto = ConvertUtils.convertData(result.getData(),AccessRespDto.class);
			if(!accessRespDto.getDecisionResult().equals("1")){//1 通过 2 拒绝 3 人工（暂不输出）
				return false;
			}
			return true;
		} catch (Exception e) {
			log.error("全额付,调风控接口支用失败!", e);
			throw new IntoException("全额付,调风控接口支用失败!");
		}
	}

	/**
	 * 根据支付类型组装风控支用接口请求参数
	 * @param req
	 * @param type
	 * @return
	 */
	public RiskInterfaceReqDto riskInterfaceReqDto(RiskSpendReqDto req,String type){
		RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
		if("00".equals(type)){ //全额 支用
			riskInterfaceReqDto.setProdCode("WoopayDisburse");
			riskInterfaceReqDto.setScene("2");
		}else if("01".equals(type) || "02".equals(type)){ //分期主动 支用
			//默认无逾期
			String zrLoanOvd = "0";
			List<HistoryDataDto> list = new ArrayList<>();
			//根据客户号查询借据表
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			queryWrapper.eq("customer_id",req.getCustomerId());
			queryWrapper.notIn("bill_status", CreditBillStatusEnum.REPAID.getCode(),CreditBillStatusEnum.REFUND_SUCCESS.getCode());
			List<CrIouInfo> iouList = crIouInfoService.list(queryWrapper);
			if(!iouList.isEmpty()) {
				for (CrIouInfo crIouInfo : iouList) {
					HistoryDataDto historyDataDto = new HistoryDataDto();
					historyDataDto.setHisLoanTime(crIouInfo.getCreatedTime().format(DateTimeFormatter.ofPattern("YYYY-MM-DD hh24:mm:ss")));
					historyDataDto.setHisLoanAmount(crIouInfo.getBorrowAmt().toString());
					historyDataDto.setHisLoanImei("");
					historyDataDto.setHisLoanIp("");
					list.add(historyDataDto);
					if (CreditRepayStatusEnum.OVERDUE.getCode().equals(crIouInfo.getBillStatus())) {
						zrLoanOvd = "1";
					}
				}
			}
			riskInterfaceReqDto.setHistoryData(list);
			if("01".equals(type)){//分期主动 支用
				riskInterfaceReqDto.setProdCode("WoopayDisburse4Initiative");
				riskInterfaceReqDto.setScene("2");
				LoanDataDto loanDataDto = new LoanDataDto();
				loanDataDto.setCreditAmount(req.getDefaultQuota());//授信金额
				loanDataDto.setLoanAmount(req.getLoanAmount());//贷款金额
				riskInterfaceReqDto.setLoanData(loanDataDto);
			}else{//分期被动 支用
				riskInterfaceReqDto.setProdCode("WoopayDisburse4Passive");
				riskInterfaceReqDto.setScene("2");
				StatDataDto statDataDto = new StatDataDto();
				statDataDto.setZrLoanOvd(zrLoanOvd);//是否有贷款当前逾期0：否 1：是
			}
		}
		riskInterfaceReqDto.setRequestNo(sequence.nextNo());
		CommonDateDto commonDateDto = new CommonDateDto();
		commonDateDto.setCustomerName(req.getCustomerName());
		commonDateDto.setIdNo(req.getIdNo());
		commonDateDto.setIdType(req.getIdType());//身份证
		commonDateDto.setMobile(req.getPhoneNumber());
		riskInterfaceReqDto.setCommonData(commonDateDto);
		riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
		return riskInterfaceReqDto;
	}

	/**
	 * 风控
	 * @param riskReqDto
	 * @return
	 * @throws Exception
	 */
	public RiskInterfaceRespDto risk(RiskInterfaceReqDto riskReqDto) throws Exception {
		RiskInterfaceRespDto riskInterfaceRespDto = new RiskInterfaceRespDto();
		try{
			JSONObject request = new JSONObject();
			//报文头
			request.put("globalSerialNo",sequence.nextNo());
			request.put("transTime",DateUtils.format(new Date(),"yyyy-MM-dd HH:mm:ss"));
			//报文体
			JSONObject data = new JSONObject();
			data.put("prodCode",riskReqDto.getProdCode());
			data.put("scene",riskReqDto.getScene());
			data.put("requestNo",riskReqDto.getRequestNo());
			data.put("channelNo",riskReqDto.getChannelNo());
			//通用数据
			if(null == riskReqDto.getCommonData()){
				return riskInterfaceRespDto;
			}
			JSONObject commonData = ( JSONObject )JSON.toJSON(riskReqDto.getCommonData());
			//贷款数据
			JSONObject loanData = ( JSONObject )JSON.toJSON(riskReqDto.getLoanData());
			//当日历史贷款数据
			List historyDataList = new ArrayList();
			List<HistoryDataDto> list = riskReqDto.getHistoryData();
			if(null!=list && list.size() > 0){
				for(int i=0; i<list.size(); i++){
					HistoryDataDto historyDataDto  = new HistoryDataDto();
					BeanUtils.copyProperties(list.get(i),historyDataDto);
					historyDataList.add(historyDataDto);
				}
			}
			JSONArray historyData = ( JSONArray ) JSON.toJSON(historyDataList);
			//反欺诈数据
			JSONObject antifraudData = null;
			String deviceInfo = riskReqDto.getAntifraudData();
			if(null != deviceInfo){
				AntifraudDataDto antifraudDataDto = JSONUtil.toBean(deviceInfo,AntifraudDataDto.class);
				antifraudData = ( JSONObject )JSON.toJSON(antifraudDataDto);
			}
			//统计数据
			JSONObject statData = ( JSONObject )JSON.toJSON(riskReqDto.getStatData());
			//准入数据
			JSONObject accessData = ( JSONObject )JSON.toJSON(riskReqDto.getAccessData());
			//配偶准入数据
			JSONObject spouseAccessData = ( JSONObject )JSON.toJSON(riskReqDto.getSpouseAccessData());
			//各产品私有数据
			JSONObject personalData = ( JSONObject )JSON.toJSON(riskReqDto.getPersonalData());

			data.put("commonData",commonData);
			data.put("loanData",loanData);
			data.put("historyData",historyData);
			data.put("antifraudData",antifraudData);
			data.put("statData",statData);
			data.put("accessData",accessData);
			data.put("spouseAccessData",spouseAccessData);
			data.put("personalData",personalData);

			request.put("data",data);

			log.info("调风控接口入参：{}",request);
			String respMsg = HttpTools.doPost(riskurl, request.toString());
			JSONObject respJson = JSON.parseObject((String) respMsg);
			log.info("调风控接口出参：{}",respJson);
			//返回参数
			riskInterfaceRespDto = respJson.toJavaObject(RiskInterfaceRespDto.class);
			log.info("返回参数{}"+riskInterfaceRespDto);
			if(!riskInterfaceRespDto.getRecode().equals("00000000")){
				return null;
			}
			System.out.println("响应结果:" + respJson);
		}catch(Exception e){
			log.error("调风控接口，发送请求失败！！！", e);
		}
		return riskInterfaceRespDto;
	}

	/**
	 * 客户订单风控
	 * 1.查询授信信息表
	 * 2.调风控接口（待定）
	 * 3.返回结果
	 */
	public ResponseDto customerOrderRisk(CustomerOrderRiskReqDto req) {
		try{
			//todo 调风控接口
			return ResponseDto.successResp(new CustomerOrderRiskRespDto());
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

}
