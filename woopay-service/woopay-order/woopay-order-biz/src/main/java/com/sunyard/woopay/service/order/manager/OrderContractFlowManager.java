package com.sunyard.woopay.service.order.manager;

import cn.hutool.core.convert.NumberChineseFormatter;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.EntEsealQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.EntEsealQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.bestSign.BestSignManager;
import com.sunyard.woopay.service.order.dto.order.ContractFlowDto;
import com.sunyard.woopay.service.order.dto.order.ResultInfoDto;
import com.sunyard.woopay.service.order.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.CustEsealQueryRespDto;
import com.sunyard.woopay.service.order.sendMerchant.enums.BestSignCodeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractExptEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractNodeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * 合同处理流程
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 14:38
 */

@Slf4j
@Service
public class OrderContractFlowManager {

	@Autowired
	private EsealManager esealManager;

	@Autowired
	private ContractTempletInfoManager templetInfoManager;

	@Autowired
	private BestSignManager bestSignManager;

	@Autowired
	private OrderLogPayService orderLogPayService;


	@Autowired
	private OrderContractExptManager orderContractExptManager;


	@Autowired
	private OrderContractInfoManager orderContractInfoManager;

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;

	@Value("${bestSign.account}")
	private String commAccount;

	@Value("${bestSign.createContractPdf}")
	private String createContractPdfUrl;

	@Value("${bestSign.createByTemplate}")
	private String createByTemplateUrl;

	@Value("${bestSign.signTemplate}")
	private String signTemplateUrl;

	@Value("${bestSign.contractLock}")
	private String contractLockfUrl;


	@Autowired
	private ContractAsyncManager asyncManager;


	private final static String RMB = "人民币";

	@Autowired(required = false)
	private CoreFeign coreFeign;

	private final static String DATE_TIME_19 = "yyyyMMddHHmmssSSS";


	/**
	 * //获取卖方信息
	 * // 获取用户信息/资方信息
	 * //选择模板
	 * //生成合同
	 * //获取合同编号
	 * //卖方印章
	 * //用户印章/资方印章
	 * // 锁定
	 * // 执行当前节点
	 *
	 * @param dto
	 */
	public void dealFlow(ContractFlowDto dto) {

		log.info("开始执行订单：{}的{}合同的{}节点操作。", dto.getOrderId(), ContractTypeEnums.getEnumMsgByCode(dto.getNode()), dto.getNode());
		this.workSpace(dto);
		if (dto.getResultInfo().isResultCode()) {

			// 如果retryNode有值，则需要重进进入该流程。
			if (dto.getRetryNode() != null) {
				// 再次进入执行方法。
				dto.setNode(dto.getRetryNode());
				dto.setRetryNode(null);
				this.dealFlow(dto);
				return;
			}

			// 如果处理成功，则执行下一个节点
			if (dto.getExptId() != null && dto.getExptId().compareTo(0) > 0) {
				// 更新异常信息
				OrderContractExpt expt = orderContractExptManager.getById(dto.getExptId());
				if (expt != null) {
					expt.setId(dto.getExptId());
					expt.setExptStatus(ContractExptEnums.EXPT_DONE.getCode());
					orderContractExptManager.updateExptStatus(expt);
				}
				//处理成功将异常信息设置为空，否则下一个节点还会更新。
				dto.setExptId(null);
			}
			// 设置下一个节点
			String nextNode = ContractNodeEnums.getNextNode(dto.getNode());
			if (!ContractNodeEnums.END_NODE.getNode().equals(nextNode)) {
				dto.setNode(ContractNodeEnums.getNextNode(dto.getNode()));
				// 再次进入执行方法。
				this.dealFlow(dto);
			} else {
				// 结束
				log.info("订单：{}的{}合同签署完成。", dto.getOrderId(), ContractTypeEnums.getEnumMsgByCode(dto.getNode()));
				// 签署完成。更新合同状态
				orderContractInfoManager.updateStatus(dto.getContractInfoId(), dto.getOrderId(), dto.getContractType());

				//异步更新
				asyncManager.aSync(dto);
			}
		} else {
			// 异常处理
			saveExptInfo(dto);
		}
	}

