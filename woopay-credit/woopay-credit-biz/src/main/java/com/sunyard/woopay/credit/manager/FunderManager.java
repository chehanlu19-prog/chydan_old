package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.CustomerInCome;
import com.sunyard.woopay.credit.dto.req.DepositQueryReqDto;
import com.sunyard.woopay.credit.dto.req.FunderInterDto;
import com.sunyard.woopay.credit.dto.req.MerchantIncome;
import com.sunyard.woopay.credit.dto.resp.CustInComeRespDto;
import com.sunyard.woopay.credit.dto.resp.DepositQueryRespDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.sendFunder.FunderClient;
import com.sunyard.woopay.credit.sendFunder.FunderResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description:资方
 * @Auther: ali.lv
 * @create: 2021/12/09
 */
@Slf4j
@Service
@AllArgsConstructor
public class FunderManager {

	private final FunderClient funderClient;

	/**
	 * 客户进件
	 * @return
	 */
	public CustInComeRespDto customerIncome(CustomerInCome req){
		try {
			//参数校验
			req.validateParam();
			CustInComeRespDto custInComeRespDto = new CustInComeRespDto();
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if("40005".equals(response.getCode())){
				log.info(response.getSubMsg());
				custInComeRespDto.setResult("A");
				custInComeRespDto.setResultMsg(response.getSubMsg());
				return custInComeRespDto;
			}
			if(!"10000".equals(response.getCode())){
				log.info("用户进件调用资方接口失败");
				return null;
			}
			custInComeRespDto =  JSONUtil.toBean((JSONObject) response.getData(),CustInComeRespDto.class);
			return custInComeRespDto;
		} catch (Exception e) {
			log.info("用户进件失败",e);
			return null;
		}
	}

	public ResultRespDto funderInter(FunderInterDto funderInter){
		try {
			FunderResponse response = null;
			if(null != funderInter.getCustBorrowApply()){
				log.info("客户借款申请调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustBorrowApply());
			}
			if(null != funderInter.getCustRefundApply()){
				log.info("客户退款申请调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustRefundApply());
			}
			if(null != funderInter.getCustRefundNotify()){
				log.info("客户退款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustRefundNotify());
			}
			if(null != funderInter.getCustLoanNotify()){
				log.info("放款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getCustLoanNotify());
			}
			if(null != funderInter.getMchRefundNotify()){
				log.info("商户退款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getMchRefundNotify());
			}
			if(null != funderInter.getRepaymentNotify()){
				log.info("客户还款通知调用资方接口");
				response = funderClient.funderExecute(funderInter.getRepaymentNotify());
			}
			if(null != funderInter.getCustBorrowCancel()){
				log.info("借款申请取消通知资方接口");
				response = funderClient.funderExecute(funderInter.getCustBorrowCancel());
			}
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if(!"10000".equals(response.getCode())){
				log.info("调用资方接口失败");
				return null;
			}
			ResultRespDto resultRespDto =  JSONUtil.toBean((JSONObject) response.getData(),ResultRespDto.class);
			return resultRespDto;
		} catch (Exception e) {
			log.info("调用资方接口异常",e);
			return null;
		}
	}

	/**
	 * 商户进件
	 * @return
	 */
	public R merchantIncome(MerchantIncome req){
		try {
			//参数校验
			req.validateParam();

			return R.ok();
		} catch (Exception e) {
			log.info("商户进件失败",e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 4015-查询资方保证金信息
	 * @param
	 * @return
	 */
	public FunderResponse<DepositQueryRespDto> requestFunder( FunderInterDto funderInter){
		FunderResponse<DepositQueryRespDto> response = null;
		if (funderInter.getDepositQueryReqDto() != null){
			log.info("查询资方保证金信息接口");
			try {
				response = funderClient.funderExecute(funderInter.getDepositQueryReqDto());
			} catch (Exception e) {
				log.error("查询资方保证金信息接口,调资方接口失败,{}",e.getMessage());
			}

		}
		return response;
	}

}
