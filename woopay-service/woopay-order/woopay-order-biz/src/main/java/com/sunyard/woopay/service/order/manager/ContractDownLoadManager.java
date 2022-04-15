package com.sunyard.woopay.service.order.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.ContractLogInfo;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.exchange.dto.ApiReqContractDto;
import com.sunyard.woopay.service.order.dto.req.OrderContractFileDto;
import com.sunyard.woopay.service.order.enums.ContractStatusEnum;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractDownladTypeEnums;
import com.sunyard.woopay.service.order.sendMerchant.enums.ContractTypeEnums;
import com.sunyard.woopay.service.order.service.OrderContractInfoService;
import com.sunyard.woopay.service.order.utils.HttpClientSender;
import com.sunyard.woopay.service.order.utils.RSAUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
		return downloadPdf(tsContractId, ContractTypeEnums.TS.getCode());
	}

	/**
	 * 下载转让合同组
	 *
	 * @param apContractId
	 * @return
	 */

	public boolean downloadApPdf(String apContractId) {
		return downloadPdf(apContractId, ContractTypeEnums.AP.getCode());
	}

	public boolean downloadPdf(String contractId, String contractType) {
		if (StringUtils.isNotEmpty(contractId)) {

			//封装上上签文件下载的url
			String requestUrl = constructReqUrl(contractId);
			//请求上上签，拿到结果
			Map<String, Object> response = downloadContractFromBestsign(requestUrl, contractId, contractType);

			if (response != null) {
				//拿到响应码
				int responseCode = Integer.parseInt(response.get("responseCode").toString());
				log.info("请求上上签下载{}的响应码为:{},合同id为{}", contractType, responseCode, contractId);
				//拿到响应体
				byte[] responseBytes = (byte[]) response.get("responseData");

				//判断上上签响应结果是否是文件流，如果是返回文件名，不是返回null
				String fileName = constructFileName(responseCode, responseBytes, contractId, contractType);
				if (fileName != null) {
					//说明文件名构造出来了
					InputStream inputStream = new ByteArrayInputStream(responseBytes);

					//保存到oss上面去
					boolean b = ossService.upload(fileName, inputStream);

					OrderContractFileDto contractInfo = new OrderContractFileDto();
					if (!b) {
						//保存失败到oss
						log.info("保存文件类型为{},合同id为{}到oss失败", contractType, contractId);
						// 修改数据结果
						boolean i = false;

						//修改为未下载，添加错误描述
						if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)) {
							contractInfo.setContractId(contractId);
							contractInfo.setContractType(ContractTypeEnums.AP.getCode());
							contractInfo.setDownloadType(ContractDownladTypeEnums.DOWN_FAIL.getCode());
							contractInfo.setDownloadErrDesc("从上上签拿到文件流成功,但保存到oss服务器上失败");
							i = orderContractInfoService.updateDownloadStatusByContractId(contractInfo);
							if (i) {
								log.info("修改合同类型为{},合同id为{}的下载类型为01未下载,添加文件下载错误描述:从上上签拿到文件流成功,但保存到oss服务器上失败,执行成功",
										ContractTypeEnums.AP.getCode(), contractId);
							} else {
								log.error("修改合同类型为{},合同id为{}的下载类型为01未下载,添加文件下载错误描述.该操作执行失败",
										ContractTypeEnums.AP.getCode(), contractId);
							}
						} else {
							contractInfo.setContractId(contractId);
							contractInfo.setContractType(ContractTypeEnums.TS.getCode());
							contractInfo.setDownloadType(ContractDownladTypeEnums.DOWN_FAIL.getCode());
							contractInfo.setDownloadErrDesc("从上上签拿到文件流成功,但保存到oss服务器上失败");
							i = orderContractInfoService.updateDownloadStatusByContractId(contractInfo);
							if (i) {
								log.info("修改合同类型未{},id为{}的下载类型为01未下载,添加文件下载错误描述:从上上签拿到文件流成功,但保存到oss服务器上失败",
										ContractTypeEnums.TS.getCode(), contractId);
							} else {
								log.error("修改合同类型为{},id为{}的下载类型为01未下载,添加文件下载错误描述.该操作执行失败",
										ContractTypeEnums.TS.getCode(), contractId);
							}
						}


					} else {
						//保存到oss成功
						log.info("保存文件类型为{},合同id为{}到oss成功", contractType, contractId);
						//修改返回结果
						boolean i = false;
						if (contractInfo != null) {
							if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)) {
								//修改为已下载
								contractInfo.setContractId(contractId);
								contractInfo.setContractType(ContractTypeEnums.AP.getCode());
								contractInfo.setDownloadType(ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
								contractInfo.setBucketName(bucketName);
								contractInfo.setContractFileName(fileName);
								contractInfo.setDownloadErrDesc("");
								i = orderContractInfoService.updateDownloadStatusByContractId(contractInfo);
								if (i) {
									log.info("修改合同id为{}的下载类型为{}", contractId, ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
									return true;
								} else {
									log.error("修改合同id为{}的下载类型为{}该操作执行失败", contractId, ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
								}
							} else {
								//转让合同
								contractInfo.setContractType(ContractTypeEnums.TS.getCode());
								contractInfo.setContractId(contractId);
								contractInfo.setDownloadType(ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
								contractInfo.setBucketName(bucketName);
								contractInfo.setContractFileName(fileName);
								contractInfo.setDownloadErrDesc("");
								i = orderContractInfoService.updateDownloadStatusByContractId(contractInfo);
								if (i) {
									log.info("修改合同类型为{}，id为{}的下载类型为{}",
											contractType, contractId, ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
									return true;
								} else {
									log.error("修改合同类型为{}，id为{}的下载类型为{},该操作执行失败",
											contractType, contractId, ContractDownladTypeEnums.DOWN_SUCCESS.getCode());
								}
							}
						}
					}
				}
			}


		}
		log.info("调用从上上签下载合同失败,合同id:{}", contractId);
		return false;
	}

	/**
	 * 根据合同id构造请求上上签下载合同的url
	 *
	 * @param contractId 合同id
	 * @return
	 */
	private String constructReqUrl(String contractId) {
		log.info("请求上上签的根据合同id下载合同文件的contractId为:{}", contractId);
		// 组装url参数
		String urlParams = "contractId=" + contractId;
		// 生成一个时间戳参数
		String rtick = RSAUtils.getRtick();
		// 计算参数签名
		String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, method, rtick, urlParams, null);
		// 签名参数追加为url参数
		urlParams = String.format(urlSignParams, developerId, rtick, paramsSign) + "&" + urlParams;

		// 封装get请求的url
		String requestUrl = serverHost + method + urlParams;
		log.info("封装请求上上签的根据合同id下载合同文件的url为:{}", requestUrl);
		return requestUrl;
	}


	/**
	 * 调用上上签下载合同文档接口
	 *
	 * @param requestUrl   请求url
	 * @param contractType 合同类型分为 分期合同或者转让合同
	 * @return
	 */
	private Map<String, Object> downloadContractFromBestsign(String requestUrl, String contractId, String contractType) {
		Map response = null;
		try {
			//请求上上签合同下载接口
			response = HttpClientSender.request("GET", requestUrl, null, null);
			//记录日志
			if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)) {
				//商务合同组 应收账款债券转让申请书及保理商核准单
				log.info("请求上上签下载{},合同id为{},请求url为{}", ContractTypeEnums.APPROVAL_SHEET.getMsg(), contractId, requestUrl);
			} else {
				//分期合同 分期付款合同书
				log.info("请求上上签下载{},合同id为{},请求url为{}", ContractTypeEnums.INSTALL_CONTRACT.getMsg(), contractId, requestUrl);
			}
			//保存到合同日志表
			saveLog(method, "contractId=" + contractId, String.valueOf(response), null);
		} catch (IOException e) {
			log.error("请求上上签下载合同发送异常", e);
			OrderContractInfo contractInfo = orderContractInfoService.queryContractInfoByContractId(contractId, contractType);
			//修改合同订单表结果,默认修改失败
			int i = 0;
			if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)) {
				//转让合同，商务合同
				if (contractInfo != null) {
					contractInfo.setApDownloadErrDesc("请求上上签下载合同文件发送异常");
					i = orderContractInfoService.updateDownloadStatus(contractInfo);
				}
			} else {
				//分期合同
				if (contractInfo != null) {
					contractInfo.setTsDownloadErrDesc("请求上上签下载合同文件发送异常");
					i = orderContractInfoService.updateDownloadStatus(contractInfo);
				}
			}
			if (i > 0) {
				log.info("修改订单合同表的{}合同文件下载错误描述成功", contractType);
			} else {
				log.info("修改订单合同表的{}合同文件下载错误描述失败", contractType);
			}
		}
		return response;
	}

	/**
	 * 构造保存到oss服务器上的文件名
	 *
	 * @param responseCode  上上签返回响应码 200成功，500失败
	 * @param responseBytes
	 * @param contractId
	 * @param contractType
	 * @return
	 */
	private String constructFileName(int responseCode, byte[] responseBytes, String contractId, String contractType) {

		log.info("请求上上签合同下载接口成功，返回的状态码为{}", responseCode);
		if(200 == responseCode){
			//判断是不是json
			try {
				String loggerResponseString = HttpClientSender.getLoggerString(responseBytes, 256);
				JSONObject.parseObject(loggerResponseString);
			} catch (Exception e) {
				//json失败,说明是文件，保存到oss
				InputStream inputStream = new ByteArrayInputStream(responseBytes);
				OrderContractInfo contractInfo = orderContractInfoService.queryContractInfoByContractId(contractId, contractType);
				if (contractInfo != null) {
					DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMdd");
					String fileName = "";
					//有这份合同文件
					if (ContractTypeEnums.AP.getCode().equalsIgnoreCase(contractType)) {
						//转让合同
						if (ContractStatusEnum.DOWNLOADED_CONTRACT.getCode().equals(contractInfo.getApContractStatus())){

							//定义保存合同的文件名称,合同文件名: 合同名-合同编号-合同签署时间
							LocalDateTime apValidDate = contractInfo.getApValidDate();
							String apValidDateStr = df.format(apValidDate);
							if (StringUtils.isNotEmpty(contractInfo.getApContractName())) {
								fileName = contractInfo.getApContractName() + ".pdf";
								log.info("保存到oss服务器上的合同名:{}", fileName);
								return fileName;
							} else if (StringUtils.isNotEmpty(contractInfo.getOrderId())) {
								fileName = ContractTypeEnums.APPROVAL_SHEET.getMsg() + "-" + contractInfo.getOrderId() + "-" + apValidDateStr + ".pdf";
								log.info("保存到oss服务器上的合同名:{}", fileName);
								return fileName;
							} else {
								log.error("转让合同名称没有生成,无法从上上签下载合同文件");
							}
						}
					} else {
						//分期合同 用户合同 TS
						if (ContractStatusEnum.DOWNLOADED_CONTRACT.getCode().equalsIgnoreCase(contractInfo.getTsContractStatus())){
							//合同状态已锁定
							LocalDateTime tsValidDate = contractInfo.getTsValidDate();
							String tsValidDateStr = df.format(tsValidDate);
							if (StringUtils.isNotEmpty(contractInfo.getTsContractName())) {
								fileName = contractInfo.getTsContractName() + ".pdf";
								log.info("保存到oss服务器上的合同名:{}", fileName);
								return fileName;
							} else if (StringUtils.isNotEmpty(contractInfo.getOrderId())) {
								fileName = ContractTypeEnums.INSTALL_CONTRACT.getMsg() + "-" + contractInfo.getOrderId() + "-" + tsValidDateStr + ".pdf";
								log.info("保存到oss服务器上的合同名:{}", fileName);
								return fileName;
							} else {
								log.error("分期合同名称没有生成,无法从上上签下载分期合同文件");
							}
						}

					}

				}
			}
		}

		return null;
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
			String fileName = info.getTsContractFileName();
			if (StringUtils.isEmpty(fileName) || StringUtils.isEmpty(info.getApContractFileName())) {
				//异步下载合同
				downContractAgain(info);
			}
			return R.ok(fileName);
		}
		return R.failed();
	}

	/**
	 * 对两份合同文件进行二次补充下载
	 *
	 * @param orderContractInfo
	 */

	@Async()
	public void downContractAgain(OrderContractInfo orderContractInfo) {
		//TS合同文件未下载
		if (!ContractDownladTypeEnums.DOWN_SUCCESS.getCode().equals(orderContractInfo.getTsDownloadType())) {
			//Ts合同锁定状态
			if (ContractStatusEnum.DOWNLOADED_CONTRACT.getCode().equalsIgnoreCase(orderContractInfo.getTsContractStatus())) {
				//ts合同id非空
				if (StringUtils.isNotEmpty(orderContractInfo.getTsContractId())) {
					log.info("对分期合同进行二次下载,合同id:{}", orderContractInfo.getTsContractId());
					downloadTsPdf(orderContractInfo.getTsContractId());
				}
			}
		}

		//AP合同文件未下载
		if (!ContractDownladTypeEnums.DOWN_SUCCESS.getCode().equals(orderContractInfo.getApDownloadType())) {
			//AP合同锁定状态
			if (ContractStatusEnum.DOWNLOADED_CONTRACT.getCode().equalsIgnoreCase(orderContractInfo.getApContractStatus())) {
				//AP合同id非空
				if (StringUtils.isNotEmpty(orderContractInfo.getApContractId())) {
					log.info("对转让合同进行二次下载,合同id为{}", orderContractInfo.getApContractId());
					downloadApPdf(orderContractInfo.getApContractId());
				}
			}
		}

	}

}
