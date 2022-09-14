package com.sunyard.woopay.exchange.service.Impl;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.MktPoolReqDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.exchange.dto.MktReleaseReqDto;
import com.sunyard.woopay.exchange.dto.MktRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Description 营销池资金释放
 * @Author : hwx
 * @Date : 2022/04/27 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("releaseMktAcctService")
public class ReleaseMktAcctServiceImpl extends AbstractCommonReqService<MktReleaseReqDto> {

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired
	private ChydanAcctFeign chydanAcctFeign;

	@Override
	public void bizValidate(ApiReqDto request, MktReleaseReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, MktReleaseReqDto reqContentDto, Map<String, Object> context) {
		//营销释放-营销占用账簿转入营销账簿
		log.info("开始营销池资金释放，机构编号：{}，营销池id：{}", reqContentDto.getOrganId(),reqContentDto.getMktId());
		MktRespDto mktRespDto=new MktRespDto();
		log.info("查询该机构的营销账簿信息");
		BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
		bookQueryReqDto.setBlngSrcId(reqContentDto.getOrganId());
		//营销冻结账簿
		bookQueryReqDto.setBookType("BOOK_MKT_IN");
		SingleResponse<BookQueryRespDto> bookQueryRespDtoR = chydanAcctFeign.queryAcctBookById(bookQueryReqDto, SecurityConstants.FROM_IN);
		if(!bookQueryRespDtoR.isSuccess()){
			log.info("查询机构的营销占用账簿信息异常");
			mktRespDto.setResult(BizDealError.MKT_BOOK_NO_ACCT.getCode());
			mktRespDto.setResultMsg(BizDealError.MKT_BOOK_NO_ACCT.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(mktRespDto));
		}

		MktPoolReqDto mktPoolReqDto=new MktPoolReqDto();
		mktPoolReqDto.setReleaseAmount(new BigDecimal(reqContentDto.getReleaseAmount()));
		mktPoolReqDto.setOrganId(reqContentDto.getOrganId());
		mktPoolReqDto.setMktId(reqContentDto.getMktId());
		mktPoolReqDto.setMktType("3");//资金释放
		log.info("【营销池资金释放】调账户中心入参数{}",mktPoolReqDto);
		R result=chydanOrderFeign.releaseElecBook(mktPoolReqDto);
		log.info("【营销池资金释放】调账户中心出参数{}",result);
		if(result.isFail()){
			if("release".equals(result.getMsg())){
				mktRespDto.setResult(BizDealError.MKT_AMOUNT_REL_LACK.getCode());
				mktRespDto.setResultMsg(BizDealError.MKT_AMOUNT_REL_LACK.getMsg());
			}else {
				mktRespDto.setResult(BizDealError.CR_SYS_ERROR.getCode());
				mktRespDto.setResultMsg(BizDealError.CR_SYS_ERROR.getMsg());
			}
			log.info("申请失败！");
			return ApiRespDto.success(ResponseDto.successResp(mktRespDto));
		}
		mktRespDto.setResult("S");
		mktRespDto.setResultMsg("营销池资金释放成功");
		return ApiRespDto.success(ResponseDto.successResp(mktRespDto));
	}



}