	/**
	 * 异常保存节点。
	 * 注意两个点：一个是如果获取合同编号异常，则需要存储当前接口的templateToken; 还一个是如果签署合同异常，需要判断异常原因是否为合同过期，如果是过期，则异常节点需要回到生成合同流程。
	 *
	 * @param po
	 * @param
	 */
	public void saveExptInfo(ContractFlowDto po) {
		log.info("订单：{}的节点：{}处理异常：", po.getOrderId(), po.getNode());
		if (po.getExptId() != null && po.getExptId().compareTo(0) > 0) {
			// 老的异常，更新重试次数
			OrderContractExpt expt = orderContractExptManager.getById(po.getExptId());
			if (expt != null) {
				if (expt.getRetryNum().compareTo(1) > 0) {
					//异常次数减一
					expt.setRetryNum(expt.getRetryNum() - 1);
				} else {
					// 重试次数为0，异常处理失败。
					expt.setExptStatus(ContractExptEnums.EXPT_FAIL.getCode());
				}
				orderContractExptManager.updateExptStatus(expt);
			}
		} else {
			// 新的异常：处理失败，则加入异常。
			OrderContractExpt expt = new OrderContractExpt();
			expt.setOrderId(po.getOrderId());
			expt.setContractId(po.getContractInfoId());
			if (StringUtils.equals(po.getNode(), ContractNodeEnums.TS_NODE_105.getNode())
					|| StringUtils.equals(po.getNode(), ContractNodeEnums.TS_NODE_106.getNode())
					|| StringUtils.equals(po.getNode(), ContractNodeEnums.AP_NODE_206.getNode())
					|| StringUtils.equals(po.getNode(), ContractNodeEnums.AP_NODE_206.getNode())) {
				JSONObject object = (JSONObject) po.getResultInfo().getInfoMsg();
				if (BestSignCodeEnums.BEST_SIGN_CODE_240011.getCode().equals(String.valueOf(object.get("errno")))) {
					// 如果是签署过期，则需要回到生成合同的流程。
					if (ContractTypeEnums.TS.getCode().equals(po.getContractType())) {
						expt.setExptScences(ContractNodeEnums.TS_NODE_103.getNode());
					} else {
						expt.setExptScences(ContractNodeEnums.AP_NODE_203.getNode());
					}
				}

			} else {
				expt.setExptScences(po.getNode());
			}
			expt.setExptStatus(ContractExptEnums.EXPT_DEAL.getCode());
			expt.setRetryNum(5);
			if (StringUtils.equals(po.getNode(), ContractNodeEnums.AP_NODE_204.getNode())
					|| StringUtils.equals(po.getNode(), ContractNodeEnums.TS_NODE_104.getNode())) {
				// 如果是获取合同异常：则需要记录templateToken,以便异常处理时直接用，
				expt.setNodeMsg(po.getTemplateToken());
			}
			orderContractExptManager.saveExpt(expt);
		}

		log.info("订单：{}开始发送异常信息邮件。", po.getOrderId());
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00015");
		JSONObject requestJson = new JSONObject();
		String dateTime = DateUtils.getDateTime(DateUtils.FORMAT_YYYYMMDD);
		requestJson.put("year", dateTime.substring(0, 4));
		requestJson.put("month", dateTime.substring(4, 6));
		requestJson.put("day", dateTime.substring(6, 8));
		requestJson.put("orderId", po.getOrderId());
		requestJson.put("contractType", po.getContractType());
		requestJson.put("node", po.getNode());
		EventParam eventParam = new EventParam();
		eventParam.setTemplateParam(requestJson);
		messageNotifyRequestDto.setEventParam(eventParam);
		log.info("通知消息中心【异常通知】入参：{}", messageNotifyRequestDto);
		R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
		log.info("通知消息中心【异常通知】出参：{}", resultMess);
		if (!resultMess.isSuccess()) {
			log.info("发消息中心失败");
		}

	}


	public void workSpace(ContractFlowDto dto) {
		if (StringUtils.isNotBlank(dto.getNode())) {
			ContractNodeEnums item = ContractNodeEnums.getEnumByCode(dto.getNode());
			switch (item) {
				case TS_NODE_101:
					doCustomerInfo(dto);
					break;
				case AP_NODE_201:
				case TS_NODE_102:
					doMerchantInfo(dto);
					break;
				case TS_NODE_103:
				case AP_NODE_203:
					createContractPdf(dto);
					break;
				case TS_NODE_104:
				case AP_NODE_204:
					createByTemplate(dto);
					break;
				case TS_NODE_105:
				case TS_NODE_106:
					signTemplateTS(dto);
					break;

				case AP_NODE_202:
					doFunderInfo(dto);
					break;
				case AP_NODE_205:
				case AP_NODE_206:
					signTemplateAP(dto);
					break;
				case TS_NODE_107:
				case AP_NODE_207:
					lockTemplate(dto);
					break;
			}
		}

	}


	//获取卖家信息:用户组/ 商务组
	public void doMerchantInfo(ContractFlowDto dto) {
		ResultInfoDto resultInfoDto = doMerchantInfofeign(dto);
		if (!resultInfoDto.isResultCode()) {
			dto.setResultInfo(resultInfoDto);
		}
	}

