package com.sunyard.woopay.exchange.manager;


import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.OrderContractInfo;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.ContractResEnum;
import com.sunyard.woopay.exchange.util.HttpUtil;
import com.sunyard.woopay.service.order.dto.req.ContractFIleReqDto;
import com.sunyard.woopay.service.order.dto.req.QueryTsContractReqDto;
import com.sunyard.woopay.service.order.dto.req.TsContractReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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

	@Autowired
	private HttpUtil httpUtil;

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

		//封装fegin的请求dto
		QueryTsContractReqDto queryTsContractReqDto = new QueryTsContractReqDto();
		queryTsContractReqDto.setPageSize(userContractQueryReqDto.getPageSize());
		queryTsContractReqDto.setPageNo(userContractQueryReqDto.getPageNo());
		queryTsContractReqDto.setCustomerId(userContractQueryReqDto.getCustomerId());
		R<List<OrderContractInfo>> r = woopayOrderFeign.queryTsPageByCustomer(queryTsContractReqDto);
		if (r.isFail()) {
			//说明业务响应失败
			return ResponseDto.failureResp(ContractResEnum.OD_CONTRACT_NOT_FOUND.getCode(), ContractResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}
		//业务相应成功
		//UserContractDto repayPlanListRespDto = ConvertUtils.convertData(r.getData(), UserContractDto.class);
		//响应结果
		UserContractDto userContractDto = null;
		List<UserContractDto> userContractDtos = new ArrayList<>();
		UserContractQueryRespDto userContractQueryRespDto = new UserContractQueryRespDto();
		//fegin响应结果
		log.info("根据用户号查询合同列表,返回的信息{}", r.getData());
		List<OrderContractInfo> orderContractInfo = r.getData();
		if (null == orderContractInfo) {
			log.error("根据合同列表查询处理异常");
			return ResponseDto.failureResp(ContractResEnum.OD_CONTRACT_NOT_FOUND.getCode(), ContractResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}

		//localDateTime转string格式化
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		for (OrderContractInfo contractInfo : orderContractInfo) {

			userContractDto = new UserContractDto();
			userContractDto.setCreateTime(dtf.format(contractInfo.getTsValidDate()));
			userContractDto.setContractId(String.valueOf(contractInfo.getTsContractId()));
			userContractDto.setContractName(String.valueOf(contractInfo.getSubject()));
			userContractDtos.add(userContractDto);
		}
		userContractQueryRespDto.setResult(ContractResEnum.S.getCode());
		userContractQueryRespDto.setResultMsg(ContractResEnum.S.getMsg());
		userContractQueryRespDto.setContractList(userContractDtos);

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
		if (resDto.isFail()) {
			response.setContentType("application/json");
			httpUtil.responseError(response);
			return;
		}
		String fileName = resDto.getData();
		//下载成功
		try {
			InputStream inStream =ossService.loadStream(fileName);
			byte[] data = httpUtil.streamToBytes(response,inStream);
			httpUtil.fileStreamResponse(response,fileName,data);
		} catch (Exception e) {
			log.info("用户合同下载异常", e);
			response.setContentType("application/json;charset=utf-8");
			httpUtil.responseError(response);
		}
	}

	/**
	 * 文件下载-根据合同id下载分期合同
	 * taoye
	 *
	 * @param response
	 */
	public void downloadTsByContract(ContractDownReqDto contractDownReqDto, HttpServletResponse response) {
		//fegin参数
		TsContractReqDto tsContractReqDto = new TsContractReqDto();
		tsContractReqDto.setContractId(contractDownReqDto.getContractId());
		R<String> r = woopayOrderFeign.downloadByContract(tsContractReqDto, SecurityConstants.FROM);
		if (r.isFail()) {
			response.setContentType("application/json;charset=utf-8");
			httpUtil.responseError(response);
			return;
		}
		String fileName = r.getData();
		//下载成功
		try {
			InputStream inStream =ossService.loadStream(fileName);
			byte[] data = httpUtil.streamToBytes(response,inStream);
			httpUtil.fileStreamResponse(response,fileName,data);
		} catch (Exception e) {
			log.info("用户合同下载异常", e);
			response.setContentType("application/json;charset=utf-8");
			httpUtil.responseError(response);
		}
	}
}
