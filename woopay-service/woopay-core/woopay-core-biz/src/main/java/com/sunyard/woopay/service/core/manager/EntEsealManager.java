package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.service.core.dto.req.CoreOrganQueryDto;
import com.kuye.chydan.service.core.dto.req.EntEsealQueryReqDto;
import com.kuye.chydan.service.core.dto.resp.CoreOrganResultDto;
import com.kuye.chydan.service.core.dto.resp.EntEsealQueryRespDto;
import com.kuye.chydan.service.order.dto.req.CertInfoReqDto;
import com.kuye.chydan.service.order.dto.req.EntEsealRegDto;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.BestSignReqDto;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.CertApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.rpc.service.BestSignService;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.service.core.dto.req.UserIncomeApplyReqDto;
import com.sunyard.woopay.service.core.service.AcctEsealEntInfoService;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * @description:电子签章管理类
 * @author: ali.lv
 * @create: 2022/3/28 6:48 下午
 **/
@Slf4j
@Service
public class EntEsealManager {

	@Autowired
	private AcctEsealEntInfoService acctEsealEntInfoService;

	@Autowired
	private AcctLogApplyService acctLogApplyService;

	@Autowired
	private BestSignService bestSignService;

	@Autowired
	private CoreInnerInvokeManager coreInnerInvokeManager;

	@Autowired
	private AcctInfoMainMapper acctInfoMainMapper;

	@Autowired
	private OssService ossService;

