package com.sunyard.woopay.service.core.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.channel.dto.request.UserInfoQueryDto;
import com.kuye.chydan.service.channel.dto.response.UserInfoQuerResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.order.dto.account.*;
import com.kuye.chydan.service.order.dto.common.EmailInfoDto;
import com.kuye.chydan.service.order.dto.req.CustOperateLogReqDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.BaseRespContentDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:
 * @Auther: zyf
 * @create: 2021/12/10 17:06
 */
@Slf4j
@Service
@AllArgsConstructor
public class FunderAcctQueryManager {

	@Autowired(required = false)
	private ChydanAcctFeign chydanAcctFeign;

	@Autowired
	private ChydanCpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private ChydanMessageNotifyFeign messageNotifyFeign;

	@Autowired
	private CustomerOperateManager customerOperateManager;

	@Autowired
	private Environment env;

    /**
     * 资金方账户信息查询
     *
     * @param reqDto
     * @return
     */
    public AcctInfoRespDto queryFunderAccount(QueryFunderReqDto reqDto) throws Exception {

		try {
			//定义返回结果
			AcctInfoRespDto respDto = new AcctInfoRespDto();
			//银行卡列表信息
			List<AcctInfoDto> acctInfo = new ArrayList<>();
			//银行卡信息
			AcctInfoDto acctInfoDto = null;
			String sourceId = reqDto.getFunderId();

			//查询资方账户信息
			QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
			queryAcctInfoReq.setUserId(sourceId);
			SingleResponse<List<QueryAcctInfoRespInfo>> response = chydanAcctFeign.queryQuota(queryAcctInfoReq, SecurityConstants.FROM_IN);
			if(!response.isSuccess()){

			}
			List<QueryAcctInfoRespInfo> accountInfo=response.getData();
			if (CollectionUtils.isNotEmpty(response.getData())) {
				log.info("查询资方账户信息为:{}", JSONObject.toJSONString(response.getData()));
				//封装结果
				for (QueryAcctInfoRespInfo var : response.getData()) {
					acctInfoDto = new AcctInfoDto();
					BeanUtils.copyProperties(var, acctInfoDto);
					acctInfoDto.setAcctId(var.getAcctNo());
					acctInfoDto.setCreatedTime(var.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
					acctInfo.add(acctInfoDto);
				}
				//查询中金实时余额信息 todo 目前取第一个 这里多通道就会有问题,待优化
				AcctInfoCpcnRespDto cpcnInfo = getCpcnInfo(accountInfo.get(0).getOutUserId());
				if (cpcnInfo == null) {
					log.info("中金查询余额信息失败,返回失败");
					//返回错误信息
					respDto.setResult(BizDealError.ZJB2B_SERVICE_ERROR.getCode());
					respDto.setResultMsg(BizDealError.ZJB2B_SERVICE_ERROR.getMsg());
					//添加日志
					acctInfoAddLog(reqDto,respDto);
					//发送邮件
					acctInfoEmail(reqDto,respDto);
					return respDto;
				}
				for (AcctInfoDto var : acctInfo) {
					var.setTotalAmt(cpcnInfo.getBalance()); //总的
					var.setPendAmt(cpcnInfo.getReceivableBalance()); //在途
					var.setUsableAmt(cpcnInfo.getReceivedBalance()); //可用
				}
				JSONArray array = JSONArray.parseArray(JSON.toJSONString(acctInfo));
				//返回成功信息
				log.info("查询资方账户信息成功");
				respDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
				respDto.setResultMsg("查询账户信息成功");
				respDto.setAcctInfo(array);
				//添加日志
				acctInfoAddLog(reqDto,respDto);
				return respDto;
			} else {
				log.info("查询资方账户信息为空,返回失败");
				//返回错误信息
				respDto.setResult(BizDealError.ACCT_SERVICE_ERROR.getCode());
				respDto.setResultMsg(BizDealError.ACCT_SERVICE_ERROR.getMsg());
				//添加日志
				acctInfoAddLog(reqDto,respDto);
				//发送邮件
				acctInfoEmail(reqDto,respDto);
				return respDto;
			}
		} catch (Exception e) {
			log.error("资金方账户信息查询异常,{}", e.getMessage());
			//发送邮件
			AcctInfoRespDto respDto = new AcctInfoRespDto();
			respDto.setResult(RespCode.UNKNOWN_EXCEPTION.getCode());
			respDto.setResultMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
			acctInfoEmail(reqDto,respDto);
			return respDto;
		}
    }

	private BaseRespContentDto validateParam(QueryFunderReqDto reqDto) {
		BaseRespContentDto respDto = new BaseRespContentDto();
		respDto.setResult(true);
		if (StringUtils.isEmpty(reqDto.getFunderId())) {
			respDto.setResult(false);
			respDto.setResultMsg("sourceId不能为空");
		}
		return respDto;
	}

	private void acctInfoAddLog(QueryFunderReqDto reqDto,AcctInfoRespDto respDto){
		CustOperateLogReqDto logReqDto = new CustOperateLogReqDto();
		logReqDto.setCustomerId(reqDto.getFunderId()); //资方机构号
		logReqDto.setInvokeDrctn(InvokeTypeEnum.FUSHEN_TO_CHYDAN.getCode()); //富盛调拆蛋
		logReqDto.setInvokeType(InvokeTypeEnum.QUERY_ACCT.getCode()); //富盛查询账户信息
		logReqDto.setHeadInfo(JSONObject.toJSONString(reqDto));
		logReqDto.setReqInfo(JSONObject.toJSONString(reqDto));
		logReqDto.setRespInfo(JSONObject.toJSONString(respDto));
		logReqDto.setRespCode("参考resp_info");
		if (TradeStatus.TRADE_STATU_SUCCESS.value().equals(respDto.getResult())){
			logReqDto.setInvokeStatus("01");
		}else {
			logReqDto.setInvokeStatus("00");
		}
		customerOperateManager.custOperate(logReqDto);
	}

	/**
	 * 查询中金余额信息
	 */
	private AcctInfoCpcnRespDto getCpcnInfo(String outUserId) throws Exception {
		UserInfoQueryDto userInfoQueryDto = new UserInfoQueryDto();
		userInfoQueryDto.setUserID(outUserId);
		R<UserInfoQuerResDto> r = cpcnServiceFeign.userInfoQuery(userInfoQueryDto);
		if (r == null || r.isFail()) {
			return null;
		}
		return BeanUtils.copyProperties(r.getData(), AcctInfoCpcnRespDto.class);
	}

	/**
	 * 资金方查询账户信息4011异常邮件
	 * @param reqDto
	 * @param respDto
	 */
	private void acctInfoEmail(QueryFunderReqDto reqDto,AcctInfoRespDto respDto){
		EmailInfoDto dto = new EmailInfoDto();
		dto.setInteface("资金方查询账户信息4011");
		dto.setFileInfo(Thread.currentThread().getStackTrace()[1].getFileName());
		dto.setParam(JSONObject.toJSONString(reqDto));
		dto.setRes(JSONObject.toJSONString(respDto));
		dto.setName("taoye");
		sendEmail(dto);
	}

	/**
	 * 失败发送邮件
	 * @param
	 */
	private void sendEmail(EmailInfoDto dto) {

		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();
		eventParam.setTemplateParam(requestJson);
		//参数
		requestJson.put("env", env.getProperty("envir"));
		requestJson.put("inteface", dto.getInteface());
		requestJson.put("fileInfo",dto.getFileInfo());
		requestJson.put("param",dto.getParam());
		requestJson.put("res",dto.getRes());
		requestJson.put("name",dto.getName());
		log.info("异常邮件预警参数:{}", requestJson);
		messageNotifyRequestDto.setEventId("EventId_00028");
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
	}
}

