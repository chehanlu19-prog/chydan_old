package com.sunyard.woopay.exchange.manager;


import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Page;
import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.req.contract.DownloadContractReqDto;
import com.kuye.chydan.service.order.dto.req.contract.QueryContractReqDto;
import com.kuye.chydan.service.order.dto.resp.contract.DownloadContractRespDto;
import com.kuye.chydan.service.order.dto.resp.contract.QueryContractRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.exchange.dto.ApiReqContractDto;
import com.sunyard.woopay.exchange.dto.UserContractDownDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryReqDto;
import com.sunyard.woopay.exchange.util.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.InputStream;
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

	@Autowired
	private HttpUtil httpUtil;


	/**
	 * 文件下载
	 *
	 * @param response
	 */
	public void downloadContract(UserContractDownDto dto, HttpServletResponse response) {


//		try {
//			//入参转化
//			DownloadContractReqDto reqDto = BeanUtils.copyProperties(dto, DownloadContractReqDto.class);
//
//			//请求订单
//			SingleResponse<DownloadContractRespDto> orderResponse = chydanOrderFeign.downloadByContract(reqDto, SecurityConstants.FROM_IN);
//
//			if (orderResponse.isSuccess()) {
//				//成功
//				log.info("文件下载,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
//				if (orderResponse.getData() != null) {
//					// oss
//					DownloadContractRespDto respDto = orderResponse.getData();
//					response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(respDto.getTsContractFileName(), "UTF-8"));
//					response.setHeader("Content-Length", "" + data.length);
//					response.setContentType("application/octet-stream");
//					oStream = new BufferedOutputStream(response.getOutputStream());
//					oStream.write(data);
//					log.info("用户下载分期合同,返回的contentType:{},流程结束!", response.getContentType());
//				}
//			}
//		} catch (Exception e) {
//
//		}

		// 失败

//		if (resDto.isSuccess()) {
//
//			String fileName = resDto.getData();
//			log.info("用户根据订单号下载分期合同,传入订单号为:{},用户号为:{}查询到的合同文件名为:{}",apiReqContractDto.getOrderId(),apiReqContractDto.getCustomerId(), fileName);
//
//			try {
//				//文件名不为空
//				if (StringUtils.isNotEmpty(fileName)) {
//					//下载成功,返回文件给小程序
//					InputStream inStream = ossService.loadStream(fileName);
//					byte[] data = httpUtil.streamToBytes(response, inStream);
//					httpUtil.fileStreamResponse(response, fileName, data);
//					return;
//				} else {
//					log.info("用户根据订单号下载分期合同失败,流程结束,错误原因暂未保存到oss服务器!");
//				}
//			} catch (Exception e) {
//				log.info("用户合同下载异常", e);
//			}
//		}
//
//		response.setContentType("application/json;charset=utf-8");
//		httpUtil.responseError(response);
//		log.info("用户根据订单号下载分期合同失败,流程结束");
//		return;
	}

	/**
	 * 订单重构后用户合同列表查询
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
}
