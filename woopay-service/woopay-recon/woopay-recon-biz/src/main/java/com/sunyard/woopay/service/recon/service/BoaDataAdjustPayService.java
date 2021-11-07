package com.sunyard.woopay.service.recon.service;

import com.sunyard.woopay.service.recon.entity.BoaResultDetail;

/**
 * 对账单调账（支付）
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
public interface BoaDataAdjustPayService {

    void handlerPayStatusDiff(BoaResultDetail boaResultDetail);

    void handlerPayAmtDiff(BoaResultDetail boaResultDetail);

    void handlerRefundStatusDiff(BoaResultDetail boaResultDetail);

    void handlerRefundAmtDiff(BoaResultDetail boaResultDetail);
}