	//调用远程方法
	public ResultInfoDto doMerchantInfofeign(ContractFlowDto dto) {

		ResultInfoDto resultInfoDto = new ResultInfoDto();
		resultInfoDto.setResultCode(Boolean.TRUE);
		//设置接口参数
		EntEsealQueryReqDto reqDto = new EntEsealQueryReqDto();
		reqDto.setUserType("M");
		reqDto.setUserId(dto.getOrderLogPay().getMerchantId());
		reqDto.setGalleryId(dto.getOrderLogPay().getGalleryId());
		try {
			R<EntEsealQueryRespDto> respDtoR = accountServiceFeign.entEsealQuery(reqDto, SecurityConstants.FROM_IN);
			// 如果成功，则解析参数
			if (respDtoR.isSuccess()) {

				//设置卖方证书状态
				dto.setMStatus(respDtoR.getData().getDownloadStatus());

				// 获取用户成功，设置用户信息
				if (ContractTypeEnums.TS.getCode().equals(dto.getContractType())) {
					//用户合同组
					JSONObject tsJson = dto.getTsJson();
					if (tsJson == null) {
						tsJson = new JSONObject();
					}
					tsJson.put("m_name", respDtoR.getData().getUserName());
					tsJson.put("m_addr", respDtoR.getData().getAddress());
					tsJson.put("m_phone", respDtoR.getData().getPhoneNumber());
					tsJson.put("m_code", respDtoR.getData().getUnifiedSocialCreditCode());
					tsJson.put("m_sign", respDtoR.getData().getAccount());
					dto.setTsJson(tsJson);
				} else {
					//商务合同组
					JSONObject apJson = dto.getApJson();
					if (apJson == null) {
						apJson = new JSONObject();
					}
					apJson.put("m_name", respDtoR.getData().getUserName());
					apJson.put("m_sign", respDtoR.getData().getAccount());
					apJson.put("m_bank_name", respDtoR.getData().getAcctName());
					apJson.put("m_bank_account", respDtoR.getData().getAcctNo());
					dto.setApJson(apJson);
				}

				log.info("订单：{}获取卖方信息：{} 。", dto.getOrderId(), respDtoR.getData().getAccount());

			} else {
				log.info("获取卖方信息失败。错误代码：{},描述{}", respDtoR.getCode(), respDtoR.getMsg());
				resultInfoDto.setResultCode(Boolean.FALSE);
				resultInfoDto.setResultMsg(respDtoR.getMsg());
			}
		} catch (Exception e) {
			log.error("获取卖方证书异常：{}", e.getMessage());
			resultInfoDto.setResultCode(Boolean.FALSE);
			resultInfoDto.setResultMsg(e.getMessage());
		}

		return resultInfoDto;
	}


	//获取用户节点
	public void doCustomerInfo(ContractFlowDto dto) {
		ResultInfoDto resultInfoDto = doCustomerInfofeign(dto);
		if (!resultInfoDto.isResultCode()) {
			dto.setResultInfo(resultInfoDto);
		}
	}

	//获取用户节点
	public ResultInfoDto doCustomerInfofeign(ContractFlowDto dto) {

		ResultInfoDto resultInfoDto = new ResultInfoDto();
		resultInfoDto.setResultCode(Boolean.TRUE);

		CustEsealQueryReqDto reqDto = new CustEsealQueryReqDto();
		reqDto.setCustomerId(dto.getOrderLogPay().getCustomerId());
		reqDto.setMerchantName(dto.getOrderLogPay().getMerchantName());
		try {
			R<CustEsealQueryRespDto> respDtoR = esealManager.custEsealQuery(reqDto);
			if (respDtoR.isSuccess()) {
				dto.setCStatus(respDtoR.getData().getDownloadStatus());
				log.info("oderId:{} 获取用户信息：{}。", dto.getOrderId(), respDtoR.getData().getAccount());
				// 更新一下用户名称
				orderContractInfoManager.updateCustomName(dto.getContractInfoId(), respDtoR.getData().getCustomerName());
				// 获取用户成功，设置用户信息
				JSONObject tsJson = dto.getTsJson();
				if (tsJson == null) {
					tsJson = new JSONObject();
				}
				tsJson.put("c_name", respDtoR.getData().getCustomerName());
				tsJson.put("c_code", respDtoR.getData().getIdNo());
				tsJson.put("c_phone", respDtoR.getData().getPhoneNumber());
				tsJson.put("c_sign", respDtoR.getData().getAccount());
				dto.setTsJson(tsJson);
			} else {
				log.info("获取用户信息失败。错误代码：{},描述{}", respDtoR.getCode(), respDtoR.getMsg());
				resultInfoDto.setResultCode(Boolean.FALSE);
				resultInfoDto.setResultMsg(respDtoR.getMsg());
			}
		} catch (Exception e) {
			log.error("获取用户证书异常：{}", e.getMessage());
			resultInfoDto.setResultCode(Boolean.FALSE);
			resultInfoDto.setResultMsg(e.getMessage());
		}

		return resultInfoDto;
	}


	//获取资方信息: dto 设置了资方信息
	public void doFunderInfo(ContractFlowDto dto) {
		ResultInfoDto resultInfoDto = doFunderInfofeign(dto);
		if (!resultInfoDto.isResultCode()) {
			dto.setResultInfo(resultInfoDto);
		}
	}

