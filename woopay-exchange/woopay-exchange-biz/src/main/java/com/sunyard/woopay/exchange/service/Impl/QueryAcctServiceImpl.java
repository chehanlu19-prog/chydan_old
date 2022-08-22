package com.sunyard.woopay.exchange.service.Impl;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.AcqRuleQueryDto;
import com.kuye.chydan.service.core.dto.req.CoreAcqRouteReqDto;
import com.kuye.chydan.service.order.dto.req.account.ElecBookBatchQueryReqDto;
import com.kuye.chydan.service.order.dto.resp.account.ElecBookBatchQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.exchange.dto.QueryAcctReqDto;
import com.sunyard.woopay.exchange.dto.QueryAcctRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TODO 暂未提供
 * @Description 电子账簿查询
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("queryAcctService")
public class QueryAcctServiceImpl extends AbstractCommonReqService<QueryAcctReqDto> {

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryAcctReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryAcctReqDto reqContentDto, Map<String, Object> context) {
		QueryAcctRespDto queryAcctRespDto = new QueryAcctRespDto();
		log.info("请求查询账户信息：【所属源类型：{},所属源编号{},账簿类型{},账簿号{}】",reqContentDto.getBlngSrcTp(),reqContentDto.getBlngSrcId(),reqContentDto.getType(),reqContentDto.getAcctNo());

		String galleryId = null;
		//当查询者为商户时，查询该所属源所用渠道
		if(reqContentDto.getBlngSrcTp().equals("M")){
			R<CoreAcqRouteReqDto> coreAcqRouteR = coreFeign.queryAcqRouteInfByMerchantId(AcqRuleQueryDto.build(reqContentDto.getBlngSrcId()));
			if (coreAcqRouteR.isSuccess()) {
				galleryId = coreAcqRouteR.getData().getGalleryId();
			}else {
				return ApiRespDto.fail("","该所属源对应的通道信息不存在");
			}
		}

		//去账户中心查询账簿信息表
		R result = new R();
		if(reqContentDto.getAcctNo()==null || reqContentDto.getAcctNo().equals("")){
			//查询该账户下的账簿号
			ElecBookBatchQueryReqDto elecBookBatchQueryReqDto = new ElecBookBatchQueryReqDto();
			elecBookBatchQueryReqDto.setBlngSrcTp(reqContentDto.getBlngSrcTp());
			elecBookBatchQueryReqDto.setBlngSrcId(reqContentDto.getBlngSrcId());
			elecBookBatchQueryReqDto.setGalleryId(galleryId);
			elecBookBatchQueryReqDto.setBookType(reqContentDto.getType());
			result = chydanOrderFeign.queryElecBook(elecBookBatchQueryReqDto,SecurityConstants.FROM_IN);
			if(result.isFail()){
				queryAcctRespDto.setResult("F");
				queryAcctRespDto.setResultMsg(result.getMsg());
				return ApiRespDto.success(ResponseDto.successResp(queryAcctRespDto));
			}
		}else {
			//查询特定的账簿号
			/*result = accountServiceFeign.queryElecBook(reqContentDto.getAcctNo(), SecurityConstants.FROM_IN);
			if(result.isFail()){
				queryAcctRespDto.setResult("F");
				queryAcctRespDto.setResultMsg(result.getMsg());
				return ApiRespDto.success(ResponseDto.successResp(queryAcctRespDto));
			}*/
		}
		ElecBookBatchQueryRespDto elecBookBatchQueryRespDto = ConvertUtils.convertData(result.getData(), ElecBookBatchQueryRespDto.class);
		List<ElecBookBatchQueryRespDto.ElecBook> elecBooks = elecBookBatchQueryRespDto.getElecBooks();
		log.info("查询账簿信息结果：【电子账簿信息{}】",elecBooks);

		//组装返回数据
		queryAcctRespDto.setBlngSrcId(reqContentDto.getBlngSrcId());
		queryAcctRespDto.setBlngSrcTp(reqContentDto.getBlngSrcTp());
		List<Map<String,Object>> acctInfo = new ArrayList<Map<String,Object>>();
		for(ElecBookBatchQueryRespDto.ElecBook elecBook : elecBooks){
			Map<String,Object> acctInfoMap = new HashMap<>();
			acctInfoMap.put("acctNo",elecBook.getBookNo());//账户号(电子账簿号)
			acctInfoMap.put("galleryId",galleryId);//通道编号
			acctInfoMap.put("type",elecBook.getBookType());//账户类型(电子账簿类型)
			acctInfoMap.put("name",elecBook.getBookName());//账户名称(电子账簿名称)
			acctInfoMap.put("totalAmt",elecBook.getTotalAmt());//账户总额
			acctInfoMap.put("freezeAmt",elecBook.getFreezeAmt());//账户冻结余额
			acctInfoMap.put("usableAmt",elecBook.getUsableAmt());//账户可用余额
			acctInfoMap.put("currency",elecBook.getCurrency());//币种
			acctInfoMap.put("effectTime",elecBook.getEffectTime());//账户生效时间
			acctInfoMap.put("invalidTime",elecBook.getInvalidTime());//账户失效时间
			acctInfoMap.put("status",elecBook.getStatus());//账户状态
			acctInfoMap.put("createdTime","");//账户创建时间
			acctInfo.add(acctInfoMap);
		}
		queryAcctRespDto.setAcctInfo(acctInfo);
		return ApiRespDto.success(ResponseDto.successResp(queryAcctRespDto));
	}



}
