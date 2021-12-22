package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.recon.service.ReconService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author zin.zh
 * @description 执行对账
 * @createTime 2021/12/18 10:10
 */
@Slf4j
@Service
public class ReconSchedule {

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    @Qualifier
    private Map<String, ReconService> reconServiceMap;

    /**
     * 对账文件生成任务
     *
     * @param executeParams
     */
    @XxlJob("ReconHandler")
    public void reconFileJobHandler() {
        // 1. 按照交易日期< 当前日期-1 , 对账状态为0未对账,  交易状态为已完成、已退款的所有数据执行对账， 核对订单的放款状态是否已放款、分账状态是否已分账、记账状态是否已记账, 匹配成功修改状态为已对账, 否则为未对账
        // 交易日期
        String reconDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);
        woopayOrderFeign.actualRecon(reconDate, SecurityConstants.FROM_IN);
        String unDoReconStatus = "0";
        String payOrderStatus = "3";
        String refOrderStatus = "6";
        String funder_pay_status = "5/6";
        String split_status = "5";
        String charge_off_status = "3";
        // 2. 生成对账记录 进多少 出多少
    }
}