	//获取资方信息
	public ResultInfoDto doFunderInfofeign(ContractFlowDto dto) {

		ResultInfoDto resultInfoDto = new ResultInfoDto();
		resultInfoDto.setResultCode(Boolean.TRUE);

		EntEsealQueryReqDto reqDto = new EntEsealQueryReqDto();
		reqDto.setUserType("F");
		reqDto.setUserId(dto.getOrderLogPay().getFunderId());
		reqDto.setGalleryId(dto.getOrderLogPay().getGalleryId());
		try {
			R<EntEsealQueryRespDto> respDtoR = accountServiceFeign.entEsealQuery(reqDto, SecurityConstants.FROM_IN);
			if (respDtoR.isSuccess()) {
				// 获取用户成功，设置用户信息
				JSONObject apJson = dto.getApJson();
				if (apJson == null) {
					apJson = new JSONObject();
				}
				apJson.put("f_sign", respDtoR.getData().getAccount());
				dto.setApJson(apJson);
				dto.setFStatus(respDtoR.getData().getDownloadStatus());

				log.info("订单：{}获取资方信息：{} 。", dto.getOrderId(), respDtoR.getData().getAccount());

			} else {
				log.info("获取资方信息失败。错误代码：{},描述{}", respDtoR.getCode(), respDtoR.getMsg());
				resultInfoDto.setResultCode(Boolean.FALSE);
				resultInfoDto.setResultMsg(respDtoR.getMsg());
			}
		} catch (Exception e) {
			log.error("获取资方证书异常：{}", e.getMessage());
			resultInfoDto.setResultCode(Boolean.FALSE);
			resultInfoDto.setResultMsg(e.getMessage());
		}

		return resultInfoDto;
	}

	//生成合同:dto设置了token
	public void createContractPdf(ContractFlowDto dto) {
		// 选择模板，根据线上还是线下选择模板
		// 设置参数
		// 调用上上签接口
		setTid(dto);
		JSONObject requestBody;
		// 设置变量
		if (ContractTypeEnums.TS.getCode().equals(dto.getContractType())) {
			JSONObject tsJson = dto.getTsJson();
			if (isFailSignM(tsJson)) {
				// 重新获取卖方证书
				ResultInfoDto resultInfoDto = doMerchantInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
			}
			if (isFailSignC(tsJson)) {
				// 重新获取用户证书
				ResultInfoDto resultInfoDto = doCustomerInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
			}
			requestBody = getJsonObjectTS(dto);
		} else {

			JSONObject apJson = dto.getApJson();

			//判断用户账户，卖方账户是否有值
			if (isFailSignM(apJson)) {
				// 重新获取卖方证书
				ResultInfoDto resultInfoDto = doMerchantInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
				// 如果成功，则重新获取apJson的内容
				apJson = dto.getApJson();
			}

			//获取用户信息，直接去核心查询
			CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
			coreCustomerInf.setCustomerId(dto.getOrderLogPay().getCustomerId());
			R<CoreCustomerInf> custInfo = coreFeign.queryCustomerInfByConditionAddFromIn(coreCustomerInf, SecurityConstants.FROM_IN);
			if (custInfo.isFail() || null == custInfo.getData()) {
				log.info("查询用户信息失败，{}", custInfo.getMsg());
				dto.setFail();
				return;
			}
			if (apJson == null) {
				apJson = new JSONObject();
			}
			apJson.put("c_name", custInfo.getData().getIdName());
			dto.setApJson(apJson);

			requestBody = getJsonObjectAP(dto);
		}
		JSONObject resJson = bestSignManager.bestSign(createContractPdfUrl, requestBody, dto.getOrderId());
		if (resJson != null && resJson.getIntValue("errno") == 0) {
			log.info("订单：{} 生成合同文件成功。", dto.getOrderId());
			dto.setTemplateToken(resJson.getJSONObject("data").getString("templateToken"));
		} else {
			// 失败
			log.info("根据模板d生成合同文件相应结果：{}", JSONObject.toJSONString(resJson.getIntValue("errno")));
			ResultInfoDto resultInfoDto = new ResultInfoDto();
			resultInfoDto.setResultCode(Boolean.FALSE);
			resultInfoDto.setResultMsg(String.valueOf(resJson.get("errno")));
			dto.setResultInfo(resultInfoDto);
		}

	}


	private void setTid(ContractFlowDto dto) {
		if (dto.getTid() == null) {
			String templetType = "01";
			if ("00".equals(dto.getOrderLogPay().getBizScenes())) {
				templetType = "00";
			}
			ContractTempletInfo templetInfo = templetInfoManager.getInfoByOrder(dto.getOrderLogPay().getFunderId(), dto.getContractType(), templetType);
			if (templetInfo != null) {
				dto.setTid(templetInfo.getTempletId());
			}
		}

	}

