package com.sunyard.woopay.exchange.manager;


import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.ContractResEnum;
import com.sunyard.woopay.service.order.dto.req.ContractFIleReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryTsContractReqDto;
import com.sunyard.woopay.service.order.dto.req.TsContractReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * @description:
 * @author: taoye
 * @create: 2022/3/31 11:30
 **/
@Slf4j
@Service
public class UserContractManager {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired
	private OssService ossService;

	/**
	 * TODO 存放地址 :陶冶
	 */
	@Value("${file.tempDir}")
	private String tempDir;


	/**
	 * 查询用户合同列表分页
	 *
	 * @param
	 */
	public ResponseDto queryContractPage(UserContractQueryReqDto userContractQueryReqDto) {

		//todo
		QueryTsContractReqDto queryTsContractReqDto = new QueryTsContractReqDto();
		queryTsContractReqDto.setPageSize(userContractQueryReqDto.getPageSize());
		queryTsContractReqDto.setPageNo(userContractQueryReqDto.getPageNo());
		queryTsContractReqDto.setCustormerId(userContractQueryReqDto.getCustormerId());
		R r = woopayOrderFeign.queryTsPageByCustomer(queryTsContractReqDto);
		if (r.isFail()) {
			//说明业务响应失败

			return ResponseDto.failureResp(ContractResEnum.OD_CONTRACT_NOT_FOUND.getCode(), ContractResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}
		//业务相应成功
		//UserContractDto repayPlanListRespDto = ConvertUtils.convertData(r.getData(), UserContractDto.class);


		//响应结果
		UserContractDto userContractDto = new UserContractDto();
		List<UserContractDto> userContractDtos = new ArrayList<>();
		UserContractQueryRespDto userContractQueryRespDto = new UserContractQueryRespDto();
		//fegin响应结果
		log.info("合同列表查询返回信息{}",r.getData());
		List<LinkedHashMap> orderContractInfo = (List<LinkedHashMap>) r.getData();
		if(null == orderContractInfo ){
			log.error("合同列表查询处理异常");
			return ResponseDto.failureResp(ContractResEnum.OD_CONTRACT_NOT_FOUND.getCode(), ContractResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}
		for (int i = 0; i < orderContractInfo.size(); i++) {
			LinkedHashMap contractInfo = orderContractInfo.get(i);
			userContractDto.setCreateTime(String.valueOf(contractInfo.get("createdTime")));
			userContractDto.setContractId(String.valueOf(contractInfo.get("tsContractId")));
			userContractDto.setContractName(String.valueOf(contractInfo.get("tsContractName")));
			userContractDtos.add(userContractDto);
		}
		userContractQueryRespDto.setResult(ContractResEnum.S.getCode());
		userContractQueryRespDto.setResultMsg(ContractResEnum.S.getMsg());
		userContractQueryRespDto.setContractList(userContractDtos);

		System.out.println();
		return ResponseDto.successResp(userContractQueryRespDto);
	}

	/**
	 * 文件下载
	 *
	 * @param response
	 */
	public void downloadByOrder(ApiReqContractDto apiReqContractDto, HttpServletResponse response) {

		ContractFIleReqDto contractFIleReqDto = new ContractFIleReqDto();
		contractFIleReqDto.setOrderId(apiReqContractDto.getOrderId());
		contractFIleReqDto.setCustomerId(apiReqContractDto.getCustomerId());

		R<String> resDto = woopayOrderFeign.downloadByOrder(contractFIleReqDto, SecurityConstants.FROM);
		if (resDto.isSuccess()) {
			InputStream fis = null;
			try {
				File contractFile = ossService.download(resDto.getData(), tempDir);
				fis = new BufferedInputStream(new FileInputStream(contractFile));
				byte[] buffer = new byte[fis.available()];
				fis.read(buffer);

				response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(contractFile.getName(), "UTF-8"));
				response.setHeader("Content-Length", "" + contractFile.length());
				response.setContentType("application/octet-stream");

				OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
				oStream.write(buffer);
				oStream.flush();
				oStream.close();
				fis.close();
				boolean delete = contractFile.delete();
				log.info("删除文件-------{},{}", contractFile.getName(), delete);
			} catch (Exception e) {
				log.info("用户合同下载异常", e);
				response.setContentType("application/json");
				responseError(response);
			}
		} else {
			response.setContentType("application/json");
			responseError(response);
		}

	}

	/**
	 * 文件下载-根据合同id下载分期合同
	 *taoye
	 * @param response
	 */
	public void downloadTsByContract(ContractDownReqDto contractDownReqDto, HttpServletResponse response) {


		//fegin参数
		TsContractReqDto tsContractReqDto = new TsContractReqDto();
		tsContractReqDto.setContractId(contractDownReqDto.getContractId());
		R r = woopayOrderFeign.downloadByContract(tsContractReqDto, SecurityConstants.FROM);
		if (r.isFail()){
			response.setContentType("application/json");
			responseError(response);
			return;
		}
		//下载成功
		InputStream fis = null;
		try {
			File contractFile = ossService.download(String.valueOf(r.getData()), tempDir);
			fis = new BufferedInputStream(new FileInputStream(contractFile));
			byte[] buffer = new byte[fis.available()];
			fis.read(buffer);

			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(contractFile.getName(), "UTF-8"));
			response.setHeader("Content-Length", "" + contractFile.length());
			response.setContentType("application/octet-stream");

			OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
			oStream.write(buffer);
			oStream.flush();
			oStream.close();
			fis.close();
			boolean delete = contractFile.delete();
			log.info("删除文件-------{},{}", contractFile.getName(), delete);
		} catch (Exception e) {
			log.info("用户合同下载异常", e);
			response.setContentType("application/json");
			responseError(response);
		}

	}

	private void responseError(HttpServletResponse response) {
		try {
			OutputStream oStream = new BufferedOutputStream(response.getOutputStream());
			ApiRespDto apiRespDto = new ApiRespDto();
			apiRespDto.setCode("40004");
			apiRespDto.setMsg("业务处理失败");
			apiRespDto.setSubCode("OD_CONTRACT_NOT_FOUND");
			apiRespDto.setSubMsg("抱歉，请耐心等待协议签署");
			oStream.write(JSONObject.toJSONBytes(apiRespDto));
			oStream.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}
}
