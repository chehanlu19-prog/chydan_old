package com.sunyard.woopay.exchange.manager;


import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.exchange.dto.ApiReqContractDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryReqDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.ContractFIleReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;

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
	@Value("${staticCode.tempDir}")
	private String staticCodeTempDir;


	/**
	 * 查询用户合同列表分页
	 *
	 * @param
	 */
	private UserContractQueryRespDto validateDuplicate(UserContractQueryReqDto userContractQueryReqDto) {

		//todo
		return null;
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
				File contractFile = ossService.download(resDto.getData(), staticCodeTempDir);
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