	// 获取合同: dto 设置了contractid
	//根据templetToken 获取合同编号。如果templet 没有值，那就需要回到上一步，重新生成合同文件。
	public void createByTemplate(ContractFlowDto dto) {

		setTid(dto);
		//根据templetToken 获取合同编号

		if (StringUtils.isNotBlank(dto.getTemplateToken())) {
			JSONObject requestBody = new JSONObject();
			requestBody.put("account", commAccount);
			requestBody.put("tid", dto.getTid());
			requestBody.put("templateToken", dto.getTemplateToken());
			requestBody.put("title", dto.getOrderId() + "-" + dto.getContractType());
			try {
				JSONObject resJson = bestSignManager.bestSign(createByTemplateUrl, requestBody, dto.getOrderId());

				if (resJson != null && resJson.getIntValue("errno") == 0) {
					// 获取到合同token
					dto.setContractId(String.valueOf(resJson.getJSONObject("data").getString("contractId")));
					// 将合同id更新到合同记录表中
					orderContractInfoManager.updateContractId(dto.getContractInfoId(), String.valueOf(resJson.getJSONObject("data").getString("contractId")), dto.getContractType());
				} else {
					log.info("获取合同编号响应结果：{}", JSONObject.toJSONString(resJson));
					dto.setFail(String.valueOf(resJson.get("errno")), String.valueOf(resJson.get("errmsg")));
				}
			} catch (Exception e) {
				log.error("调用接口：异常：{}", createByTemplateUrl, e.getMessage());
				dto.setFail();
			}

		} else {
			//如果token为空，则返回上一步。
			log.info("token 为空，返回重新生成合同节点。");
			setContractType(dto);
			if (ContractTypeEnums.TS.getCode().equals(dto.getContractType())) {
				dto.setRetryNode(ContractNodeEnums.TS_NODE_103.getNode());
			} else {
				dto.setRetryNode(ContractNodeEnums.AP_NODE_203.getNode());
			}
		}

	}


	// 签署合同：
	public void signTemplateTS(ContractFlowDto dto) {

		JSONObject requestBody = new JSONObject();
		setTid(dto);
		requestBody.put("contractId", dto.getContractId());
		requestBody.put("tid", dto.getTid());

		JSONObject tsJson = dto.getTsJson();
		JSONObject vars = new JSONObject();

		if (ContractNodeEnums.TS_NODE_105.getNode().equals(dto.getNode())) {
			// 加盖卖家印章
			//判断卖方账户是否有值
			if (isFailSignM(tsJson)) {
				// 重新获取卖方证书
				ResultInfoDto resultInfoDto = doMerchantInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
			}
			JSONObject cmJson1 = new JSONObject();
			cmJson1.put("account", tsJson.get("m_sign"));
			JSONObject cmJson2 = new JSONObject();
			cmJson2.put("account", tsJson.get("m_sign"));
			vars.put("c_m_sign", cmJson1);
			vars.put("t_m_sign", cmJson2);

		} else {
			// 加盖用户印章
			if (isFailSignC(tsJson)) {
				// 重新获取用户证书
				ResultInfoDto resultInfoDto = doCustomerInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
			}
			JSONObject cJson1 = new JSONObject();
			cJson1.put("account", tsJson.get("c_sign"));
			JSONObject cJson2 = new JSONObject();
			cJson2.put("account", tsJson.get("c_sign"));
			vars.put("c_c_sign", cJson1);
			vars.put("s_c_sign", cJson2);

		}
		requestBody.put("vars", vars);
		try {
			JSONObject resJson = bestSignManager.bestSign(signTemplateUrl, requestBody, dto.getOrderId());
			if (resJson != null && resJson.getIntValue("errno") == 0) {
				// 成功
			} else {
				log.info("签署合同异常。{}", resJson.toJSONString());
				dto.setFail();
			}
		} catch (Exception e) {
			log.error("调用签署合同接口:{},异常：{}", signTemplateUrl, e.getMessage());
			dto.setFail();
		}

	}


