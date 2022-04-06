package com.sunyard.woopay.service.order.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.ContractLogInfo;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.exchange.dto.ApiReqContractDto;
import com.sunyard.woopay.service.order.constant.FileDownloadExpt;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractDownladTypeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import com.sunyard.woopay.service.order.utils.HttpClientSender;
import com.sunyard.woopay.service.order.utils.RSAUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

/**
 * @Author: taoye
 * @Date: 2022/3/29 15:10
 */
@Slf4j
@Service
public class ContractDownLoadManager {

	@Value("${bestSign.developerId}")
	private String developerId;

	@Value("${bestSign.privateKey}")
	private String privateKey;

	@Value("${bestSign.serverHost}")
	private String serverHost;

	@Value("${bestSign.urlSignParams}")
	private String urlSignParams;

	//合同下载方法路径
	@Value("${bestSign.contractDownload}")
	private String method;

	//下载文件的桶名
	@Value("${oss.bucketName}")
	private String bucketName;

	@Autowired
	private OrderContractInfoService orderContractInfoService;

	@Autowired
	private ContractLogInfoManager contractLogInfoManager;

	@Autowired
	private OssService ossService;


	/**
	 * 下载分期合同
	 *
	 * @param tsContractId 分期同id
	 * @return 下载合同是否成功
	 */

	public boolean downloadTsPdf(String tsContractId) {
		if (StringUtils.isNotEmpty(tsContractId)) {

			// 组装url参数
			String urlParams = "contractId=" + tsContractId;
			// 生成一个时间戳参数
			String rtick = RSAUtils.getRtick();
			// 计算参数签名
			String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, method, rtick, urlParams, null);
			// 签名参数追加为url参数
			urlParams = String.format(urlSignParams, developerId, rtick, paramsSign) + "&" + urlParams;

			// 封装get请求的url
			String requestUrl = serverHost + method + urlParams;

			Map<String, Object> response = null;

			try {
				//请求上上签合同下载接口
				response = HttpClientSender.request("GET", requestUrl, null, null);
				//记录日志
				saveLog(method, "contractId=" + tsContractId, String.valueOf(response), null);
			} catch (IOException e) {
				log.error("从上上签下载分期合同异常", e);
				return false;
			}
			//拿到响应码
			int responseCode = Integer.parseInt(response.get("responseCode").toString());
			//拿到响应体
			byte[] responseBytes = (byte[]) response.get("responseData");
			//响应码为200为成功，保存到oss上面去了，修改订单合同表信息
			if (200 == responseCode) {
				log.info("请求上上签合同下载接口成功，分期合同id为{}", tsContractId);
				//判断是不是json
				try {
					String loggerResponseString = HttpClientSender.getLoggerString(responseBytes, 256);
					JSONObject.parseObject(loggerResponseString);
					return false;
				} catch (Exception e) {
					//
					log.info("上上签下载分期合同返回的不是json格式，文件将保存到oss服务器");
					//json失败,说明是文件
					InputStream inputStream = new ByteArrayInputStream(responseBytes);
					//这里就通过用户组合同id,获取合同名称
					OrderContractInfo contractInfo = orderContractInfoService.queryContractInfoByContractId(tsContractId, ContractTypeEnums.TS.getCode());
					if (contractInfo != null) {
						//定义保存合同的文件名称
						DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
						LocalDateTime tsValidDate = contractInfo.getTsValidDate();
						String dateStr = df.format(tsValidDate);
						String fileName = ContractTypeEnums.INSTALL_CONTRACT.getMsg() + "-" + tsContractId + "-" +dateStr + ".pdf";
						log.info("保存到oss服务器上的桶名为:{},分期合同名:{}", bucketName, fileName);
						//String fileName = contractInfo.getTsContractName() + ".pdf";
						//把流保存到oss默认桶的上面去
						boolean b = ossService.upload(fileName, inputStream);
						if (!b) {
							//上传失败,修改合同订单表的文件下载状态为02-未下载
							log.info("分期合同文件保存到oss服务器上失败,分期合同id为{}", tsContractId);
							contractInfo.setTsDownloadType(ContractDownladTypeEnums.DOWN_FAIL.getCode());
							int i = orderContractInfoService.updateDownloadStatus(contractInfo);
							if (i > 0) {
								log.info("修改订单合同表分期合同下载状态为01,修改成功,分期合同id为{}", tsContractId);
								return true;
							} else {
								//修改订单合同表分期合同下载状态失败
								log.info("修改订单合同表分期合同下载状态为01,修改失败,分期合同id为{}", tsContractId);
								throw new BusinessProcessFailException(FileDownloadExpt.TS_UPLOAD_FAIL);
							}
						} else {
							//上传成功，修改合同对象的下载类型，下载文件名
							log.info("分期合同文件保存到oss服务器上成功,分期合同id为{}", tsContractId);
							contractInfo.setTsDownloadType(ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
							contractInfo.setTsContractFileName(fileName);
							contractInfo.setTsBucketName(bucketName);
							int i = orderContractInfoService.updateDownloadStatus(contractInfo);
							if (i > 0) {
								log.info("修改订单合同表分期合同下载状态为02,修改成功,分期合同id为{}", tsContractId);
								return true;
							} else {
								//修改订单合同表分期合同下载状态失败
								log.info("修改订单合同表分期合同下载状态为02,修改失败,分期合同id为{}", tsContractId);
								throw new BusinessProcessFailException(FileDownloadExpt.TS_UPLOAD_FAIL);
							}

						}
					} else {
						//上传失败
						log.info("根据分期合同id，查不到该合同对象，分期合同文件无法保存到oss服务器,分期合同id为{}",tsContractId);
						return false;
					}

				}
			} else {
				//说明异常
				log.info("从上上签下载分期合同发生异常，分期合同id为{}", tsContractId);
				return false;
			}

		}
		log.info("从上上签下载合同失败，参数为分期合同id:{}", tsContractId);
		return false;
	}

