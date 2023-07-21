package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.constant.SecurityConstants;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanFunderFeign;
import com.kuye.chydan.service.core.dto.resp.FunderRechargeRespContent;
import com.kuye.chydan.service.core.dto.resp.FunderWithdrawRespDto;
import com.kuye.chydan.service.core.dto.resp.OrderLogFundRes;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.*;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.FunderWithdrawReqDto;
import com.sunyard.woopay.exchange.dto.QueryFunderWithDrawReqDto;
import com.sunyard.woopay.exchange.dto.QueryFunderWithdrawResDto;
import com.sunyard.woopay.exchange.dto.account.AcctFundRechargeDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * @author ：hwx
 * @date ：Created in 2022/8/31 15:30
 * @description：
 * @modified By：
 * @version:
 */
@Slf4j
@Service
public class FunderManager {
    @Autowired
    private ChydanFunderFeign chydanFunderFeign;

    public ApiRespDto<FunderWithdrawRespDto> funderWithdraw(ApiReqDto<FunderWithdrawReqDto> reqDto){
        com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto dto=new com.kuye.chydan.service.core.dto.req.FunderWithdrawReqDto();
        if(!"1".equals(dto.getWithdrawType())){
			return  ApiRespDto.fail(ResponseDto.failureResp("FAILED","只支持隔日到账"));
		}
		BeanUtils.copyProperties(reqDto.getContent(),dto);
        dto.setUserType(reqDto.getSourceType());
        dto.setUserId(reqDto.getSourceId());
        SingleResponse<FunderWithdrawRespDto> response=chydanFunderFeign.funderWithdraw(dto, SecurityConstants.FROM_IN);
        if(response.isSuccess()){
            return ApiRespDto.ok(ResponseDto.successResp(response.getData()));
        }else {
            return  ApiRespDto.fail(ResponseDto.failureResp(response.getErrCode(),response.getErrMessage()));
        }
    }

    public ApiRespDto<FunderRechargeRespContent> funderRecharge(ApiReqDto<AcctFundRechargeDto> reqDto){
        com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto dto=new com.kuye.chydan.service.core.dto.req.AcctFundRechargeDto();
        BeanUtils.copyProperties(reqDto.getContent(),dto);
        dto.setOrganId(reqDto.getSourceId());
        dto.setOrganType(reqDto.getSourceType());
        SingleResponse<FunderRechargeRespContent> response=chydanFunderFeign.recharge(dto, SecurityConstants.FROM_IN);
        if(response.isSuccess()){
            return ApiRespDto.ok(ResponseDto.successResp(response.getData()));
        }else {
            return ApiRespDto.ok(ResponseDto.failureResp(response.getErrCode(),response.getErrMessage()));
        }
    }

	/**
	 * 资方查询充值提现结果
	 *
	 * @param dto
	 * @return
	 */
	public ApiRespDto queryFunderWithdraw(QueryFunderWithDrawReqDto dto) {

		ApiRespDto apiRespDto;
		QueryFunderWithdrawResDto resDto = new QueryFunderWithdrawResDto();
		SingleResponse<OrderLogFundRes> result = chydanFunderFeign.queryFunderWithdrawAndRecharge(dto.getOutOrderId(), com.sunyard.woopay.common.core.constant.SecurityConstants.FROM);
		if (result.isSuccess()) {
			if (result.getData() == null) {
				resDto.setResult("F");
				resDto.setResultMsg(BizDealError.ALL_SYS_ERROR.getMsg());
				apiRespDto = ApiRespDto.success(ResponseDto.successResp(resDto));
			} else {
				resDto.setResult("S");
				resDto.setResultMsg("成功");
				resDto.setOutOrderId(result.getData().getOutOrderId());
				resDto.setOrderId(result.getData().getOrderId());
				resDto.setAmount(result.getData().getActionAmt().toString());
				resDto.setNotifyType(result.getData().getActionType());
				String status;
				// 翻译状态
				if (StringUtils.equals("4", result.getData().getOrderStatus())) {
					status = "02";
				} else if (StringUtils.equals("6", result.getData().getOrderStatus())) {
					status = "03";
				} else {
					status = "01";
				}
				resDto.setStatus(status);
				resDto.setRespMsg(result.getData().getRespMsg());
				resDto.setCreatedTime(result.getData().getCreatedTime().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_FULL)));
				if (result.getData().getCompTime() != null) {
					resDto.setCompTime(result.getData().getCompTime().format(DateTimeFormatter.ofPattern(DateUtils.STYLE_FULL)));
				}
				apiRespDto = ApiRespDto.success(ResponseDto.successResp(resDto));
			}
		} else {
			resDto.setResult("F");
			resDto.setResultMsg(BizDealError.ALL_SYS_ERROR.getMsg());
			apiRespDto = ApiRespDto.success(ResponseDto.successResp(resDto));
		}
		// 返回
		return apiRespDto;
	}


}
