package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.AccessReqDto;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.CustomerOrderRiskReqDto;
import com.sunyard.woopay.credit.dto.req.RiskReqDto;
import com.sunyard.woopay.credit.dto.resp.AccessRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerOrderRiskRespDto;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description:风控相关接口
 * @Auther: li.xiang
 * @create: 2021/11/26
 */
@Slf4j
@Service
@AllArgsConstructor
public class RiskManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	/**
	 * 调风控接口（准入）
	 */
	public R access(CrUserCreditInfo crInfo, CustomerCreditQuotaReqDto custReq) {
		try{
			AccessReqDto accessReqDto = new AccessReqDto();
			RiskReqDto reqDto = new RiskReqDto();
			//准入
			reqDto.setGlobalSerialNo(sequence.nextNo());
			reqDto.setTransTradetime(DateUtils.format(new Date(),"yyyy-MM-dd HH:mm:ss"));
			accessReqDto.setChannelNo(custReq.getBizChannel());
			accessReqDto.setRequestNo(crInfo.getUserCreditId());
			accessReqDto.setScene("0");//准入
			accessReqDto.setProdCode(crInfo.getMerchantId());
			Map commonData = new HashMap();
			commonData.put("idNo",custReq.getIdNo());
			commonData.put("customerName",custReq.getCustomerName());
			commonData.put("mobile",custReq.getPhoneNumber());
			accessReqDto.setCommonData(commonData);
			accessReqDto.setAntifraudData(custReq.getOtherInfo());
			reqDto.setData(accessReqDto);
			log.info("调风控准入服务请求入参:{}",reqDto);
			/*String result =HttpTools.doPost("", JSONObject.toJSONString(reqDto));
			JSONObject respJson = JSON.parseObject((String) result);
			AccessRespDto accessRespDto = respJson.toJavaObject(AccessRespDto.class);*/
			//todo 模拟风控返回
			AccessRespDto accessRespDto = new AccessRespDto();
			accessRespDto.setDecisionResult("1");
			return R.ok(accessRespDto);
		}catch (Exception e){
			log.error("调风控接口（准入），发送请求失败！！！", e);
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
			//todo 调风控接口
			return ResponseDto.successResp(new CustomerOrderRiskRespDto());
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

}
