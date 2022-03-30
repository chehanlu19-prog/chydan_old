package com.sunyard.woopay.service.order.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.CertApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.CertDownloadStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.AcctEsealEntInfo;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.OrderEsealCustInfo;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.bestSign.BestSignManager;
import com.sunyard.woopay.service.order.dto.req.CertInfoReqDto;
import com.sunyard.woopay.service.order.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.CustEsealRegDto;
import com.sunyard.woopay.service.order.dto.resp.CustEsealQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderEsealCustInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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

	@Autowired
	private CoreFeign coreFeign;

	@Autowired
	private AccountServiceFeign accountServiceFeign;

	@Autowired
	private BestSignManager bestSignManager;

	@Value("${bestSign.userRegUrl}")
	private String userRegUrl;

	@Value("${bestSign.applyCertStatusUrl}")
	private String applyCertStatusUrl;

	@Value("${bestSign.certInfoUrl}")
	private String certInfoUrl;

	@Value("${bestSign.getCertInfoUrl}")
	private String getCertInfoUrl;

	/**
	 * 注册个人用户并申请证书
	 * 查询注册信息
	 * @param reqDto
	 * @return
	 */
	public R<CustEsealQueryRespDto> custEsealQuery(CustEsealQueryReqDto reqDto){
		try{
			CustEsealQueryRespDto custEsealQueryRespDto = new CustEsealQueryRespDto();
			OrderEsealCustInfo esealCustInfo = new OrderEsealCustInfo();
			//查询客户信息
			CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
			coreCustomerInf.setCustomerId(reqDto.getCustomerId());
			R<CoreCustomerInf> custInfo = coreFeign.queryCustomerInfByCondition(coreCustomerInf);
			if(custInfo.isFail() || null == custInfo.getData()){
				return R.failed("查询客户信息失败");
			}
			CoreCustomerInf customerInf = custInfo.getData();
			BeanUtils.copyProperties(customerInf,custEsealQueryRespDto);
			custEsealQueryRespDto.setCustomerName(customerInf.getIdName());
			custEsealQueryRespDto.setAccount(customerInf.getCustomerId());

			//查询个人电子签章信息表
			QueryWrapper custEseal = new QueryWrapper();
			custEseal.eq("customer_id",reqDto.getCustomerId());
			OrderEsealCustInfo orderEsealCustInfo = orderEsealCustInfoService.getOne(custEseal);
			if(null != orderEsealCustInfo){
				if(CertApplyStatusEnum.ACTIVED.getCode().equals(orderEsealCustInfo.getApplyStatus())){
					log.info("该用户证书已经申请成功！");
					return R.ok(custEsealQueryRespDto);
				}
			}else{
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

			log.info("注册个人用户并申请证书入参：{}",custEsealRegDto);
			JSONObject bestSignResp = bestSignManager.bestSign(userRegUrl, (JSONObject) JSONObject.toJSON(custEsealRegDto),null);
			if(null == bestSignResp){
				//更新个人电子签章信息--申请失败
				custEsealQuery.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
				orderEsealCustInfoService.updateById(custEsealQuery);
				return R.failed("注册个人用户并申请证书调上上签接口失败");
			}
			log.info("注册个人用户并申请证书返回taskId【{}】",bestSignResp.getString("taskId"));
			//线程等待5s
			Thread.sleep(5000);
			//异步申请状态查询
			R applyCertStatus = asyncApplyCertStatus(custEsealQuery,bestSignResp.getString("taskId"));
			if(applyCertStatus.isFail()){
				return R.failed(applyCertStatus.getMsg());
			}
			return R.ok(custEsealQueryRespDto);
		}catch (Exception e){
			log.info("查询个人用户申请证书信息异常",e);
			return R.failed("查询个人用户申请证书信息异常");
		}

	}

	/**
	 * 证书异步申请状态查询
	 */
	public R asyncApplyCertStatus(OrderEsealCustInfo orderEsealCustInfo,String taskId){
		try{
			log.info("证书异步申请状态查询");
			boolean stop = false;
			while(!stop){
				JSONObject requestBody = new JSONObject();
				requestBody.put("taskId",taskId);
				requestBody.put("account",orderEsealCustInfo.getApplyId());
				JSONObject queryApplyStatusResp = bestSignManager.bestSign(applyCertStatusUrl, requestBody,null);
				log.info("证书异步申请状态查询出参{}"+queryApplyStatusResp);
				if(null == queryApplyStatusResp){
					//更新个人电子签章信息--申请失败
					orderEsealCustInfo.setApplyStatus(CertApplyStatusEnum.APPLY_FAILD.getCode());
					orderEsealCustInfoService.updateById(orderEsealCustInfo);
					return R.failed("证书异步申请状态查询");
				}
				//新申请，申请中，超时（出现次数较少）重新查询
				if("1".equals(queryApplyStatusResp.getString("status")) || "2".equals(queryApplyStatusResp.getString("status"))
						||"3".equals(queryApplyStatusResp.getString("status"))){
					Thread.sleep(1000);
					continue;
				}

				//申请失败，失败重试，无效申请
				if("-1".equals(queryApplyStatusResp.getString("status")) || "4".equals(queryApplyStatusResp.getString("status"))
						||"6".equals(queryApplyStatusResp.getString("status"))){
					return R.failed("证书申请失败，原因【{}】"+queryApplyStatusResp.getString("message"));
				}
				log.info("调上上签查询证书编号");
				JSONObject requestBody1 = new JSONObject();
				requestBody1.put("account",orderEsealCustInfo.getApplyId());
				JSONObject getCertInfo = bestSignManager.bestSign(getCertInfoUrl, requestBody1,null);
				log.info("调上上签查询证书编号出参{}"+getCertInfo);
				if(null == getCertInfo){
					return R.failed("查询证书编号失败");
				}
				//调上上签获取证书详细信息
				CertInfoReqDto certInfoReqDto = new CertInfoReqDto();
				certInfoReqDto.setAccount(orderEsealCustInfo.getApplyId());
				certInfoReqDto.setCertId(getCertInfo.getString("certId"));
				log.info("调上上签获取证书详细信息入参{}"+certInfoReqDto);
				JSONObject certInfo = bestSignManager.bestSign(certInfoUrl, (JSONObject) JSONObject.toJSON(certInfoReqDto),null);
				log.info("调上上签获取证书详细信息出参{}"+certInfo);
				if(null == certInfo){
					return R.failed("获取证书详细信息失败");
				}
				//更新签章信息
				orderEsealCustInfo.setCertId(certInfo.getString("certId"));
				orderEsealCustInfo.setSubjectDn(certInfo.getString("subjectDN"));
				orderEsealCustInfo.setIssuerDn(certInfo.getString("issuerDN"));
				orderEsealCustInfo.setCertStartTime(certInfo.getString("startTime"));
				orderEsealCustInfo.setCertStopTime(certInfo.getString("stopTime"));
				orderEsealCustInfo.setCertRevokedTime(certInfo.getString("revokedTime"));
				orderEsealCustInfo.setCertRevokedReason(certInfo.getString("revokedReason"));
				orderEsealCustInfo.setApplyStatus(certInfo.getString("status"));
				orderEsealCustInfoService.updateById(orderEsealCustInfo);
				stop = true;
			}
			return R.ok();
		}catch (Exception e){
			log.error("证书异步申请状态查询异常",e);
			return R.failed("证书异步申请状态查询异常");
		}
	}

	/**
	 * 下载个人电子签章图片
	 */
	public void getCustSignatureImage(){
		try{
			//查询个人电子签章信息表
			QueryWrapper custEseal = new QueryWrapper();
			custEseal.in("download_status",CertDownloadStatusEnum.SIDNED.getCode(),CertDownloadStatusEnum.DOWNLOAD_FAILD.getCode());
			List<OrderEsealCustInfo> orderEsealCustInfoList = orderEsealCustInfoService.list(custEseal);
			if(orderEsealCustInfoList.isEmpty()){
				log.info("没有未下载的个人电子签章图图片");
			}
			List<OrderEsealCustInfo> downloadSuccList = new ArrayList();
			OrderEsealCustInfo downloadSucc = new OrderEsealCustInfo();
			for(OrderEsealCustInfo orderEsealCustInfo:orderEsealCustInfoList){
				Boolean flag = bestSignManager.signatureImageDownload(orderEsealCustInfo.getApplyId());
				if(!flag){
					log.info("{}下载签章上传至oss服务器失败",orderEsealCustInfo.getCustomerId());
					continue;
				}
				downloadSucc.setId(orderEsealCustInfo.getId());
				downloadSucc.setEsealFileId(orderEsealCustInfo.getApplyId()+"_sign.png");
				downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
			}
			downloadSuccList.add(downloadSucc);
			if(!downloadSuccList.isEmpty()){
				orderEsealCustInfoService.updateBatchById(downloadSuccList);
			}
			log.info("下载个人电子签章图片完成");
		}catch (Exception e){
			log.error("下载个人电子签章图片异常",e);
		}
	}

	/**
	 * 下载企业电子签章图片
	 */
	public void getEntSignatureImage(){
		try{
			//查询企业电子签章信息表
			R<List<AcctEsealEntInfo>> entUndownloadResp = accountServiceFeign.unDownloadEnt(SecurityConstants.FROM_IN);
			if(entUndownloadResp.isFail()){
				log.error("查询未下载签章的企业信息失败");
			}
			List<AcctEsealEntInfo> unDownloadList = entUndownloadResp.getData();
			if(unDownloadList.isEmpty()){
				log.info("无未下载签章图片的企业信息");
			}
			List<AcctEsealEntInfo> downloadSuccList = new ArrayList();
			AcctEsealEntInfo downloadSucc = new AcctEsealEntInfo();
			for(AcctEsealEntInfo acctEsealEntInfo:unDownloadList){
				Boolean flag = bestSignManager.signatureImageDownload(acctEsealEntInfo.getApplyId());
				if(!flag){
					log.info("{}下载签章上传至oss服务器失败",acctEsealEntInfo.getApplyId());
					continue;
				}
				downloadSucc.setId(acctEsealEntInfo.getId());
				downloadSucc.setEsealFileId(acctEsealEntInfo.getApplyId()+"_sign.png");
				downloadSucc.setDownloadStatus(CertDownloadStatusEnum.DOWNLOAD.getCode());
			}
			downloadSuccList.add(downloadSucc);
			if(!downloadSuccList.isEmpty()){
				//更新下载信息
				R update = accountServiceFeign.updateBatch(downloadSuccList,SecurityConstants.FROM_IN);
				if(update.isFail()){
					log.error("批量更新企业信息失败");
				}
			}
			log.info("下载个人电子签章图片完成");
		}catch (Exception e){
			log.error("下载个人电子签章图片异常",e);
		}
	}
}
