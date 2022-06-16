package com.sunyard.woopay.service.order.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.CertApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.OrderEsealCustInfo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.ExtDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.bestSign.BestSignManager;
import com.sunyard.woopay.service.order.dto.req.CertInfoReqDto;
import com.sunyard.woopay.service.order.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.CustEsealRegDto;
import com.sunyard.woopay.service.order.dto.resp.CustEsealQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderEsealCustInfoService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.*;

/**
 * @description:电子签章管理类
 * @author: ali.lv
 * @create: 2022/3/28 6:48 下午
 **/
@Slf4j
@Service
public class EsealManager {

	@Autowired
	private OrderEsealCustInfoService orderEsealCustInfoService;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Autowired
	private BestSignManager bestSignManager;

	@Autowired
	private OssService ossService;

	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Value("${bestSign.userRegUrl}")
	private String userRegUrl;

	@Value("${bestSign.applyCertStatusUrl}")
	private String applyCertStatusUrl;

	@Value("${bestSign.certInfoUrl}")
	private String certInfoUrl;

	@Value("${bestSign.getCertInfoUrl}")
	private String getCertInfoUrl;

	@Value("${bestSign.tempDir}")
	private String tempDir;

	/**
	 * 注册个人用户并申请证书
	 * 查询注册信息
	 *
	 * @param reqDto
	 * @return
	 */
	public R<CustEsealQueryRespDto> custEsealQuery(CustEsealQueryReqDto reqDto) {
		try {
			CustEsealQueryRespDto custEsealQueryRespDto = new CustEsealQueryRespDto();
			OrderEsealCustInfo esealCustInfo = new OrderEsealCustInfo();
			//查询客户信息
			CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
			coreCustomerInf.setCustomerId(reqDto.getCustomerId());
			R<CoreCustomerInf> custInfo = coreFeign.queryCustomerInfByConditionAddFromIn(coreCustomerInf, SecurityConstants.FROM_IN);
			if (custInfo.isFail() || null == custInfo.getData()) {
				return R.failed("查询客户信息失败");
			}
			CoreCustomerInf customerInf = custInfo.getData();
			BeanUtils.copyProperties(customerInf, custEsealQueryRespDto);
			custEsealQueryRespDto.setCustomerName(customerInf.getIdName());
			custEsealQueryRespDto.setAccount(customerInf.getCustomerId());

			//查询个人电子签章信息表
			QueryWrapper custEseal = new QueryWrapper();
			custEseal.eq("customer_id", reqDto.getCustomerId());
			OrderEsealCustInfo orderEsealCustInfo = orderEsealCustInfoService.getOne(custEseal);
			if (null != orderEsealCustInfo) {
				custEsealQueryRespDto.setDownloadStatus(orderEsealCustInfo.getDownloadStatus());
				if (CertApplyStatusEnum.ACTIVED.getCode().equals(orderEsealCustInfo.getApplyStatus())) {
					log.info("该用户证书已经申请成功！");
					return R.ok(custEsealQueryRespDto);
				}
				//查询个人证书信息
				log.info("查询证书信息入参{}", orderEsealCustInfo);
				R queryEntCertResp = queryCustCert(orderEsealCustInfo);
				if (queryEntCertResp.isSuccess()) {
					//客户新用户通知
					/*MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
					sendMessageNotifyReqDto.setEventId("EventId_00014");
					EventParam eventParam = new EventParam();
					eventParam.setAddress(customerInf.getPhoneNumber());
					sendMessageNotifyReqDto.setEventParam(eventParam);
					messageNotifyFeign.sendNotify(sendMessageNotifyReqDto,SecurityConstants.FROM_IN);*/
					sendMsg(reqDto, customerInf);
					return R.ok(custEsealQueryRespDto);
				}
			} else {
				//新增个人电子签章信息
				esealCustInfo.setCustomerId(reqDto.getCustomerId());
				esealCustInfo.setApplyId(reqDto.getCustomerId());
				esealCustInfo.setApplyStatus(CertApplyStatusEnum.APPLYING.getCode());
				esealCustInfo.setDownloadStatus(CertDownloadStatusEnum.UNDOWNLOAD.getCode());
				orderEsealCustInfoService.save(esealCustInfo);
			}
			//注册个人用户并申请证书 相同账号多次注册会覆盖之前的信息
			CustEsealRegDto custEsealRegDto = new CustEsealRegDto();
			custEsealRegDto.setAccount(customerInf.getCustomerId());//用户账号
			custEsealRegDto.setName(customerInf.getIdName());//用户名称
			custEsealRegDto.setUserType("1");//个人
			custEsealRegDto.setApplyCert("1");//是否申请证书-申请
			custEsealRegDto.setMobile(customerInf.getPhoneNumber());

			CustEsealRegDto.Credential credential = new CustEsealRegDto.Credential();
			credential.setIdentity(customerInf.getIdNo());
			custEsealRegDto.setCredential(credential);

			//查询个人电子签章信息表
			OrderEsealCustInfo custEsealQuery = orderEsealCustInfoService.getOne(custEseal);
			custEsealQueryRespDto.setDownloadStatus(custEsealQuery.getDownloadStatus());//返回下载状态
			log.info("注册个人用户并申请证书入参：{}", custEsealRegDto);
			JSONObject bestSignResp = bestSignManager.bestSign(userRegUrl, (JSONObject) JSONObject.toJSON(custEsealRegDto), null);
			if (bestSignResp.getIntValue("errno") != 0 || null == bestSignResp.getJSONObject("data")) {
				//更新个人电子签章信息--申请失败
				custEsealQuery.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				orderEsealCustInfoService.updateById(custEsealQuery);
				return R.failed("注册个人用户并申请证书调上上签接口失败,失败原因:" + bestSignResp.getIntValue("errno") + bestSignResp.getString("errmsg"));
			}
			log.info("注册个人用户并申请证书返回taskId【{}】", bestSignResp.getJSONObject("data").getString("taskId"));
			//线程等待5s
			Thread.sleep(5000);
			//异步申请状态查询
			R applyCertStatus = asyncApplyCertStatus(custEsealQuery, bestSignResp.getJSONObject("data").getString("taskId"));
			if (applyCertStatus.isFail()) {
				return R.failed(applyCertStatus.getMsg());
			}
			if (!CertApplyStatusEnum.ACTIVED.getCode().equals(applyCertStatus.getData())) {
				return R.failed("上上签证书状态为吊销");
			}
			sendMsg(reqDto, customerInf);
			return R.ok(custEsealQueryRespDto);
		} catch (Exception e) {
			log.info("查询个人用户申请证书信息异常", e);
			return R.failed("查询个人用户申请证书信息异常");
		}

	}

