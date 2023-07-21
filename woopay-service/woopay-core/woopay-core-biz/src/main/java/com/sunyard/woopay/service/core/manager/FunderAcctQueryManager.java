package com.sunyard.woopay.service.core.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.api.common.constant.enums.ChannelTypeEnum;
import com.kuye.chydan.api.common.constant.enums.MessageTransType;
import com.kuye.chydan.api.common.constant.enums.ReceiverType;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.channel.dto.request.UserInfoQueryDto;
import com.kuye.chydan.service.channel.dto.response.UserInfoQuerResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.account.BankAcctFunderReqDto;
import com.kuye.chydan.service.core.dto.account.BankAcctFunderRespDto;
import com.kuye.chydan.service.core.dto.account.BankAcctListRespDto;
import com.kuye.chydan.service.core.dto.account.BankAcctReqDto;
import com.kuye.chydan.service.core.dto.account.BankAcctRespDto;
import com.kuye.chydan.service.core.dto.req.QueryFunderReqDto;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventReqParam;
import com.kuye.chydan.service.message.dto.MessageSendNotifyRequestDto;
import com.kuye.chydan.service.order.dto.account.AcctInfoCpcnRespDto;
import com.kuye.chydan.service.order.dto.account.AcctInfoDto;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoRespInfo;
import com.kuye.chydan.service.order.dto.common.EmailInfoDto;
import com.kuye.chydan.service.order.dto.req.CustOperateLogReqDto;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoBookDto;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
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
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

	@Autowired(required = false)
	private ChydanCpcnServiceFeign cpcnServiceFeign;

	@Autowired(required = false)
	private ChydanMessageNotifyFeign messageNotifyFeign;

	@Autowired
	private CustomerOperateManager customerOperateManager;

	@Autowired
	private BankAcctBindInfoManager bankAcctBindInfoManager;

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
			SingleResponse<List<AcctInfoMainDto>> response = chydanAcctFeign.listAccts(queryAcctInfoReq, SecurityConstants.FROM_IN);
			if(!response.isSuccess()){
				log.info("查询资方账户信息为:{}", JSONObject.toJSONString(response.getData()));
				//发送邮件
				respDto.setResult(RespCode.UNKNOWN_EXCEPTION.getCode());
				respDto.setResultMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
				return respDto;
			}
			List<AcctInfoMainDto> accountInfos=response.getData();
			if (CollectionUtils.isNotEmpty(accountInfos)) {
				log.info("查询资方账户信息为:{}", JSONObject.toJSONString(response.getData()));
				//封装结果
				for (AcctInfoMainDto var : response.getData()) {
					acctInfoDto = new AcctInfoDto();
					BeanUtils.copyProperties(var, acctInfoDto);
					acctInfoDto.setTotalAmt(var.getUsableAmt().toString());
					acctInfoDto.setAcctId(var.getAcctNo());
					acctInfoDto.setCreatedTime(var.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

					queryAcctInfoReq.setAcctNo(var.getAcctNo());
					SingleResponse<List<AcctInfoBookDto>> books = chydanAcctFeign.listBooks(queryAcctInfoReq, SecurityConstants.FROM_IN);
					if(!response.isSuccess()){
						log.info("查询资方账户信息为:{}", JSONObject.toJSONString(response.getData()));
						//发送邮件
						respDto.setResult(RespCode.UNKNOWN_EXCEPTION.getCode());
						respDto.setResultMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
						return respDto;
					}
					for (AcctInfoBookDto book : books.getData()) {
						if("BOOK_BALANCE".equals(book.getBookType())){
							acctInfoDto.setLoanAmt(book.getAmt().toString());
						}else if ("BOOK_FEE".equals(book.getBookType())){
							acctInfoDto.setFeeAmt(book.getAmt().toString());
						}
					}
					switch (var.getStatus()){
						case "NORMAL" :acctInfoDto.setStatus("00"); break;
						case "FREEZE" : acctInfoDto.setStatus("01"); break;
						case "BAN_INTER": acctInfoDto.setStatus("02"); break;
						case "BAN_OUT": acctInfoDto.setStatus("03"); break;
						case "APPLYING":acctInfoDto.setStatus("04"); break;
						case "CANCEL": acctInfoDto.setStatus("05"); break;
					}
					acctInfo.add(acctInfoDto);
				}

				//查询中金实时余额信息 todo 2023-07-11不查中金  目前取第一个 这里多通道就会有问题,待优化
//				AcctInfoCpcnRespDto cpcnInfo = getCpcnInfo(accountInfo.get(0).getOutUserId());
//				if (cpcnInfo == null) {
//					log.info("中金查询余额信息失败,返回失败");
//					//返回错误信息
//					respDto.setResult(BizDealError.ZJB2B_SERVICE_ERROR.getCode());
//					respDto.setResultMsg(BizDealError.ZJB2B_SERVICE_ERROR.getMsg());
//					//添加日志
//					acctInfoAddLog(reqDto,respDto);
//					//发送邮件
////					acctInfoEmail(reqDto,respDto);
//					return respDto;
//				}
//				for (AcctInfoDto var : acctInfo) {
//					var.setTotalAmt(cpcnInfo.getBalance()); //总的
//					var.setPendAmt(cpcnInfo.getReceivableBalance()); //在途
//					var.setUsableAmt(cpcnInfo.getReceivedBalance()); //可用
//				}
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
//				acctInfoEmail(reqDto,respDto);
				return respDto;
			}
		} catch (Exception e) {
			log.error("资金方账户信息查询异常,{}", e.getMessage());
			//发送邮件
			AcctInfoRespDto respDto = new AcctInfoRespDto();
			respDto.setResult(RespCode.UNKNOWN_EXCEPTION.getCode());
			respDto.setResultMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
//			acctInfoEmail(reqDto,respDto);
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

		MessageSendNotifyRequestDto messageSendNotifyRequestDto = new MessageSendNotifyRequestDto();
		messageSendNotifyRequestDto.setRouteMeth(ChannelTypeEnum.FEI_SHU_ROBOT.getCode()); //路由方式-飞书机器人
		messageSendNotifyRequestDto.setTransType(MessageTransType.BIZ_SYS_ERROR.getCode()); //系统处理异常
		messageSendNotifyRequestDto.setReceiveType(ReceiverType.P.getCode()); //平台接收
		EventReqParam eventReqParam = new EventReqParam();

		Map<String, Object> map = new HashMap();
		//日期
		String nowDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		map.put("year", nowDate.substring(0, 4));
		map.put("month", nowDate.substring(4, 6));
		map.put("day", nowDate.substring(6, 8));
		map.put("errorFun", dto.getInteface());
		map.put("errorMsg", dto.getRes());
		map.put("name", "taoye");
		eventReqParam.setTemplateParam(map);
		messageSendNotifyRequestDto.setEventParam(eventReqParam);
		log.info("发送异常邮件入参:【{}】",JSON.toJSON(messageSendNotifyRequestDto));
		messageNotifyFeign.sendMessage(messageSendNotifyRequestDto,com.sunyard.woopay.common.core.constant.SecurityConstants.FROM_IN);

	}

	/**
	 * 资方查询银行卡信息
	 *
	 * @param reqDto
	 * @return
	 */
	public SingleResponse<BankAcctListRespDto> queryBankAcct(BankAcctReqDto reqDto) {

		try {

			//定义返回
			BankAcctListRespDto resp = new BankAcctListRespDto();

			//参数校验
			reqDto.validateParam();
			// 查询bank_acct_bind_info 询银行卡信息
			BankAcctFunderReqDto bankAcctFunderReqDto = new BankAcctFunderReqDto();
			bankAcctFunderReqDto.setBlngSrcTp(BlngSrcTpEnum.FUNDER.getCode()); //类型；资方
			bankAcctFunderReqDto.setBlngSrcId(reqDto.getOrganId()); //资方机构号
			bankAcctFunderReqDto.setGalleryId(reqDto.getGalleryId()); //通道号
			com.sunyard.woopay.common.core.util.R<List<BankAcctFunderRespDto>> r = bankAcctBindInfoManager.getFunderBankAcct(bankAcctFunderReqDto);
			if (r == null || r.isFail()) {
				//查询银行卡信息失败
				log.info("资方绑定银行账户查询,调account查询银行卡信息失败");
				resp.setResult(BizDealError.ACCT_SERVICE_ERROR.getCode());
				resp.setResultMsg(BizDealError.ACCT_SERVICE_ERROR.getMsg());
				//添加日志
				bankCardAddLog(reqDto,resp);
				//TODO 邮件预警
//				bankCardEmail(reqDto,resp);
				return SingleResponse.buildFailure(resp.getResult(),resp.getResultMsg());
			}
			//返回银行卡成功信息
			ArrayList<BankAcctRespDto> list = new ArrayList<>();
			BankAcctRespDto respDto = null;
			for (BankAcctFunderRespDto var : r.getData()) {
				respDto = new BankAcctRespDto();
				respDto = BeanUtils.copyProperties(var, BankAcctRespDto.class);
				respDto.setBankAcctId(var.getBindLogId());
				StringBuilder tempBankAcct = new StringBuilder(var.getBankName());
				if (var.getBankAcctNo().length() > 4) {
					tempBankAcct.append("(" + var.getBankAcctNo().substring(var.getBankAcctNo().length() - 4) + ")");
				}
				respDto.setBankAcctName(tempBankAcct.toString());
				list.add(respDto);
			}
			JSONArray array = JSONArray.parseArray(JSON.toJSONString(list));
			log.info("资方绑定银行账户查询成功,返回结果:{}", array);

			resp.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
			resp.setResultMsg("查询绑定银行卡信息成功");
			resp.setBankAcctInfoList(array);
			//日志
			bankCardAddLog(reqDto,resp);
			return SingleResponse.buildSuccess(resp);
		} catch (Exception e) {
			log.error("资方绑定银行账户查询,异常描述{}",e.getMessage());
			//发送邮件
			BankAcctListRespDto respDto = new BankAcctListRespDto();
			respDto.setResult(RespCode.UNKNOWN_EXCEPTION.getCode());
			respDto.setResultMsg(RespCode.UNKNOWN_EXCEPTION.getMsg());
//			bankCardEmail(reqDto,respDto);
			return SingleResponse.buildFailure(RespCode.UNKNOWN_EXCEPTION.getCode(),RespCode.UNKNOWN_EXCEPTION.getMsg());
		}

	}

	/**
	 *  资方查询银行卡信息添加日志信息
	 * @param reqDto
	 * @param respDto
	 * @return
	 */
	private void bankCardAddLog(BankAcctReqDto reqDto, BankAcctListRespDto respDto){
		CustOperateLogReqDto logReqDto = new CustOperateLogReqDto();
		logReqDto.setCustomerId(reqDto.getOrganId()); //资方机构号
		logReqDto.setInvokeDrctn(InvokeTypeEnum.FUSHEN_TO_CHYDAN.getCode()); //富盛调拆蛋
		logReqDto.setInvokeType(InvokeTypeEnum.QUERY_BANKCARD.getCode()); //富盛查询银行卡信息
		logReqDto.setHeadInfo(JSONObject.toJSONString(reqDto));
		logReqDto.setReqInfo(JSONObject.toJSONString(reqDto));
		logReqDto.setRespInfo(JSONObject.toJSONString(respDto));
		logReqDto.setRespCode("参考resp_info");
		if (TradeStatus.TRADE_STATU_SUCCESS.value().equals(respDto.getResult())){
			logReqDto.setInvokeStatus("01"); //返回成功
		}else {
			logReqDto.setInvokeStatus("00"); //返回失败
		}
		customerOperateManager.custOperate(logReqDto);
	}

	/**
	 * 机构绑定银行账户查询4017异常邮件
	 * @param reqDto
	 * @param respDto
	 */
	private void bankCardEmail(BankAcctReqDto reqDto,BankAcctListRespDto respDto){
		EmailInfoDto dto = new EmailInfoDto();
		dto.setInteface("机构绑定银行账户查询4017");
		dto.setFileInfo(Thread.currentThread().getStackTrace()[1].getFileName());
		dto.setParam(JSONObject.toJSONString(reqDto));
		dto.setRes(JSONObject.toJSONString(respDto));
		dto.setName("taoye");
		sendEmail(dto);
	}
}

