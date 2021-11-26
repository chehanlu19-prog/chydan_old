package com.sunyard.woopay.credit.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeNotifyFunderReqDto;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/26
 */
@Slf4j
@Service
@AllArgsConstructor
public class FunderManager {

	/**
	 * 授信额度通知资金方
	 * 1.调资金方接口
	 * 2.返回结果
	 */
	public R quotaNotifyFunder(CrUserCreditInfo req, BigDecimal creditAmt) {
		try{
			//todo 调资金方接口

			return R.ok();
		}catch (Exception e){
			log.error("授信额度通知资金方，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}


	/**
	 * 额度变动通知资金方
	 * 1.调资金方接口
	 * 2.返回结果
	 */
	public R quotaChangeNotifyFunder(QuotaChangeNotifyFunderReqDto req) {
		try{
			//todo 调资金方接口

			return R.ok();
		}catch (Exception e){
			log.error("额度变动通知资金方，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}
}