	/**
	 * 用户首次购物成功，发送消息
	 *
	 * @param reqDto
	 * @param customerInf
	 */
	public void sendMsg(CustEsealQueryReqDto reqDto, CoreCustomerInf customerInf) {

		try {
			//客户新用户通知
			log.info("客户新用户短信通知");
			MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
			sendMessageNotifyReqDto.setEventId("EventId_00014");
			EventParam eventParam = new EventParam();
			Map<String, Object> paramMap = new HashMap<>(2);
			//两个参数

			R<String> linkUrl = intoFeign.getLinkUrl(SecurityConstants.FROM_IN);
			if (linkUrl.isFail()) {
				//这里就短信发送失败
				log.error("获取跳转链接地址失败,新用户短信通知失败,流程结束.{}", linkUrl.getData());
				return;
			}
			//首页跳转链接
			String linkUrlStr = linkUrl.getData();
			if (StringUtils.isNotEmpty(linkUrlStr)) {
				paramMap.put("homeAddr", linkUrl.getData());
				//商户名称
				paramMap.put("merchantName", reqDto.getMerchantName());
				log.info("客户新用户短信通知发送,参数信息:{}", paramMap);
				eventParam.setTemplateParam(paramMap);
				eventParam.setAddress(customerInf.getPhoneNumber());
				sendMessageNotifyReqDto.setEventParam(eventParam);


				messageNotifyFeign.sendNotify(sendMessageNotifyReqDto, SecurityConstants.FROM_IN);

				//更新用户表
				String nowDate = DateUtils.format(new Date(), "yyyyMMddHHmmss");
				String expireTime = DateUtils.addDate(nowDate, 30, DateUtils.STYLE_YYYYMMDDHHMMSS_24);

				ExtDto extUpdate = new ExtDto();
				extUpdate.setUrl_link(linkUrlStr);
				extUpdate.setExpireDate(expireTime);
				CoreCustomerInf customerUpdate = new CoreCustomerInf();
				customerUpdate.setCustomerId(reqDto.getCustomerId());
				customerUpdate.setExt(JSONObject.toJSONString(extUpdate));
//				customerUpdate.setExt(extUpdate);
				log.info("更新客户信息表入参{}", customerUpdate);
				coreFeign.updateCustomerInfo(customerUpdate, SecurityConstants.FROM_IN);
			}
		} catch (Exception e) {
			log.error("新用户短信通知失败,流程结束.{}", e.getMessage());
		}

	}

