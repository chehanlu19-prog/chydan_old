package com.sunyard.woopay.service.channel.cpcn.tools;

import com.sunyard.woopay.common.core.util.StringUtils;
import payment.api.tx.TxBaseResponse;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/6 10:18
 */
public class CpcnResultTool {
    public static boolean isSuccess(TxBaseResponse txBaseResponse) {
        return StringUtils.equals("2000", txBaseResponse.getCode());
    }
}