	@Value("${bestSign.entRegUrl}")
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
	 * 注册企业用户并申请证书
	 * 查询注册信息
	 *
	 * @param reqDto
	 * @return
	 */
	@Klock(keys = {"#reqDto.userId"})
	public R entEsealQuery(EntEsealQueryReqDto reqDto) {
		try {
			EntEsealQueryRespDto entEsealQueryRespDto = new EntEsealQueryRespDto();
			AcctEsealEntInfo esealEntInfo = new AcctEsealEntInfo();
			//查询企业信息
			CoreOrganQueryDto coreOrganQueryDto = new CoreOrganQueryDto();
			BeanUtils.copyProperties(reqDto, coreOrganQueryDto);
			log.info("查询企业信息入参{}", coreOrganQueryDto);
			R organInfo = coreInnerInvokeManager.queryOrganInfo(coreOrganQueryDto);
			if (organInfo.isFail() || null == organInfo.getData()) {
				return R.failed("查询企业信息失败");
			}
			CoreOrganResultDto coreOrganResultDto = (CoreOrganResultDto) organInfo.getData();
			log.info("查询企业信息出参{}", coreOrganResultDto);
			BeanUtils.copyProperties(coreOrganResultDto, entEsealQueryRespDto);
			entEsealQueryRespDto.setAccount(coreOrganResultDto.getUnifiedSocialCreditCode());

			// 查询电子账号信息
			AcctInfoMain acctInfoMain = acctInfoMainMapper.selectOne(
					Wrappers.<AcctInfoMain>query().lambda()
							.eq(AcctInfoMain::getBlngSrcTp, reqDto.getUserType())
							.eq(AcctInfoMain::getBlngSrcId, reqDto.getUserId())
							.eq(AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
			log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
			if (null == acctInfoMain) {
				return R.failed("未查询到电子账户记录！");
			}
			//收款用户 ID
			entEsealQueryRespDto.setAcctNo(acctInfoMain.getOutUserId());
			entEsealQueryRespDto.setAcctName(coreOrganResultDto.getUserName());

			//查询客服电话
			QueryWrapper serviceQuery = new QueryWrapper();
			serviceQuery.eq("blng_src_id", reqDto.getUserId());
			serviceQuery.eq("blng_src_tp", reqDto.getUserType());
			serviceQuery.eq("gallery_id", reqDto.getGalleryId());
			serviceQuery.eq("apply_type", AcctOpenProcessEnum.INTO_PIECE_APPLY.getCode());
			serviceQuery.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
			AcctLogApply acctLogApply = acctLogApplyService.getOne(serviceQuery);
			if (null == acctLogApply) {
				return R.failed("查询客服电话失败");
			}
			UserIncomeApplyReqDto userIncomeApplyReqDto = JSONUtil.toBean(JSONUtil.toJsonStr(acctLogApply.getApplyData()), UserIncomeApplyReqDto.class);
			//客服电话
			entEsealQueryRespDto.setPhoneNumber(userIncomeApplyReqDto.getServicePhone());

			//查询企业电子签章信息表
			QueryWrapper entEseal = new QueryWrapper();
			entEseal.eq("user_type", reqDto.getUserType());
			entEseal.eq("user_id", reqDto.getUserId());
			AcctEsealEntInfo acctEsealEntInfo = acctEsealEntInfoService.getOne(entEseal);
			if (null != acctEsealEntInfo) {
				entEsealQueryRespDto.setDownloadStatus(acctEsealEntInfo.getDownloadStatus());
				if (CertApplyStatusEnum.ACTIVED.getCode().equals(acctEsealEntInfo.getApplyStatus())) {
					log.info("该企业证书已经申请成功！");
					return R.ok(entEsealQueryRespDto);
				}
				//查询企业证书信息
				log.info("查询证书信息入参{}", acctEsealEntInfo);
				R queryEntCertResp = queryEntCert(acctEsealEntInfo);
				if (queryEntCertResp.isSuccess()) {
					return R.ok(entEsealQueryRespDto);
				}
			} else {
				//新增企业电子签章信息
				log.info("新增企业电子签章信息");
				esealEntInfo.setUserType(reqDto.getUserType());
				esealEntInfo.setUserId(reqDto.getUserId());
				esealEntInfo.setApplyId(coreOrganResultDto.getUnifiedSocialCreditCode());
				esealEntInfo.setApplyStatus(CertApplyStatusEnum.APPLYING.getCode());
				esealEntInfo.setDownloadStatus(CertDownloadStatusEnum.UNDOWNLOAD.getCode());
				acctEsealEntInfoService.save(esealEntInfo);
			}
			//注册企业用户并申请证书
			EntEsealRegDto entEsealRegDto = new EntEsealRegDto();
			entEsealRegDto.setAccount(coreOrganResultDto.getUnifiedSocialCreditCode());//用户账号
			entEsealRegDto.setName(coreOrganResultDto.getUserName());//企业名称
			entEsealRegDto.setUserType("2");//用户类型-企业
			entEsealRegDto.setApplyCert("1");//是否申请证书-申请
			entEsealRegDto.setMobile(coreOrganResultDto.getPhoneNumber());

			EntEsealRegDto.Credential credential = new EntEsealRegDto.Credential();
			credential.setRegCode(coreOrganResultDto.getUnifiedSocialCreditCode());
			credential.setLegalPerson(coreOrganResultDto.getConsigneeName());//经办人姓名
			credential.setLegalPersonIdentity(coreOrganResultDto.getConsigneeCredentialNumber());//经办人证件号码
			credential.setLegalPersonIdentityType(coreOrganResultDto.getConsigneeCredentialType());//经办人证件类型 因为中金开户证件类型必须为0身份证，所以此处不做转换
			credential.setContactMobile(coreOrganResultDto.getConsigneeContactNumber());//经办人手机号
			entEsealRegDto.setCredential(credential);

			//查询企业电子签章信息表
			AcctEsealEntInfo entEsealInfo = acctEsealEntInfoService.getOne(entEseal);

			log.info("注册企业用户并申请证书入参：{}", entEsealRegDto);
			BestSignReqDto bestSignReqDto = new BestSignReqDto();
			bestSignReqDto.setRequestUrl(userRegUrl);
			bestSignReqDto.setRequestBody((JSONObject) JSONObject.toJSON(entEsealRegDto));
			JSONObject bestSignResp = bestSignService.bestSign(userRegUrl, (JSONObject) JSONObject.toJSON(entEsealRegDto));
			if (bestSignResp.getIntValue("errno") != 0 || null == bestSignResp.getJSONObject("data")) {
				//更新企业电子签章信息--申请失败
				entEsealInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				acctEsealEntInfoService.updateById(entEsealInfo);
				return R.failed("注册企业并申请证书调上上签接口失败,失败原因:" + bestSignResp.getIntValue("errno") + bestSignResp.getString("errmsg"));
			}
			log.info("注册企业用户并申请证书返回taskId【{}】", bestSignResp.getJSONObject("data").getString("taskId"));
			//线程等待5s
			Thread.sleep(5000);
			//异步申请状态查询
			R applyCertStatus = asyncApplyCertStatus(entEsealInfo, bestSignResp.getJSONObject("data").getString("taskId"));
			if (applyCertStatus.isFail()) {
				return R.failed(applyCertStatus.getMsg());
			}
			entEsealQueryRespDto.setDownloadStatus(entEsealInfo.getDownloadStatus());
			if (!CertApplyStatusEnum.ACTIVED.getCode().equals(applyCertStatus.getData())) {
				return R.failed("上上签证书状态为吊销");
			}
			return R.ok(entEsealQueryRespDto);
		} catch (Exception e) {
			log.info("查询企业用户申请证书信息异常", e);
			return R.failed("查询企业用户申请证书信息异常");
		}
	}

	/**
	 * 证书异步申请状态查询
	 */
	public R asyncApplyCertStatus(AcctEsealEntInfo acctEsealEntInfo, String taskId) {
		try {
			String applyStatus = "";
			BestSignReqDto bestSignReqDto = new BestSignReqDto();
			log.info("证书异步申请状态查询");
			boolean stop = false;
			int retryTimes = 0;
			while (!stop) {
				retryTimes++;
				if (retryTimes > 5) {
					return R.failed("未查询到签章申请状态");
				}
				JSONObject requestBody = new JSONObject();
				requestBody.put("taskId", taskId);
				requestBody.put("account", acctEsealEntInfo.getApplyId());
				bestSignReqDto.setRequestUrl(applyCertStatusUrl);
				bestSignReqDto.setRequestBody(requestBody);
				log.info("证书异步申请状态查入参{}" + bestSignReqDto);

				JSONObject queryApplyStatusResp = bestSignService.bestSign(applyCertStatusUrl, requestBody);
				log.info("证书异步申请状态查询出参{}" + queryApplyStatusResp);
				if (queryApplyStatusResp.getIntValue("errno") != 0 || null == queryApplyStatusResp.getJSONObject("data")) {
					//更新企业电子签章信息--申请失败
					acctEsealEntInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
					acctEsealEntInfoService.updateById(acctEsealEntInfo);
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
				R queryEntCertResp = queryEntCert(acctEsealEntInfo);
				if (queryEntCertResp.isFail()) {
					return R.failed("查询证书详细信息失败,原因:" + queryEntCertResp.getMsg());
				}
				applyStatus = (String) queryEntCertResp.getData();
				stop = true;
			}
			return R.ok(applyStatus);
		} catch (Exception e) {
			log.info("证书异步申请状态查询异常", e);
			return R.failed("证书异步申请状态查询异常");
		}
	}

	/**
	 * 查询证书编号
	 * 查询证书详细信息
	 */
	public R queryEntCert(AcctEsealEntInfo acctEsealEntInfo) {
		try {
			BestSignReqDto bestSignReqDto = new BestSignReqDto();
			//调上上签查询证书编号
			JSONObject requestBody = new JSONObject();
			requestBody.put("account", acctEsealEntInfo.getApplyId());
			bestSignReqDto.setRequestUrl(getCertInfoUrl);
			bestSignReqDto.setRequestBody(requestBody);
			log.info("调上上签查询证书编号入参{}", bestSignReqDto);

			JSONObject getCertInfo = bestSignService.bestSign(getCertInfoUrl, requestBody);
			log.info("调上上签查询证书编号出参{}" + getCertInfo);
			if (getCertInfo.getIntValue("errno") != 0 || null == getCertInfo.getJSONObject("data")) {
				//更新企业电子签章信息--申请失败
				acctEsealEntInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				acctEsealEntInfoService.updateById(acctEsealEntInfo);
				return R.failed("查询证书编号失败,失败原因" + getCertInfo.getIntValue("errno") + getCertInfo.getString("errmsg"));
			}
			//调上上签获取证书详细信息
			CertInfoReqDto certInfoReqDto = new CertInfoReqDto();
			certInfoReqDto.setAccount(acctEsealEntInfo.getApplyId());
			certInfoReqDto.setCertId(getCertInfo.getJSONObject("data").getString("certId"));
			log.info("调上上签获取证书详细信息入参{}" + certInfoReqDto);
			bestSignReqDto.setRequestUrl(certInfoUrl);
			bestSignReqDto.setRequestBody((JSONObject) JSONObject.toJSON(certInfoReqDto));

			JSONObject certInfo = bestSignService.bestSign(certInfoUrl, (JSONObject) JSONObject.toJSON(certInfoReqDto));
			log.info("调上上签获取证书详细信息出参{}" + certInfo);
			if (certInfo.getIntValue("errno") != 0 || null == certInfo.getJSONObject("data")) {
				//更新企业电子签章信息--申请失败
				acctEsealEntInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				acctEsealEntInfoService.updateById(acctEsealEntInfo);
				return R.failed("获取证书详细信息失败,失败原因" + certInfo.getIntValue("errno") + certInfo.getString("errmsg"));
			}

			JSONObject certInfoDate = certInfo.getJSONObject("data");
			//更新签章信息
			acctEsealEntInfo.setCertId(certInfoDate.getString("certId"));
			acctEsealEntInfo.setSubjectDn(certInfoDate.getString("subjectDN"));
			acctEsealEntInfo.setIssuerDn(certInfoDate.getString("issuerDN"));
			acctEsealEntInfo.setCertStartTime(certInfoDate.getString("startTime"));
			acctEsealEntInfo.setCertStopTime(certInfoDate.getString("stopTime"));
			acctEsealEntInfo.setCertRevokedTime(certInfoDate.getString("revokedTime"));
			acctEsealEntInfo.setCertRevokedReason(certInfoDate.getString("revokedReason"));
			acctEsealEntInfo.setApplyStatus(certInfoDate.getString("status"));
			acctEsealEntInfoService.updateById(acctEsealEntInfo);
			return R.ok(acctEsealEntInfo.getApplyStatus());
		} catch (Exception e) {
			log.info("企业证书查询异常", e);
			return R.failed("企业证书查询异常");
		}
	}

	/**
	 * 前端下载企业签章
	 */
	public void downloadEntEseal(String account, HttpServletResponse response) {
		try {
			log.info("前端下载企业签章入参:【{}】" + account);
			//查询企业电子签章信息
			QueryWrapper entEseal = new QueryWrapper();
			entEseal.eq("user_id", account);
			AcctEsealEntInfo acctEsealEntInfo = acctEsealEntInfoService.getOne(entEseal);
			if (null == acctEsealEntInfo) {
				log.error("查询企业电子签章信息失败");
				return;
			}
			if (CertDownloadStatusEnum.DOWNLOAD.getCode().equals(acctEsealEntInfo.getDownloadStatus())) {
				log.info("该签章已从上上签下载，直接去oss中下载");
			} else if (CertDownloadStatusEnum.SIDNED.getCode().equals(acctEsealEntInfo.getDownloadStatus()) ||
					CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode().equals(acctEsealEntInfo.getDownloadStatus())) {
				log.info("该签章已生成，还未从上上签下载或下载失败，需要先去上上签下载");
				//从上上签下载签章图片至oss服务器
				Boolean flag = bestSignService.signatureImageDownload(acctEsealEntInfo.getApplyId());
				if(!flag){
					acctEsealEntInfo.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
					log.error("{}下载签章上传至oss服务器失败", account);
					return;
				}else{
					acctEsealEntInfo.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
				}
				acctEsealEntInfo.setEsealFileId(acctEsealEntInfo.getApplyId() + "_sign.png");
				acctEsealEntInfoService.updateById(acctEsealEntInfo);
			} else {
				log.info("该证书未生成签章，不可下载");
				return;
			}
			File entEsealFile = ossService.download(acctEsealEntInfo.getApplyId() + "_sign.png", tempDir);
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
			log.info("前端下载企业签章异常", e);
		}
	}

	/**
	 * 下载企业电子签章图片
	 */
	@XxlJob("getEntSignatureImage")
	public void getEntSignatureImage() {
		try {
			log.info("下载企业电子签章图片开始");
			//查询企业电子签章信息表
			List<AcctEsealEntInfo> entUndownloadResp = acctEsealEntInfoService.unDownloadEnt();
			if (entUndownloadResp.isEmpty()) {
				log.info("无未下载签章图片的企业信息");
			} else {
				List<AcctEsealEntInfo> downloadSuccList = new ArrayList();
				for (AcctEsealEntInfo acctEsealEntInfo : entUndownloadResp) {
					AcctEsealEntInfo downloadSucc = new AcctEsealEntInfo();
					Boolean flag = bestSignService.signatureImageDownload(acctEsealEntInfo.getApplyId());
					downloadSucc.setId(acctEsealEntInfo.getId());
					if (!flag) {
						log.info("{}下载签章上传至oss服务器失败", acctEsealEntInfo.getApplyId());
						downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
					} else {
						downloadSucc.setEsealFileId(acctEsealEntInfo.getApplyId() + "_sign.png");
						downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
					}
					downloadSuccList.add(downloadSucc);
				}
				if (!downloadSuccList.isEmpty()) {
					acctEsealEntInfoService.updateBatchById(downloadSuccList);
				}
			}
			log.info("下载企业电子签章图片完成");
		} catch (Exception e) {
			log.error("下载企业电子签章图片异常", e);
		}
	}
}