	/**
	 * 证书异步申请状态查询
	 */
	public R asyncApplyCertStatus(OrderEsealCustInfo orderEsealCustInfo, String taskId) {
		try {
			log.info("证书异步申请状态查询");
			String applyStatus = "";
			boolean stop = false;
			int retryTimes = 0;
			while (!stop) {
				retryTimes++;
				if (retryTimes > 5) {
					return R.failed("未查询到签章申请状态");
				}
				JSONObject requestBody = new JSONObject();
				requestBody.put("taskId", taskId);
				requestBody.put("account", orderEsealCustInfo.getApplyId());
				JSONObject queryApplyStatusResp = bestSignManager.bestSign(applyCertStatusUrl, requestBody, null);
				log.info("证书异步申请状态查询出参{}" + queryApplyStatusResp);
				if (queryApplyStatusResp.getIntValue("errno") != 0 || null == queryApplyStatusResp.getJSONObject("data")) {
					//更新个人电子签章信息--申请失败
					orderEsealCustInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
					orderEsealCustInfoService.updateById(orderEsealCustInfo);
					return R.failed("证书异步申请状态查询,失败原因:" + queryApplyStatusResp.getIntValue("errno") + queryApplyStatusResp.getString("errmsg"));
				}
				JSONObject queryApplyStatusDate = queryApplyStatusResp.getJSONObject("data");
				//新申请，申请中，超时（出现次数较少）重新查询
				if ("1".equals(queryApplyStatusDate.getString("status")) || "2".equals(queryApplyStatusDate.getString("status"))
						|| "3".equals(queryApplyStatusDate.getString("status"))) {
					Thread.sleep(500);
					continue;
				}
				//申请失败，失败重试，无效申请
				if ("-1".equals(queryApplyStatusDate.getString("status")) || "4".equals(queryApplyStatusDate.getString("status"))
						|| "6".equals(queryApplyStatusDate.getString("status"))) {
					return R.failed("证书申请失败，原因【{}】" + queryApplyStatusDate.getString("message"));
				}
				R queryCustCertResp = queryCustCert(orderEsealCustInfo);
				if (queryCustCertResp.isFail()) {
					return R.failed("查询证书详细信息失败" + queryCustCertResp.getMsg());
				}
				applyStatus = (String) queryCustCertResp.getData();
				stop = true;
			}
			return R.ok(applyStatus);
		} catch (Exception e) {
			log.error("证书异步申请状态查询异常", e);
			return R.failed("证书异步申请状态查询异常");
		}
	}

	/**
	 * 查询证书编号
	 * 查询证书详细信息
	 */
	public R queryCustCert(OrderEsealCustInfo orderEsealCustInfo) {
		try {
			log.info("上上签查询证书信息");
			JSONObject requestBody = new JSONObject();
			requestBody.put("account", orderEsealCustInfo.getApplyId());
			JSONObject getCertInfo = bestSignManager.bestSign(getCertInfoUrl, requestBody, null);
			log.info("调上上签查询证书编号出参{}" + getCertInfo);
			if (getCertInfo.getIntValue("errno") != 0 || null == getCertInfo.getJSONObject("data")) {
				//更新个人电子签章信息--申请失败
				orderEsealCustInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				orderEsealCustInfoService.updateById(orderEsealCustInfo);
				return R.failed("查询证书编号失败,失败原因" + getCertInfo.getIntValue("errno") + getCertInfo.getString("errmsg"));
			}
			//调上上签获取证书详细信息
			CertInfoReqDto certInfoReqDto = new CertInfoReqDto();
			certInfoReqDto.setAccount(orderEsealCustInfo.getApplyId());
			certInfoReqDto.setCertId(getCertInfo.getJSONObject("data").getString("certId"));
			log.info("调上上签获取证书详细信息入参{}" + certInfoReqDto);
			JSONObject certInfo = bestSignManager.bestSign(certInfoUrl, (JSONObject) JSONObject.toJSON(certInfoReqDto), null);
			log.info("调上上签获取证书详细信息出参{}" + certInfo);
			if (certInfo.getIntValue("errno") != 0 || null == certInfo.getJSONObject("data")) {
				//更新个人电子签章信息--申请失败
				orderEsealCustInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				orderEsealCustInfoService.updateById(orderEsealCustInfo);
				return R.failed("获取证书详细信息失败,失败原因" + certInfo.getIntValue("errno") + certInfo.getString("errmsg"));
			}
			JSONObject certInfoDate = certInfo.getJSONObject("data");
			//更新签章信息
			orderEsealCustInfo.setCertId(certInfoDate.getString("certId"));
			orderEsealCustInfo.setSubjectDn(certInfoDate.getString("subjectDN"));
			orderEsealCustInfo.setIssuerDn(certInfoDate.getString("issuerDN"));
			orderEsealCustInfo.setCertStartTime(certInfoDate.getString("startTime"));
			orderEsealCustInfo.setCertStopTime(certInfoDate.getString("stopTime"));
			orderEsealCustInfo.setCertRevokedTime(certInfoDate.getString("revokedTime"));
			orderEsealCustInfo.setCertRevokedReason(certInfoDate.getString("revokedReason"));
			orderEsealCustInfo.setApplyStatus(certInfoDate.getString("status"));
			orderEsealCustInfoService.updateById(orderEsealCustInfo);
			return R.ok(orderEsealCustInfo.getApplyStatus());
		} catch (Exception e) {
			log.error("证书查询异常", e);
			return R.failed("证书查询异常");
		}
	}

