package com.sunyard.woopay.exchange.manager;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.constant.Page;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.order.dto.req.contract.DownloadContractReqDto;
import com.kuye.chydan.service.order.dto.req.contract.QueryContractReqDto;
import com.kuye.chydan.service.order.dto.resp.contract.DownloadContractRespDto;
import com.kuye.chydan.service.order.dto.resp.contract.QueryContractRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.exchange.dto.UserContractDownDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryReqDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired
	private OssService ossService;

	/**
	 * 文件下载
	 *
	 * @param
	 */
	public void downloadContract(UserContractDownDto dto, HttpServletResponse response) {


		try {
			//入参转化
			DownloadContractReqDto reqDto = BeanUtils.copyProperties(dto, DownloadContractReqDto.class);

			//请求订单
			SingleResponse<DownloadContractRespDto> orderResponse = chydanOrderFeign.downloadByContract(reqDto, SecurityConstants.FROM_IN);
			log.info("订单服务响应结果:{}", JSON.toJSONString(orderResponse));
			if (orderResponse.isSuccess()) {
				// 成功
				log.info("合同下载,文件路径:{}", JSON.toJSONString(orderResponse.getData()));
				if (orderResponse.getData() != null) {
					if (StringUtils.isNotEmpty(orderResponse.getData().getTsContractName())) {
						//下载合同
						InputStream inStream = ossService.loadStream(orderResponse.getData().getTsContractName());
						byte[] data = streamToBytes(response, inStream);
						fileStreamResponse(response, orderResponse.getData().getTsContractName(), data);
						return;
					}
				}

				//return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));

			} else {
				log.info("合同下载失败");
				response.setContentType("application/json;charset=utf-8");
				responseError(response);
				//return NewApiRespDto.fail(QueryResEnum.OD_CONTRACT_NOT_FOUND.getCode(), QueryResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
			}
		} catch (Exception e) {
			log.info("合同下载异常:{}", e.getMessage());
			response.setContentType("application/json;charset=utf-8");
			responseError(response);
			//return NewApiRespDto.fail(QueryResEnum.OD_CONTRACT_NOT_FOUND.getCode(), QueryResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}


	}

	/**
	 * 用户合同列表查询
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<Page<QueryContractRespDto>> getContractList(UserContractQueryReqDto reqDto) {

		try {
			//入参转化
			QueryContractReqDto dto = BeanUtils.copyProperties(reqDto, QueryContractReqDto.class);
			dto.setPageNo(Integer.parseInt(reqDto.getPageNo()));
			dto.setPageSize(Integer.parseInt(reqDto.getPageSize()));
			SingleResponse<Page<QueryContractRespDto>> orderResponse = chydanOrderFeign.queryPageByCustomer(dto, SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("用户合同列表查询,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("用户合同列表查询,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.error("用户合同列表查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

	}

	private byte[] streamToBytes(HttpServletResponse response, InputStream inStream) {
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
		} finally {
			try {
				if (swapStream != null) {
					swapStream.close();
				}
				if (inStream != null) {
					inStream.close();
				}
			} catch (IOException e) {
				log.error("发送异常,{}", e.getMessage());
			}
		}
		return null;
	}

	public void responseError(HttpServletResponse response) {
		OutputStream oStream = null;
		try {
			oStream = new BufferedOutputStream(response.getOutputStream());
			NewApiRespDto apiRespDto = new NewApiRespDto();
			apiRespDto.setCode("OD_CONTRACT_NOT_FOUND");
			apiRespDto.setMsg("抱歉,请耐心等待协议签署");
			oStream.write(JSONObject.toJSONBytes(apiRespDto));
			log.info("下载合同失败，返回结果为:{}", JSONObject.toJSONString(apiRespDto));

		} catch (IOException e) {
			log.info("用户的分期合同下载异常,{}", e.getMessage());
		} finally {
			try {
				if (oStream != null) {
					oStream.close();
				}
			} catch (IOException e) {
				log.info("用户的分期合同下载关流异常,{}", e.getMessage());
			}
		}

	}

	private void fileStreamResponse(HttpServletResponse response, String fileName, byte[] data) {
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
			if (oStream != null) {
				try {
					oStream.close();
				} catch (IOException e) {
					log.error("发送异常:{}", e.getMessage());
				}
			}

		}
	}
}
