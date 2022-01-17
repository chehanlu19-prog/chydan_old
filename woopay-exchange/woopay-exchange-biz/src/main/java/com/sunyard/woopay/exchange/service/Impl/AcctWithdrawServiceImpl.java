package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.OrderLogWithdraw;
import com.sunyard.woopay.exchange.dto.AcctWithdrawReqDto;
import com.sunyard.woopay.exchange.dto.AcctWithdrawRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.AcqRuleQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @Description 提现
 * @Author : zyf
 * @Date : 2021/11/28 09:44
 * @Version : 1.0
 */
@Slf4j
@Service("acctWithdrawService")
public class AcctWithdrawServiceImpl extends AbstractCommonReqService<AcctWithdrawReqDto> {

	@Autowired(required = false)
	private AccountServiceFeign accountServiceFeign;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Override
	public void bizValidate(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {
		AcctWithdrawRespDto acctWithdrawRespDto = new AcctWithdrawRespDto();
		//查询账户信息表
		log.debug("请求查询账户信息表：【所属源类型：{},所属源编号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId());
		ElecBookBatchQueryReqDto elecBookBatchQueryReqDto = new ElecBookBatchQueryReqDto();
		elecBookBatchQueryReqDto.setBlngSrcTp(reqContentDto.getBlngSrcTp());
		elecBookBatchQueryReqDto.setBlngSrcId(reqContentDto.getBlngSrcId());
		String galleryId = null;
		//查询该所属源所用渠道
		if(reqContentDto.getBlngSrcTp().equals("M")){
			R<CoreAcqRoute> coreAcqRouteR = coreFeign.queryAcqRouteInfByMerchantId(AcqRuleQueryDto.build(reqContentDto.getBlngSrcId()));
			if (coreAcqRouteR.isSuccess()) {
				galleryId = coreAcqRouteR.getData().getGalleryId();
			}else{
				return ApiRespDto.fail("","该所属源对应的通道信息不存在");
			}
		}else{
			return ApiRespDto.fail("","不支持该类型的机构提现");
		}
		elecBookBatchQueryReqDto.setGalleryId(galleryId);//通道编号
		elecBookBatchQueryReqDto.setBookType("01");//提现只查收款账簿
		R result = accountServiceFeign.queryElecBook(elecBookBatchQueryReqDto, SecurityConstants.FROM_IN);
		if(result.isFail()){
			return ApiRespDto.fail(result.getCode()+"",result.getMsg());
		}
		ElecBookBatchQueryRespDto elecBookBatchQueryRespDto = ConvertUtils.convertData(result.getData(),ElecBookBatchQueryRespDto.class);
		List<ElecBookBatchQueryRespDto.ElecBook> elecBooks = elecBookBatchQueryRespDto.getElecBooks();
		ElecBookBatchQueryRespDto.ElecBook withdrawElecBook = new ElecBookBatchQueryRespDto.ElecBook();
		if(elecBooks.size()==1){
			//只查询到一个收款户
			if(!elecBooks.get(0).getBookNo().equals(reqContentDto.getAcctNo())){
				throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_ELEC_BOOK_ERROR);
			}else {
				withdrawElecBook = elecBooks.get(0);
			}
		}
		if(elecBooks.size()!=1){
			String flg = "F";
			for(ElecBookBatchQueryRespDto.ElecBook elecBook : elecBooks){
				if(elecBook.getBookNo().equals(reqContentDto.getAcctNo())){
					flg = "T";
					withdrawElecBook = elecBook;
				}
			}
			if(flg.equals("F")){
				//查到的收款账簿列表中，不存在所要提现的账簿
				throw new OrderPayDealException(OrderPayDealError.NO_ACCT_INFO_ELEC_BOOK_ERROR);
			}
		}
		if(withdrawElecBook.getStatus() != "00"){
			//账户状态异常
			throw new OrderPayDealException(OrderPayDealError.ACCT_NO_STATUS_ERROR);
		}
//		if(withdrawElecBook.getUsableAmt().compareTo(reqContentDto.getAmt()) == -1){
//			//收款账簿可用余额小于提现金额
//			throw new OrderPayDealException(OrderPayDealError.LOW_USABLED_AMT_ERROR);
//		}


		//去订单中心生成提现订单
		saveAcctWithdraw(withdrawElecBook,reqContentDto);

		//调通道前置接口去提现
		// TODO: 2021/12/1  

		return null;
	}

	//在订单中心生成提现订单
	private void saveAcctWithdraw(ElecBookBatchQueryRespDto.ElecBook withdrawElecBook, AcctWithdrawReqDto reqContentDto) {
		OrderLogWithdraw orderLogWithdraw = new OrderLogWithdraw();
		orderLogWithdraw.setOrderId("");//订单编号
		orderLogWithdraw.setOutOrderId(reqContentDto.getOutWithdrawId());//外部订单编号
		orderLogWithdraw.setRequestTime(LocalDateTime.now());//请求时间
		orderLogWithdraw.setBizScenes("06");//支付场景-提现
		orderLogWithdraw.setBlngSrcTp(reqContentDto.getBlngSrcTp());//所属源类型
		orderLogWithdraw.setBlngSrcId(reqContentDto.getBlngSrcId());//所属源编号
		orderLogWithdraw.setAcctNo(reqContentDto.getAcctNo());//账簿号
//		orderLogWithdraw.setAmt(reqContentDto.getAmt());//提现金额
		orderLogWithdraw.setBkAcctId(reqContentDto.getBkAcctId());//银行收款账户编号
		orderLogWithdraw.setCurrency("CNY");//币种
		orderLogWithdraw.setOrderStatus("00");//订单状态-已受理
		orderLogWithdraw.setCreatedTime(LocalDateTime.now());//创建时间
		//调用订单中心提现订单创建接口
		// TODO: 2021/12/8
	}


}