	/**
	 * 下载个人电子签章图片
	 */
	@XxlJob("getCustSignatureImage")
	public void getCustSignatureImage() {
		try {
			//查询个人电子签章信息表
			log.info("下载个人电子签章图片开始");
			QueryWrapper custEseal = new QueryWrapper();
			custEseal.in("download_status", CertDownloadStatusEnum.SIDNED.getCode(), CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
			List<OrderEsealCustInfo> orderEsealCustInfoList = orderEsealCustInfoService.list(custEseal);
			if (orderEsealCustInfoList.isEmpty()) {
				log.info("没有未下载的个人电子签章图片");
			} else {
				List<OrderEsealCustInfo> downloadSuccList = new ArrayList();
				for (OrderEsealCustInfo orderEsealCustInfo : orderEsealCustInfoList) {
					OrderEsealCustInfo downloadSucc = new OrderEsealCustInfo();
					Boolean flag = bestSignManager.signatureImageDownload(orderEsealCustInfo.getApplyId());
					downloadSucc.setId(orderEsealCustInfo.getId());
					if (!flag) {
						log.info("{}下载签章上传至oss服务器失败", orderEsealCustInfo.getCustomerId());
						downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
//						continue;
					} else {
						downloadSucc.setEsealFileId(orderEsealCustInfo.getApplyId() + "_sign.png");
						downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
					}
					downloadSuccList.add(downloadSucc);
				}
				if (!downloadSuccList.isEmpty()) {
					orderEsealCustInfoService.updateBatchById(downloadSuccList);
				}
			}
			log.info("下载个人电子签章图片完成");
		} catch (Exception e) {
			log.error("下载个人电子签章图片异常", e);
		}
	}

	/**
	 * 前端下载个人签章
	 */
	public void downloadCustEseal(String account, HttpServletResponse response) {
		try {
			log.info("前端下载个人签章入参:【{}】" + account);

			//查询企业电子签章信息
			QueryWrapper entEseal = new QueryWrapper();
			entEseal.eq("apply_id", account);
			OrderEsealCustInfo esealCustInfo = orderEsealCustInfoService.getOne(entEseal);
			if (null == esealCustInfo) {
				log.error("查询个人电子签章信息失败");
				return;
			}
			if (CertDownloadStatusEnum.DOWNLOAD.getCode().equals(esealCustInfo.getDownloadStatus())) {
				log.info("该签章已从上上签下载，直接去oss中下载");
			} else if (CertDownloadStatusEnum.SIDNED.getCode().equals(esealCustInfo.getDownloadStatus()) ||
					CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode().equals(esealCustInfo.getDownloadStatus())) {
				log.info("该签章已生成，还未从上上签下载或下载失败，需要先去上上签下载");
				//从上上签下载签章图片至oss服务器
				Boolean flag = bestSignManager.signatureImageDownload(account);
				if (!flag) {
					log.info("{}下载签章上传至oss服务器失败", account);
					return;
				}
				esealCustInfo.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
				esealCustInfo.setEsealFileId(esealCustInfo.getApplyId() + "_sign.png");
				orderEsealCustInfoService.updateById(esealCustInfo);
			} else {
				log.info("该证书未生成签章，不可下载");
				return;
			}
			File entEsealFile = ossService.download(account + "_sign.png", tempDir);
			InputStream fis = new BufferedInputStream(new FileInputStream(entEsealFile));
			byte[] buffer = new byte[fis.available()];
			fis.read(buffer);

			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(entEsealFile.getName(), "UTF-8"));
			response.setHeader("Content-Length", "" + entEsealFile.length());
			response.setContentType("application/octet-stream");

			OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
			oStream.write(buffer);
			oStream.flush();
			oStream.close();
			fis.close();
			boolean delete = entEsealFile.delete();
			log.info("删除文件-------{},{}", entEsealFile.getName(), delete);
		} catch (Exception e) {
			log.info("前端下载个人电子签章图片异常", e);
		}
	}


}
