package com.sunyard.woopay.service.order.bestSign;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.data.entity.ContractLogInfo;
import com.sunyard.woopay.service.order.manager.ContractLogInfoManager;
import com.sunyard.woopay.service.order.utils.HttpClientSender;
import com.sunyard.woopay.service.order.utils.RSAUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @description:上上签Api管理类
 * @author: ali.lv
 * @create: 2022/3/28 6:48 下午
 **/
@Slf4j
@Service
@RefreshScope
public class BestSignManager {

	@Value("${bestSign.developerId}")
	private String developerId;

	@Value("${bestSign.privateKey}")
	private String privateKey;

	@Value("${bestSign.serverHost}")
	private String serverHost;

	@Value("${bestSign.urlSignParams}")
	private String urlSignParams;

	@Value("${bestSign.signImageDownloadUrl}")
	private String signImageDownloadUrl;

	@Autowired
	private OssService ossService;

	@Autowired
	private ContractLogInfoManager contractLogInfoManager;

	/**
	 * 批量下载企业签章
	 */
	public R<List<AcctEsealEntInfo>> downloadEntEsealBatch(List<AcctEsealEntInfo> list){
		try {
			log.info("批量从上上签下载企业签章入参{}",list);
			List<AcctEsealEntInfo> downloadSuccList = new ArrayList();
			for(AcctEsealEntInfo acctEsealEntInfo:list){
				AcctEsealEntInfo downloadSucc = new AcctEsealEntInfo();
				downloadSucc.setId(acctEsealEntInfo.getId());
				Boolean flag = signatureImageDownload(acctEsealEntInfo.getApplyId());
				if(!flag){
					log.info("{}下载签章上传至oss服务器失败",acctEsealEntInfo.getApplyId());
					downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
				}else{
					downloadSucc.setEsealFileId(acctEsealEntInfo.getApplyId()+"_sign.png");
					downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
				}
				downloadSuccList.add(downloadSucc);
			}
			return R.ok(downloadSuccList);
		}catch (Exception e){
			log.error("批量下载企业签章异常");
			return R.failed("批量下载企业签章异常");
		}
	}

	/**
	 * 上上签接口总入口
	 * @param requestUrl
	 * @param requestBody
	 * @return
	 */
	public R bestSignEnter(String requestUrl, JSONObject requestBody) {
		try {
			JSONObject bestSignResp = bestSign(requestUrl,requestBody,null);
			if (bestSignResp.getIntValue("errno") != 0 || null == bestSignResp.getJSONObject("data")) {
				return R.failed("调上上签接口异常,失败原因:"+bestSignResp.getIntValue("errno")+bestSignResp.getString("errmsg"));
			}
			return R.ok(bestSignResp.getJSONObject("data"));
		}catch (Exception e){
			log.error("调上上签总方法入异常");
			return R.failed("调上上签总方法入异常");
		}
	}

	/**
	 * 上上签公共入口post
	 */
	public JSONObject bestSign(String requestUrl, JSONObject requestBody, String orderId) {
		try {
			log.info("调上上签接口入参{}", requestBody);
			// 生成一个时间戳参数
			String rtick = RSAUtils.getRtick();
			// 计算参数签名
			String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, requestUrl, rtick, null, requestBody.toJSONString());
			// 签名参数追加为url参数
			String urlParams = String.format(urlSignParams, developerId, rtick, paramsSign);
			// 发送请求
			String responseBody = HttpClientSender.sendHttpPost(serverHost, requestUrl, urlParams, requestBody.toJSONString());
			// 返回结果解析
			JSONObject userObj = JSON.parseObject(responseBody);

			//新增接口调用日志
			saveLog(requestUrl, JSONObject.toJSONString(requestBody), JSONObject.toJSONString(userObj), orderId);

			//返回errno为0，表示成功，其他表示失败
//			if (userObj.getIntValue("errno") == 0) {
//				JSONObject data = userObj.getJSONObject("data");
//				if (data != null) {
//					return data;
//				}
//			}
			return userObj;
		} catch (Exception e) {
			log.error("请求上上签接口【{}】失败:{}", requestBody, e);
			return null;
		}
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
		info.setReqUrl(requestUrl);
		info.setReqParam(requestBody);
		info.setRspInfo(userObj);
		info.setOrderId(orderId);
		contractLogInfoManager.saveLog(info);
	}

	/**
	 * 下载签章图片
	 */
	public boolean signatureImageDownload(String account){
		// 组装url参数
		String urlParams = "account="+account+"&imageName="+"default";
		// 生成一个时间戳参数
		String rtick = RSAUtils.getRtick();
		// 计算参数签名
		String paramsSign = RSAUtils.calcRsaSign(developerId, privateKey, serverHost, signImageDownloadUrl, rtick, urlParams, null);
		// 签名参数追加为url参数
		urlParams = String.format(urlSignParams, developerId, rtick, paramsSign) + "&" + urlParams;
		// 发送请求
		String requestUrl = serverHost + signImageDownloadUrl + urlParams;
		Map<String, Object> response = null;
		try {
			response = HttpClientSender.request("GET", requestUrl, null, null);
			//记录日志
			saveLog(signImageDownloadUrl, account, String.valueOf(response),null);
		} catch (IOException e) {
			log.error("从上上签下载文件异常");
			return false;
		}
		int responseCode = Integer.parseInt(response.get("responseCode").toString());
		byte[] responseBytes = (byte[]) response.get("responseData");
		if(200 != responseCode){
			log.info("上上签【{}】下载文件失败",account);
		}
		String loggerResponseString = HttpClientSender.getLoggerString(responseBytes, 256);
		try{
			//如果转json成功，则下载失败
			JSONObject.parseObject(loggerResponseString);
			return false;
		} catch (Exception e) {
			log.info("String转JSON异常，从上上签下载文件成功");
			InputStream fis = new ByteArrayInputStream(responseBytes);
			//将文件上传至文件服务器
			if(!ossService.upload(account+"_sign.png",fis)){
				log.error("将文件{}上传至文件服务器失败",account);
				return false;
			}
//			String localUrl = "/Users/lvali/Documents/woopay/"+account;
//			try {
//				FileUtils.writeBytesToFile(localUrl, responseBytes);
//			} catch (IOException ioException) {
//				ioException.printStackTrace();
//			}
			return true;
		}

	}
}
