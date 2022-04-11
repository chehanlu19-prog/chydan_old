package com.sunyard.woopay.exchange.util;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;

@Slf4j
@Component
public class HttpUtil {

	public void fileStreamResponse(HttpServletResponse response, String fileName, byte[] data) {
		OutputStream oStream = null;
		try {
			response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
			response.setHeader("Content-Length", "" + data.length);
			response.setContentType("application/octet-stream");
			oStream = new BufferedOutputStream(response.getOutputStream());
			oStream.write(data);
			log.info("用户下载分期合同,返回的contentType:{},流程结束!", response.getContentType());
		} catch (Exception e) {
			log.info("用户合同下载异常", e.getMessage());
			response.setContentType("application/json;charset=utf-8");
			log.info("用户下载分期合同,返回的contentType:{},流程结束!", response.getContentType());
			responseError(response);
		} finally {
			if (oStream != null){
				try {
					oStream.close();
				} catch (IOException e) {
					log.error("发送异常:{}",e.getMessage());
				}
			}

		}
	}

	public byte[] streamToBytes(HttpServletResponse response, InputStream inStream) {
		ByteArrayOutputStream swapStream = null;
		try {
			swapStream = new ByteArrayOutputStream();
			byte[] buff = new byte[1024]; //buff用于存放循环读取的临时数据
			int rc = 0;
			while ((rc = inStream.read(buff, 0, 1024)) > 0) {
				swapStream.write(buff, 0, rc);
			}
			byte[] data = swapStream.toByteArray();
			return data;
		} catch (Exception e) {
			log.info("用户合同下载异常,{}", e.getMessage());
			response.setContentType("application/json;charset=utf-8");
			responseError(response);
		}finally {
			try {
				if (swapStream != null){
					swapStream.close();
				}
				if (inStream != null){
					inStream.close();
				}
			} catch (IOException e) {
				log.error("发送异常,{}",e.getMessage());
			}
		}
		return null;
	}

	public void responseError(HttpServletResponse response)  {
		OutputStream oStream = null;
		try {
			oStream = new BufferedOutputStream(response.getOutputStream());
			ApiRespDto apiRespDto = new ApiRespDto();
			apiRespDto.setCode("40004");
			apiRespDto.setMsg("业务处理失败");
			apiRespDto.setSubCode("OD_CONTRACT_NOT_FOUND");
			apiRespDto.setSubMsg("抱歉，请耐心等待协议签署");
			apiRespDto.setSign("");
			apiRespDto.setBizContent("");
			oStream.write(JSONObject.toJSONBytes(apiRespDto));
			log.info("下载合同失败，返回结果为:{}",JSONObject.toJSONString(apiRespDto));

		} catch (IOException e) {
			log.info("用户的分期合同下载异常,{}",e.getMessage());
		}finally {
			try {
				if (oStream != null){
					oStream.close();
				}
			} catch (IOException e) {
				log.info("用户的分期合同下载关流异常,{}",e.getMessage());
			}
		}

	}
}