	/**
	 * 下载转让合同组
	 *
	 * @param apContractId
	 * @return
	 */
	public boolean downloadApPdf(String apContractId) {
		if (StringUtils.isNotEmpty(apContractId)) {

			// 组装url参数
			String urlParams = "contractId=" + apContractId;
			// 生成一个时间戳参数
			String rtick = RSAUtils.getRtick();
			// 计算参数签名
			String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, method, rtick, urlParams, null);
			// 签名参数追加为url参数
			urlParams = String.format(urlSignParams, developerId, rtick, paramsSign) + "&" + urlParams;

			// 封装get请求的url
			String requestUrl = serverHost + method + urlParams;

			log.info("请求上上签下载转让合同的url:{}",requestUrl);

			Map<String, Object> response = null;

			try {
				//请求上上签合同下载接口
				response = HttpClientSender.request("GET", requestUrl, null, null);
				//记录日志
				saveLog(method, "contractId=" + apContractId, String.valueOf(response), null);
			} catch (IOException e) {
				log.error("从上上签下载转让合同异常", e);
				return false;
			}
			//拿到响应码
			int responseCode = Integer.parseInt(response.get("responseCode").toString());
			log.info("请求上上签下载转让合同的响应码为:{},转让合同id为{}",responseCode,apContractId);
			//拿到响应体
			byte[] responseBytes = (byte[]) response.get("responseData");
			//响应码为200为成功，保存到oss上面去了，修改订单合同表信息
			if (200 == responseCode) {
				log.info("请求上上签合同下载接口成功，转让合同id为{}", apContractId);
				//判断是不是json
				try {
					String loggerResponseString = HttpClientSender.getLoggerString(responseBytes, 256);
					JSONObject.parseObject(loggerResponseString);
					log.error("请求上上签合同下载接口成功，转让合同id为{},但是响应结果是json,说明不是文件流，发生异常", apContractId);
				} catch (Exception e) {
					//json失败,说明是文件
					log.info("从上上签下载转让合同，拿到的是文件，转让合同id为{}", apContractId);
					InputStream inputStream = new ByteArrayInputStream(responseBytes);
					//这里就通过用户组合同id,获取合同名称
					OrderContractInfo contractInfo = orderContractInfoService.queryContractInfoByContractId(apContractId, ContractTypeEnums.AP.getCode());
					if (contractInfo != null) {
						//定义保存合同的文件名称,合同文件名: 合同名-合同编号-合同签署时间
						DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
						LocalDateTime tsValidDate = contractInfo.getApValidDate();
						String dateStr ;
						String fileName;
						try{
							dateStr= df.format(tsValidDate);
							fileName = ContractTypeEnums.APPROVAL_SHEET.getMsg() + "-" + apContractId + "-" + dateStr + ".pdf";}
						catch (Exception ee){
							SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
							 String format = sdf.format(new Date());
							fileName =ContractTypeEnums.APPROVAL_SHEET.getMsg() + "-" + apContractId + "-" + format + ".pdf";
						}

						log.info("保存到oss服务器上的转让合同名:{}", fileName);
						//String fileName =contractInfo.getTsContractName() + ".pdf";
						//把流保存到oss默认桶的上面去
						boolean b = ossService.upload(fileName, inputStream);
						if (!b) {
							//上传失败
							log.info("转让合同文件保存到oss服务器上失败,转让合同id为{}", apContractId);
							contractInfo.setApDownloadType(ContractDownladTypeEnums.DOWN_FAIL.getCode());

							int i = orderContractInfoService.updateDownloadStatus(contractInfo);
							if (i > 0) {
								log.info("转让合同保存到oss服务器上失败了,修改了转让合同状态为未下载,ap_contract_id为{}", apContractId);
							}
							throw new BusinessProcessFailException(FileDownloadExpt.AP_UPLOAD_FAIL);

						} else {
							//上传成功，修改合同对象的下载类型，下载文件名
							contractInfo.setApDownloadType(ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
							contractInfo.setApContractFileName(fileName);
							contractInfo.setApBucketName(bucketName);
							int i = orderContractInfoService.updateDownloadStatus(contractInfo);
							if (i >0 ) {
								log.info("转让合同保存到oss服务器成功，保存转让合同文件名称成功，ap_contract_id为{}", apContractId);
							}else {
								log.info("转让合同保存到oss服务器成功，保存转让合同文件名称失败，ap_contract_id为{}", apContractId);
							}
							log.info("保存转让合同文件到oss服务整体结束，响应成功,ap_contract_id为{}", apContractId);
							return true;
						}
					} else {
						log.info("合同订单表暂无该转让合同id，无法保存到oss服务器，转让合同id为{}", apContractId);
					}
				}

			} else {
				//说明异常
				log.info("从上上签下载合同发生异常，转让合同id为{}", apContractId);
				return false;
			}

		}
		log.info("从上上签下载合同失败，参数为转让合同id:{}", apContractId);
		return false;
	}

	/**
	 * 保存请求信息。
	 *
	 * @param requestUrl
	 * @param requestBody
	 * @param userObj
	 */
	private void saveLog(String requestUrl, String requestBody, String userObj, String orderId) {
		ContractLogInfo info = new ContractLogInfo();
		info.setId(0);
		info.setReqUrl(requestUrl);
		info.setReqParam(requestBody);
		info.setRspInfo(userObj);
		info.setOrderId(orderId);
		contractLogInfoManager.saveLog(info);
	}


	/**
	 * 用户文件下载
	 *
	 * @param apiReqContractDto
	 */
	public R<String> downloadByOrder(ApiReqContractDto apiReqContractDto) {

		log.info("查询订单合同:【{}】" + apiReqContractDto.getOrderId());
		LambdaQueryWrapper<OrderContractInfo> wrapper = Wrappers.lambdaQuery();
		OrderContractInfo info = orderContractInfoService.getOne(wrapper.eq(OrderContractInfo::getOrderId, apiReqContractDto.getOrderId())
				.eq(OrderContractInfo::getCustomerId, apiReqContractDto.getCustomerId()).last("limit 1"));
		if (info != null) {
			return R.ok(info.getTsContractFileName());
		}
		return R.failed();
	}


}
