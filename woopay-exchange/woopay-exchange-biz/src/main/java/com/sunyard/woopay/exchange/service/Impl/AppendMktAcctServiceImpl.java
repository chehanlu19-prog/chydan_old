package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.MktAppendReqDto;
import com.sunyard.woopay.exchange.dto.MktRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.MktPoolReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Description 营销池资金申请
 * @Author : hwx
 * @Date : 2022/04/27 14:27
 * @Version : 1.0
 */
@Slf4j
@Service(" appendMktAcctService")
public class AppendMktAcctServiceImpl extends AbstractCommonReqService<MktAppendReqDto> {

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Override
	public void bizValidate(ApiReqDto request, MktAppendReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, MktAppendReqDto reqContentDto, Map<String, Object> context) {
		log.info("开始营销池资金追加，机构编号：{}，营销池id：{}", reqContentDto.getOrganId(),reqContentDto.getMktId());
		MktRespDto mktRespDto=new MktRespDto();

		log.info("查询该机构的营销账簿信息");
		BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
		bookQueryReqDto.setBlngSrcId(reqContentDto.getOrganId());
		bookQueryReqDto.setBookType(AcctBookTypeEnum.MKT_BOOK.getCode());
		R<BookQueryRespDto> bookQueryRespDtoR = accountServiceFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
		if(bookQueryRespDtoR.isFail()){
			log.info("查询机构的营销账簿信息异常");
			mktRespDto.setResult(BizDealError.MKT_BOOK_NO_ACCT.getCode());
			mktRespDto.setResultMsg(BizDealError.MKT_BOOK_NO_ACCT.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(mktRespDto));
		}

		MktPoolReqDto mktPoolReqDto=new MktPoolReqDto();
		mktPoolReqDto.setAppendAmount(new BigDecimal(reqContentDto.getAppendAmount()));
		mktPoolReqDto.setOrganId(reqContentDto.getOrganId());
		mktPoolReqDto.setMktId(reqContentDto.getMktId());
		mktPoolReqDto.setMktType("2");//资金追加
		log.info("【营销池资金追加】调账户中心入参数{}",mktPoolReqDto);
		R result=accountServiceFeign.applyAndAppendElecBook(mktPoolReqDto);
		log.info("【营销池资金追加】调账户中心出参数{}",result);
		if(result.isFail()){
			if("apply".equals(result.getMsg())){
				mktRespDto.setResult(BizDealError.MKT_AMOUNT_APPLY_LACK.getCode());
				mktRespDto.setResultMsg(BizDealError.MKT_AMOUNT_APPLY_LACK.getMsg());
			}else if("append".equals(result.getMsg())){
				mktRespDto.setResult(BizDealError.MKT_AMOUNT_APPEND_LACK.getCode());
				mktRespDto.setResultMsg(BizDealError.MKT_AMOUNT_APPEND_LACK.getMsg());
			}else {
				mktRespDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
				mktRespDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
			}
			log.info("追加！");
			return ApiRespDto.success(ResponseDto.successResp(mktRespDto));
		}
		mktRespDto.setResult("S");
		mktRespDto.setResultMsg("营销池资金追加成功");
		return ApiRespDto.success(ResponseDto.successResp(mktRespDto));
	}



}