	// 签署合同
	public void signTemplateAP(ContractFlowDto dto) {
		JSONObject requestBody = new JSONObject();

		requestBody.put("contractId", dto.getContractId());
		requestBody.put("tid", dto.getTid());

		JSONObject apJson = dto.getApJson();
		JSONObject vars = new JSONObject();

		if (ContractNodeEnums.AP_NODE_205.getNode().equals(dto.getNode())) {
			// 加盖卖家印章
			//判断卖方账户是否有值
			if (isFailSignM(apJson)) {
				// 重新获取卖方证书
				ResultInfoDto resultInfoDto = doMerchantInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
			}
			JSONObject cmJson = new JSONObject();
			cmJson.put("account", apJson.get("m_sign"));
			vars.put("a_m_sign", cmJson);

		} else {
			// 加盖资方印章
			if (isFailSignF(apJson)) {
				// 重新获取资方证书
				ResultInfoDto resultInfoDto = doFunderInfofeign(dto);
				if (!resultInfoDto.isResultCode()) {
					dto.setResultInfo(resultInfoDto);
					return;
				}
			}
			JSONObject cJson1 = new JSONObject();
			cJson1.put("account", apJson.get("f_sign"));
			vars.put("r_f_sign", cJson1);
		}
		requestBody.put("vars", vars);
		try {
			JSONObject resJson = bestSignManager.bestSign(signTemplateUrl, requestBody, dto.getOrderId());
			if (resJson != null && resJson.getIntValue("errno") == 0) {
			} else {
				log.info("签署合同异常。{}", resJson.toJSONString());

				dto.setFail();
			}
		} catch (Exception e) {
			log.error("调用签署合同接口:{},异常：{}", signTemplateUrl, e.getMessage());
			dto.setFail();
		}

	}

	// 锁定合同
	public void lockTemplate(ContractFlowDto dto) {

		JSONObject requestBody = new JSONObject();

		if (dto.getContractId() == null) {
			if (ContractTypeEnums.TS.getCode().equals(dto.getContractType())) {
				// 重新进入生成合同流程
				dto.setRetryNode(ContractNodeEnums.TS_NODE_103.getNode());
			} else {
				// 重新进入生成合同流程
				dto.setRetryNode(ContractNodeEnums.AP_NODE_203.getNode());
			}
			return;
		}
		requestBody.put("contractId", dto.getContractId());
		try {
			JSONObject resJson = bestSignManager.bestSign(contractLockfUrl, requestBody, dto.getOrderId());
			if (resJson != null && resJson.getIntValue("errno") == 0) {

			} else {
				dto.setFail();
			}
		} catch (Exception e) {
			log.error("调用签署合同接口:{},异常：{}", signTemplateUrl, e.getMessage());
			dto.setFail();
		}

	}


	private boolean isFailSignF(JSONObject apJson) {
		return apJson == null || apJson.get("f_sign") == null || StringUtils.isBlank(String.valueOf(apJson.get("f_sign")));
	}

	private boolean isFailSignC(JSONObject tsJson) {
		return tsJson == null || tsJson.get("c_sign") == null || StringUtils.isBlank(String.valueOf(tsJson.get("c_sign")));
	}

	private boolean isFailSignM(JSONObject tsJson) {
		return tsJson == null || tsJson.get("m_sign") == null || StringUtils.isBlank(String.valueOf(tsJson.get("m_sign")));
	}


	// 获取设置合同id
	public void setContractId(ContractFlowDto dto) {
		setContractType(dto);
		if (dto.getContractId() == null) {
			OrderContractInfo info = orderContractInfoManager.getById(dto.getContractInfoId());
			if (info != null) {
				if (ContractTypeEnums.TS.getCode().equals(dto.getContractType())) {
					dto.setContractId(info.getTsContractId());
				} else {
					dto.setContractId(info.getApContractId());
				}
			}
		}
	}

	private void setContractType(ContractFlowDto dto) {
		if (dto.getContractType() == null) {
			// 根据节点信息获取合同类型
			dto.setContractType(ContractNodeEnums.getTypeByCode(dto.getNode()));

		}
	}


