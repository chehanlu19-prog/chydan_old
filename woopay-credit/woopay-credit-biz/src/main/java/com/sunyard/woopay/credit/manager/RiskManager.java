package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.AccessRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerOrderRiskRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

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

			String respMsg = HttpTools.doPost(riskurl, request.toString());
			JSONObject respJson = JSON.parseObject((String) respMsg);

			//TODO 测试代码
//			AccessRespDto accessRespDto = new AccessRespDto();
//			accessRespDto.setAdviseAmount("2000.00");
//			accessRespDto.setDecisionResult("1");
//			accessRespDto.setScene("1");
//			riskInterfaceRespDto.setRecode("00000000");
//			riskInterfaceRespDto.setData(accessRespDto);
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
