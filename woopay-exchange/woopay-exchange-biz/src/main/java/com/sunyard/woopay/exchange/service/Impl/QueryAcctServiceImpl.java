package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 电子账簿查询
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("queryAcctService")
public class QueryAcctServiceImpl extends AbstractCommonReqService<QueryAcctReqDto> {

	@Autowired(required = false)
	private AcctInfoMainMapper acctInfoMainMapper;


	@Autowired(required = false)
	private AcctInfoElecBookMapper acctInfoElecBookMapper;

	@Override
	public void bizValidate(ApiReqDto request, QueryAcctReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryAcctReqDto reqContentDto, Map<String, Object> context) {
		log.debug("请求查询账户信息：【所属源类型：{},所属源编号{},账簿类型{},账簿号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId(),reqContentDto.getType(),reqContentDto.getAcctNo());
		//查询账户信息表
		List<AcctInfoMain> acctInfoMainList = new ArrayList<AcctInfoMain>();
		Map<String,Object> map = new HashMap<>();
		map.put("blngSrcId",reqContentDto.getBlngSrcId());
		map.put("blngSrcTp",reqContentDto.getBlngSrcTp());
		acctInfoMainList = acctInfoMainMapper.selectByMap(map);
		if(acctInfoMainList == null || acctInfoMainList.size() == 0){
			//无账户信息
			throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_MAIN_ERROR);
		}
		if(acctInfoMainList.size() > 1){
			//账户信息异常，一个所属源只能有一个账户
			throw new OrderPayDealException(OrderPayDealError.ACCT_INFO_MAIN_NUM_ERROR);
		}
		AcctInfoMain acctInfoMain = acctInfoMainList.get(0);

		//查询电子账簿表
		List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<AcctInfoElecBook>();
		Map<String,Object> bookMap = new HashMap<>();
		bookMap.put("acctNo",acctInfoMain.getAcctNo());
		bookMap.put("bookType",reqContentDto.getType());
		bookMap.put("bookNo",reqContentDto.getAcctNo());
		acctInfoElecBookList = acctInfoElecBookMapper.selectByMap(bookMap);
		if(acctInfoElecBookList == null || acctInfoElecBookList.size() == 0){
			//该账户下无账簿信息
			throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_ELEC_BOOK_ERROR);
		}

		//组装账户信息列表
		List<Map<String,Object>> acctInfo = new ArrayList<Map<String,Object>>();
		for(AcctInfoElecBook acctInfoElecBook : acctInfoElecBookList){
			Map<String,Object> acctInfoMap = new HashMap<>();
			acctInfoMap.put("acctNo",acctInfoElecBook.getBookNo());//账户号(电子账簿号)
			acctInfoMap.put("galleryId",acctInfoMain.getGalleryId());//通道编号
			acctInfoMap.put("type",acctInfoElecBook.getBookType());//账户类型(电子账簿类型)
			acctInfoMap.put("acctNo",acctInfoElecBook.getBookName());//账户名称(电子账簿名称)
			acctInfoMap.put("totalAmt",acctInfoElecBook.getTotalAmt());//账户总额
			acctInfoMap.put("freezeAmt",acctInfoElecBook.getFreezeAmt());//账户冻结余额
			acctInfoMap.put("usableAmt",acctInfoElecBook.getUsableAmt());//账户可用余额
			acctInfoMap.put("currency",acctInfoElecBook.getCurrency());//币种
			acctInfoMap.put("effectTime",acctInfoElecBook.getEffectTime());//账户生效时间
			acctInfoMap.put("invalidTime",acctInfoElecBook.getInvalidTime());//账户失效时间
			acctInfoMap.put("status",acctInfoElecBook.getStatus());//账户状态
			acctInfoMap.put("createdTime",acctInfoElecBook.getCreatedTime());//账户创建时间
			acctInfo.add(acctInfoMap);
		}

		//组装返回信息
		QueryAcctRespDto queryPayOrderRespDto = new QueryAcctRespDto();
		queryPayOrderRespDto.setBlngSrcId(reqContentDto.getBlngSrcId());
		queryPayOrderRespDto.setBlngSrcTp(reqContentDto.getBlngSrcTp());
		queryPayOrderRespDto.setAcctInfo(acctInfo);
		return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
	}



}