	//设置参数变量-TS
	private JSONObject getJsonObjectTS(ContractFlowDto dto) {

		JSONObject tsJson = dto.getTsJson();

		JSONObject requestBody = new JSONObject();
		requestBody.put("account", commAccount);
		requestBody.put("tid", dto.getTid());
		//单个变量
		JSONObject templateValues = new JSONObject();
		//变量组:
		JSONObject groupValues = new JSONObject();

		groupValues.put("ts_num", dto.getOrderId() + "-TS");
		groupValues.put("m_name", tsJson.get("m_name"));
		templateValues.put("c_m_addr", tsJson.get("m_addr"));
		templateValues.put("c_m_phone", tsJson.get("m_phone"));
		templateValues.put("c_m_code", tsJson.get("m_code"));

		groupValues.put("c_name", tsJson.get("c_name"));
		templateValues.put("c_c_code", tsJson.get("c_code"));
		templateValues.put("c_c_phone", tsJson.get("c_phone"));
		//日期拆成三个
		if (dto.getOrderLogPay().getOrderPayTime() != null && dto.getOrderLogPay().getOrderPayTime().length() >= 8) {
			String var1 = dto.getOrderLogPay().getOrderPayTime();
			templateValues.put("c_date_y", var1.substring(0, 4));
			templateValues.put("c_date_m", var1.substring(4, 6));
			templateValues.put("c_date_d", var1.substring(6, 8));
		}
		String storeName = "线下门店";
		if ("00".equals(dto.getOrderLogPay().getBizScenes())) {
			storeName = "品牌线上商城";
		}
		templateValues.put("c_store_name", storeName);

		try {
			JSONArray jsonArray = JSONArray.parseArray(String.valueOf(dto.getOrderLogPay().getGoodInfoList()));
			if (jsonArray != null && jsonArray.size() > 0) {
				for (int i = 0; i < jsonArray.size(); i++) {
					JSONObject goodJson = (JSONObject) jsonArray.get(i);
					int index = i + 1;
					if (goodJson != null) {
						templateValues.put("c_good_name" + index, goodJson.getString("goodName"));
						templateValues.put("c_good_num" + index, goodJson.getString("quantity"));
						templateValues.put("c_good_price" + index, convertMoney(goodJson.getString("goodPrice")));
					}
					if (i > 2) {
						break;
					}
				}
			}
		} catch (Exception e) {
			log.error("获取商品信息错误,商品信息为空！");
		}

		groupValues.put("order_sum_amt", convertMoney(dto.getOrderLogPay().getOrderSumAmt()));
		groupValues.put("order_sum_amt_upper", convertMoneyRt(dto.getOrderLogPay().getOrderSumAmt()));
		groupValues.put("order_pay_amt", convertMoney(dto.getOrderLogPay().getOrderPayAmt()));
		groupValues.put("order_pay_amt_upper", convertMoneyRt(dto.getOrderLogPay().getOrderPayAmt()));
		// 设置分期信息
		getStageInfo(dto, templateValues);
		if (dto.getOrderLogPay().getOrderPayTime() != null) {
			String orderPayTime = dto.getOrderLogPay().getOrderPayTime();
			orderPayTime = DateUtils.format(DateUtils.addDate(DateUtils.toDate(orderPayTime, DATE_TIME_19), 7), DATE_TIME_19);
			templateValues.put("c_o_time_y", orderPayTime.substring(0, 4));
			templateValues.put("c_o_time_m", orderPayTime.substring(4, 6));
			templateValues.put("c_o_time_d", orderPayTime.substring(6, 8));
			templateValues.put("c_o_time_h", orderPayTime.substring(8, 10));
			templateValues.put("c_o_time_M", orderPayTime.substring(10, 12));
		}

		groupValues.put("t_num", dto.getOrderId() + "-NT");
		groupValues.put("funder_pay_amt", convertMoney(dto.getOrderLogPay().getFunderPayAmt()));
		if (dto.getOrderLogPay().getOrderPayAmt() != null) {
			templateValues.put("t_funder_pay_amt2_upper", convertMoneyRt(dto.getOrderLogPay().getFunderPayAmt()));
		}

		groupValues.put("order_pay_adjust_amt", convertMoney(dto.getOrderLogPay().getOrderPayAmt().add(dto.getOrderLogPay().getOrderSumAjustAmt())));
		groupValues.put("order_pay_adjust_amt_upper", convertMoneyRt(dto.getOrderLogPay().getOrderPayAmt().add(dto.getOrderLogPay().getOrderSumAjustAmt())));

		JSONObject sysDateJson = getYMD(DateUtils.getDateTime(DateUtils.FORMAT_YYYYMMDD));
		groupValues.put("sys_date_y", sysDateJson.get("y"));
		groupValues.put("sys_date_m", sysDateJson.get("m"));
		groupValues.put("sys_date_d", sysDateJson.get("d"));

		requestBody.put("templateValues", templateValues);
		requestBody.put("groupValues", groupValues);
		return requestBody;
	}

	//设置参数变量-AP
	private JSONObject getJsonObjectAP(ContractFlowDto dto) {

		JSONObject apJson = dto.getApJson();

		JSONObject requestBody = new JSONObject();

		requestBody.put("account", commAccount);
		requestBody.put("tid", dto.getTid());
		//单个变量
		JSONObject templateValues = new JSONObject();
		//变量组:
		JSONObject groupValues = new JSONObject();

		groupValues.put("ap_num", dto.getOrderId() + "-AP");

		groupValues.put("ts_num", dto.getOrderId() + "-TS");

		groupValues.put("c_name", apJson.get("c_name"));

		groupValues.put("m_name", apJson.get("m_name"));

		groupValues.put("order_sum_amt", convertMoney(dto.getOrderLogPay().getOrderSumAmt()));
		groupValues.put("order_pay_amt", convertMoney(dto.getOrderLogPay().getOrderPayAmt()));

		groupValues.put("funder_pay_amt", convertMoney(dto.getOrderLogPay().getFunderPayAmt()));

		groupValues.put("order_pay_adjust_amt", convertMoney(dto.getOrderLogPay().getOrderPayAmt().add(dto.getOrderLogPay().getOrderSumAjustAmt())));

		String stageDelay = getStageDelay(dto);
		templateValues.put("a_s_date", stageDelay);
		if (dto.getOrderLogPay().getFunderPayAmt() != null) {
			groupValues.put("funder_pay_amt_upper", convertMoneyRt(dto.getOrderLogPay().getFunderPayAmt()));
		}
		templateValues.put("m_bank_name", apJson.get("m_bank_name"));
		templateValues.put("m_bank_account", apJson.get("m_bank_account"));
		templateValues.put("m_id", dto.getOrderLogPay().getMerchantId());


		JSONObject sysDateJson = getYMD(DateUtils.getDateTime(DateUtils.FORMAT_YYYYMMDD));

		groupValues.put("sys_date_y", sysDateJson.get("y"));
		groupValues.put("sys_date_m", sysDateJson.get("m"));
		groupValues.put("sys_date_d", sysDateJson.get("d"));

		templateValues.put("re_num", dto.getOrderId() + "-RE");

		if (stageDelay != null && stageDelay.length() >= 10) {
			templateValues.put("a_s_y", stageDelay.substring(0, 4));
			templateValues.put("a_s_m", stageDelay.substring(5, 7));
			templateValues.put("a_s_d", stageDelay.substring(8, 10));
		}

		requestBody.put("templateValues", templateValues);
		requestBody.put("groupValues", groupValues);
		return requestBody;
	}


