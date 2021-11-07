package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BillTypeEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.FileUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.SysFile;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadReqDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadRespDto;
import com.sunyard.woopay.service.merchant.manager.service.StatementDownloadService;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.TradeBill;
import com.unionpay.upyzt.resp.TradeBillDownloadResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单业务处理
 * @date 2021-05-06 10:57:48
 * @Version 1.0
 */
@Slf4j
@Service
public class StatementDownloadServiceImpl implements StatementDownloadService {

	@Value("${file.downloadBill.localDownloadPath}")
	private String localDownloadPath;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private OssService ossService;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Override
	public ResponseDto<StatementDownloadRespDto> download(StatementDownloadReqDto req) {
		// 封装请求参数
		Map<String, Object> params = packParamStatement(req);
		log.info("对账单下载请求体【{}】", JSONObject.toJSON(params));
		TradeBillDownloadResp resp = null;
		try {
			// 调用接口
			resp = TradeBill.getDownloadUrl(params);
			log.info("对账单下载响应体【{}】", JSONObject.toJSON(resp));
		} catch (UpyztException e) {
			log.error("调用云直通-对账单下载接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-对账单下载接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
		// 封装返回
		return buildRespDataTradeBill(resp,req);
	}

	private Map<String, Object> packParamStatement(StatementDownloadReqDto req) {
		Map<String, Object> params = new HashMap<>();;
		try {
			//转换日期格式 YYYYMMDD 转化为YYYY-MM-DD
			params.put("bill_date",DateUtils.formatDateTime(req.getBillDate(),DateUtils.STYLE_SIMPLE_DATE,DateUtils.STYLE_YYYYMMDD));
		} catch (Exception e) {
			log.error("组装对账单下载请求参数，处理异常错误", e);
			throw new ParamValidateMissException("request params error", "对账单下载请求参数组装失败");
		}
		return params;
	}

	private ResponseDto<StatementDownloadRespDto> buildRespDataTradeBill(TradeBillDownloadResp resp,StatementDownloadReqDto req) {
		String downloadUrl = resp.getDownloadUrl();
		StatementDownloadRespDto statementDownloadRespDto = new StatementDownloadRespDto();
		//查询文件服务器上该日期下的对账单是否已经存在
		String fileName = BillTypeEnum.ACCT.getCode()+ req.getBillDate();
		String fileType = ".csv";
		String uploadFileName = fileName + fileType;
		try{
			String bucket = ossService.getDefaultBucket();
			R<SysFile> sysFileR = txnBaseFeign.findFileByBucketAndFileName(bucket,uploadFileName);
			SysFile sysFile0 = sysFileR.getData();
			if(sysFile0!=null){
				statementDownloadRespDto.setFileId(sysFile0.getId());
				return ResponseDto.successResp(statementDownloadRespDto);
			}
		}catch(Exception e){
			log.error("访问基础交易服务，文件记录查询异常！");
			return ResponseDto.failureResp("TXN_BASE_SERVICE_ERROR","访问基础交易服务发生异常！");
		}
		//将文件上传到文件服务器并返回其文件上传流水号
		try {
			InputStream inputStream = FileUtils.downloadStreamFromUrl(downloadUrl);
			String originalFileName = FileUtils.getRealFileNameByDownloadUrl(downloadUrl);
			String fileId = sequence.nextNo();
			Boolean status =  ossService.upload(uploadFileName,inputStream);
			if (status){
				SysFile sysFile = new SysFile();
				sysFile.setId(fileId);
				sysFile.setFileName(uploadFileName);
				sysFile.setBucketName(ossService.getDefaultBucket());
				sysFile.setOriginal(originalFileName);
				sysFile.setType(".csv");
				sysFile.setCreateTime(LocalDateTime.now());
				sysFile.setUpdateUser("");
				sysFile.setUpdateTime(LocalDateTime.now());
				sysFile.setDelFlag("0");
				log.info("txnBaseFeign.filerecordSave请求参数:{}", JSON.toJSON(sysFile));
				Object rest = txnBaseFeign.filerecordSave(sysFile);
				log.info("txnBaseFeign.filerecordSave响应参数:{}", JSON.toJSON(rest));
			}
			statementDownloadRespDto.setFileId(fileId );
		} catch (IOException e) {
			log.error("云直通对账单，文件上传失败！", e);
			return new ResponseDto<StatementDownloadRespDto>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		} catch (Exception e) {
			log.error("文件上传异常！");
		}
		return ResponseDto.successResp(statementDownloadRespDto);
	}



}
