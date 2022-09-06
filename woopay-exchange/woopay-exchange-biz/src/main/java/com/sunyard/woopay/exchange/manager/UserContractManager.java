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
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.exchange.dto.UserContractDownDto;
import com.sunyard.woopay.exchange.dto.UserContractQueryReqDto;
import com.sunyard.woopay.exchange.enums.QueryResEnum;
import com.sunyard.woopay.exchange.util.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.Calendar;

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


	/**
	 * 文件下载
	 *
	 * @param
	 */
	public NewApiRespDto<String> downloadContract(UserContractDownDto dto) {


		try {
			//入参转化
			DownloadContractReqDto reqDto = BeanUtils.copyProperties(dto, DownloadContractReqDto.class);

			//请求订单
			SingleResponse<DownloadContractRespDto> orderResponse = chydanOrderFeign.downloadByContract(reqDto, SecurityConstants.FROM_IN);

			if (orderResponse.isSuccess()) {
				//成功
				log.info("合同下载,响应结果:{}", JSON.toJSONString(orderResponse.getData()));
				if (orderResponse.getData() != null) {
					// 成功
					log.info("合同下载,文件路径:{}", JSON.toJSONString(orderResponse.getData()));
					return NewApiRespDto.success(NewResponseDto.successResp(orderResponse.getData()));
				}else {
					log.info("合同下载失败");
					return NewApiRespDto.fail(QueryResEnum.OD_CONTRACT_NOT_FOUND.getCode(),  QueryResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
				}
			}else {
				log.info("合同下载失败");
				return NewApiRespDto.fail(orderResponse.getErrCode(), orderResponse.getErrMessage());
			}
		} catch (Exception e) {
			log.info("合同下载异常:{}",e.getMessage());
			return NewApiRespDto.fail(QueryResEnum.OD_CONTRACT_NOT_FOUND.getCode(),  QueryResEnum.OD_CONTRACT_NOT_FOUND.getMsg());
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
}
