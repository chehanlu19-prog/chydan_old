package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.open.AcctRouteQueryReqDto;
import com.sunyard.woopay.credit.dto.open.AcctRouteUpdateReqDto;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.open.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@Service
@AllArgsConstructor
public class AcctRouteManager {

	@Autowired
	private ApplicationApi applicationApi;

	/**
	 * 账户路由查询
	 * @param acctRouteQueryReqDto
	 * @return
	 */
	public ResponseDto queryAccountRoute(AcctRouteQueryReqDto acctRouteQueryReqDto) {
		try {
			AcctRouteQueryIssueReqDto issueReqDto = new AcctRouteQueryIssueReqDto();
			issueReqDto.setBizSysId(acctRouteQueryReqDto.getBizSysId());
            // 调用接口
			ResponseDto result = applicationApi.accountRouteQuery(issueReqDto);
			log.info("账户路由查询，响应：{}", JSONObject.toJSON(result));
			if(!result.isSuccess() || result.getBizContent()==null){
				return ResponseDto.failureResp(result.getSubCode(), result.getSubMsg());
			}
			// 解析
			List<AcctRoute> issueRespDtoList = new ArrayList<>();
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(result.getBizContent()));
			jsonArray.stream().forEach(obj -> {
				// 解析数据
				String jsonObject = JSON.toJSONString(obj);
				AcctRoute issueRespDto= JSONObject.parseObject(jsonObject, AcctRoute.class);
				issueRespDtoList.add(issueRespDto);
			});
			AcctRouteQueryIssueRespDto issueRespDto = new AcctRouteQueryIssueRespDto();
			issueRespDto.setAcctRouteList(issueRespDtoList);
			return ResponseDto.successResp(issueRespDto);

		} catch (Exception e) {
			log.error("账户路由查询，请求处理失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 修改商户默认账户路由
	 * @param acctRouteUpdateReqDto
	 * @return
	 */
	public ResponseDto updateAccountRoute(AcctRouteUpdateReqDto acctRouteUpdateReqDto) {
		try {
			AcctRouteUpdateIssueReqDto issueReqDto = new AcctRouteUpdateIssueReqDto();
			issueReqDto.setBizUserId(acctRouteUpdateReqDto.getBizUserId());
			issueReqDto.setAcctRouteId(acctRouteUpdateReqDto.getAcctRouteId());
			// 调用接口
			ResponseDto result = applicationApi.accountRouteUpdate(issueReqDto);
			log.info("修改商户默认账户路由，响应：{}", JSONObject.toJSON(result));
			if(!result.isSuccess() || result.getBizContent()==null){
				return ResponseDto.failureResp(result.getSubCode(), result.getSubMsg());
			}
			// 解析
			AcctRouteUpdateIssueRespDto issueRespDto = ConvertUtils
					.convertData(result.getBizContent(), AcctRouteUpdateIssueRespDto.class);
			return ResponseDto.successResp(issueRespDto);

		} catch (Exception e) {
			log.error("修改商户默认账户路由，请求处理失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
