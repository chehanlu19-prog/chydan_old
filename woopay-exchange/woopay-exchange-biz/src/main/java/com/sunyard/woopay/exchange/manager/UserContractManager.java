package com.sunyard.woopay.exchange.manager;


import com.alibaba.fastjson.JSON;
import com.kuye.chydan.common.core.constant.Page;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.order.dto.OrderContractInfoDto;
import com.kuye.chydan.service.order.dto.req.ContractFIleReqDto;
import com.kuye.chydan.service.order.dto.req.QueryTsContractReqDto;
import com.kuye.chydan.service.order.dto.req.TsContractReqDto;
import com.kuye.chydan.service.order.dto.req.contract.QueryContractReqDto;
import com.kuye.chydan.service.order.dto.resp.contract.QueryContractRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.exchange.dto.ApiReqContractDto;
import com.sunyard.woopay.exchange.dto.ContractDownReqDto;
import com.sunyard.woopay.exchange.dto.UserContractDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryReqDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryRespDto;
import com.sunyard.woopay.exchange.enums.ContractResEnum;
import com.sunyard.woopay.exchange.util.HttpUtil;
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
	private ChydanOrderFeign chydanOrderFeign;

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
		R<List<OrderContractInfoDto>> r = chydanOrderFeign.queryTsPageByCustomer(queryTsContractReqDto);
		if (r.isFail()) {
			//说明业务响应失败
			log.info("用户分期合同列表查询结果为空,暂无相关合同数据");
			return ResponseDto.failureResp(ContractResEnum.OD_CONTRACT_NOT_FOUND.getCode(), ContractResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}
		//业务相应成功
		//UserContractDto repayPlanListRespDto = ConvertUtils.convertData(r.getData(), UserContractDto.class);
		//响应结果
		UserContractDto userContractDto = null;
		List<UserContractDto> userContractDtos = new ArrayList<>();
		UserContractQueryRespDto userContractQueryRespDto = new UserContractQueryRespDto();
		//fegin响应结果
		log.info("用户根据用户号查询合同列表,返回的信息{}", r.getData());
		List<OrderContractInfoDto> orderContractInfo = r.getData();
		if (null == orderContractInfo) {
			log.error("用户根据用户号查询合同列表,暂无相关合同数据");
			return ResponseDto.failureResp(ContractResEnum.OD_CONTRACT_NOT_FOUND.getCode(), ContractResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
		}

		//localDateTime转string格式化
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		for (OrderContractInfoDto contractInfo : orderContractInfo) {

			userContractDto = new UserContractDto();
			userContractDto.setCreateTime(dtf.format(contractInfo.getTsValidDate()));
			userContractDto.setContractId(String.valueOf(contractInfo.getTsContractId()));
			userContractDto.setContractName(String.valueOf(contractInfo.getSubject()));
			userContractDtos.add(userContractDto);
		}
		userContractQueryRespDto.setResult(ContractResEnum.S.getCode());
		userContractQueryRespDto.setResultMsg(ContractResEnum.S.getMsg());
		userContractQueryRespDto.setContractList(userContractDtos);

		log.info("用户根据用户号查询合同列表流程完成");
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

		R<String> resDto = chydanOrderFeign.downloadByOrder(contractFIleReqDto, SecurityConstants.FROM);

		if (resDto.isSuccess()) {
			String fileName = resDto.getData();
			log.info("用户根据订单号下载分期合同,传入订单号为:{},用户号为:{}查询到的合同文件名为:{}",apiReqContractDto.getOrderId(),apiReqContractDto.getCustomerId(), fileName);

			try {
				//文件名不为空
				if (StringUtils.isNotEmpty(fileName)) {
					//下载成功,返回文件给小程序
					InputStream inStream = ossService.loadStream(fileName);
					byte[] data = httpUtil.streamToBytes(response, inStream);
					httpUtil.fileStreamResponse(response, fileName, data);
					return;
				} else {
					log.info("用户根据订单号下载分期合同失败,流程结束,错误原因暂未保存到oss服务器!");
				}
			} catch (Exception e) {
				log.info("用户合同下载异常", e);
			}
		}

		response.setContentType("application/json;charset=utf-8");
		httpUtil.responseError(response);
		log.info("用户根据订单号下载分期合同失败,流程结束");
		return;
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
		R<String> r = chydanOrderFeign.downloadByContract(tsContractReqDto, SecurityConstants.FROM);
		if (r.isSuccess()) {
			String fileName = r.getData();

			try {
				if (StringUtils.isNotEmpty(fileName)) {
					//下载成功
					InputStream inStream = ossService.loadStream(fileName);
					byte[] data = httpUtil.streamToBytes(response, inStream);
					httpUtil.fileStreamResponse(response, fileName, data);
					return;
				} else {
					log.info("用户根据合同id下载合同文件失败,流程结束,返回结果为:{},错误原因文件暂未保存到oss服务器", response);
				}

			} catch (Exception e) {
				log.info("用户合同下载异常", e);
			}
		}

		response.setContentType("application/json;charset=utf-8");
		httpUtil.responseError(response);
		log.info("用户根据合同id下载合同文件失败,流程结束");
		return;
	}

	/**
	 * 订单重构后用户合同列表查询
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<Page<QueryContractRespDto>> getContractList(UserContractQueryReqDto reqDto){

		try{
			//入参转化
			QueryContractReqDto dto = BeanUtils.copyProperties(reqDto, QueryContractReqDto.class);
			dto.setPageNo(Integer.parseInt(reqDto.getPageNo()));
			dto.setPageSize(Integer.parseInt(reqDto.getPageSize()));
			SingleResponse<Page<QueryContractRespDto>> orderResponse = chydanOrderFeign.queryPageByCustomer(dto, com.kuye.chydan.common.core.constant.SecurityConstants.FROM_IN);
			if (orderResponse.isSuccess()) {
				//成功
				log.info("用户合同列表查询,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
				return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
			} else {
				//失败
				log.info("用户合同列表查询,响应结果:{}", JSON.toJSONString(orderResponse));
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		}catch (Exception e) {
			log.error("用户合同列表查询,发生异常:{}", e.getMessage());
			return NewApiRespDto.fail(BizDealError.ALL_SYS_ERROR.getCode(), BizDealError.ALL_SYS_ERROR.getMsg());
		}

	}
}