	/**
	 * 金额格式转换
	 *
	 * @param var
	 * @return
	 */
	private String convertMoney(BigDecimal var) {
		if (var != null) {
			DecimalFormat df = new DecimalFormat("##,##0.00");
			df.setRoundingMode(RoundingMode.HALF_UP);
			return "￥" + df.format(var.doubleValue());
		}
		return "";
	}

	/**
	 * 金额格式转换
	 *
	 * @param var
	 * @return
	 */
	private String convertMoney(String var) {
		if (StringUtils.isNotBlank(var)) {
			DecimalFormat df = new DecimalFormat("##,##0.00");
			df.setRoundingMode(RoundingMode.HALF_UP);
			return "￥" + df.format(Double.valueOf(var));
		}
		return "";
	}

	/**
	 * 金额大写格式化
	 *
	 * @param var
	 * @return
	 */
	private String convertMoneyRt(BigDecimal var) {
		if (var != null) {
			return RMB + NumberChineseFormatter.format(var.doubleValue(), true, true);
		}
		return "";
	}

	public void setOrderInfo(ContractFlowDto dto) {
		if (dto.getOrderLogPay() == null) {
			OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(dto.getOrderId(), null);
			dto.setOrderLogPay(orderLogPay);
		}
	}

	private void getStageInfo(ContractFlowDto dto, JSONObject templateValues) {
		String stageInfo = dto.getOrderLogPay().getStageInfo();
		if (stageInfo != null) {
			JSONArray stageInfoJson = JSONArray.parseArray(stageInfo);
			if (stageInfoJson != null && stageInfoJson.size() > 0) {
				for (int i = 0; i < stageInfoJson.size(); i++) {
					JSONObject varJson = (JSONObject) stageInfoJson.get(i);
					if (varJson != null) {
						if (i > 0) {
							// 设置每期的数据
							String planRepayDate = (String) varJson.get("planRepayDate");
							JSONObject ymd = getYMD(planRepayDate);
							if (ymd != null) {
								templateValues.put("c_s_date" + i + "_y", ymd.get("y"));
								templateValues.put("c_s_date" + i + "_m", ymd.get("m"));
								templateValues.put("c_s_date" + i + "_d", ymd.get("d"));
							}
						}
						if (i == 3) {
							//设置每期付款金额，大写
							templateValues.put("c_stage_pay_amt", convertMoney(varJson.getString("planRepayAmt")));
							templateValues.put("c_stage_pay_amt_upper", convertMoneyRt(new BigDecimal(varJson.getString("planRepayAmt"))));
							String planRepayDate = (String) varJson.get("planRepayDate");
							templateValues.put("t_s_date", DateUtils.yyMMddToyy_MM_dd(planRepayDate));
						}
					}
				}
			}
		}
	}


	private String getStageDelay(ContractFlowDto dto) {
		String stageInfo = dto.getOrderLogPay().getStageInfo();
		if (stageInfo != null) {
			JSONArray stageInfoJson = JSONArray.parseArray(stageInfo);
			if (stageInfoJson != null && stageInfoJson.size() > 0) {
				for (int i = 0; i < stageInfoJson.size(); i++) {
					JSONObject varJson = (JSONObject) stageInfoJson.get(i);
					if (varJson != null && i == 3) {
						String planRepayDate = (String) varJson.get("planRepayDate");
						return DateUtils.yyMMddToyy_MM_dd(planRepayDate);
					}
				}
			}
		}
		return null;
	}


	private JSONObject getYMD(String str) {
		if (StringUtils.isNotBlank(str) && str.length() >= 8) {
			JSONObject ymdJson = new JSONObject();
			ymdJson.put("y", str.substring(0, 4));
			ymdJson.put("m", str.substring(4, 6));
			ymdJson.put("d", str.substring(6, 8));
			return ymdJson;
		}
		return null;
	}

}
