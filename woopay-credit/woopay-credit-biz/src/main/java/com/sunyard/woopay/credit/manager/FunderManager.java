package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CustInComeRespDto;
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
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if(!"10000".equals(response.getCode())){
				log.info("用户进件调用资方接口失败");
				return null;
			}
			CustInComeRespDto custInComeRespDto =  JSONUtil.toBean((JSONObject) response.getData(),CustInComeRespDto.class);
			return custInComeRespDto;
		} catch (Exception e) {
			log.info("用户进件失败",e);
			return null;
		}
	}

	/**
	 * 客户借款申请
	 * @param req
	 * @return
	 */
	public ResultRespDto custBorrowApply(CustBorrowApply req){
		try {
			req.validateParam();
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if(!"10000".equals(response.getCode())){
				log.info("客户借款申请调用资方接口失败");
				return null;
			}
			ResultRespDto resultRespDto =  JSONUtil.toBean((JSONObject) response.getData(),ResultRespDto.class);
			return resultRespDto;
		} catch (Exception e) {
			log.info("客户借款申请失败",e);
			return null;
		}
	}

	/**
	 * 放款通知
	 * @param req
	 * @return
	 */
	public ResultRespDto loanNotify(CustLoanNotify req){
		try {
			req.validateParam();
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			if(!"10000".equals(response.getCode())){
				log.info("放款通知调用资方接口失败");
				return null;
			}
			ResultRespDto resultRespDto =  JSONUtil.toBean((JSONObject) response.getData(),ResultRespDto.class);
			return resultRespDto;
		} catch (Exception e) {
			log.info("放款通知资方失败",e);
			return null;
		}

	}

	/**
	 * 客户退款通知
	 * @param req
	 * @return
	 */
	public ResultRespDto custRefundNotify(CustRefundNotify req){
		ResultRespDto resultRespDto = new ResultRespDto();
		try {
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			resultRespDto.setResult("S");
			resultRespDto.setResultMsg("成功");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return resultRespDto;
	}

	/**
	 * 商户退款通知
	 * @param req
	 * @return
	 */
	public ResultRespDto mchRefundNotify(MchRefundNotify req){
		ResultRespDto resultRespDto = new ResultRespDto();
		try {
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			resultRespDto.setResult("S");
			resultRespDto.setResultMsg("成功");

		} catch (Exception e) {
			e.printStackTrace();
		}
		return resultRespDto;
	}

	/**
	 * 客户退款申请
	 * @param req
	 * @return
	 */
	public ResultRespDto custRefundApply(CustRefundApply req){
		ResultRespDto resultRespDto = new ResultRespDto();
		try {
			FunderResponse response = funderClient.funderExecute(req);
			log.info("应答数据：{}", JSONUtil.toJsonStr(response));
			resultRespDto.setResult("S");
			resultRespDto.setResultMsg("成功");

		} catch (Exception e) {
			e.printStackTrace();
		}
		return resultRespDto;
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
	 * 客户还款
	 * @return
	 */
	public R custRepaymentNotify(CustRepaymentNotifyReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();

			return R.ok();
		} catch (Exception e) {
			log.info("客户还款通知异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
