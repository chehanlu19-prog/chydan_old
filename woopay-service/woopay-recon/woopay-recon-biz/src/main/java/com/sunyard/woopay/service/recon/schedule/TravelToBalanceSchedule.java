package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconFileEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.recon.service.ReconService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author xin.zh
 * @description 将T-1日在途资金完成对账后结算至可用金额
 * @createTime 2021/12/18 10:10
 */
@Slf4j
@Service
public class TravelToBalanceSchedule {

    @Autowired
    private CoreFeign coreFeign;

    @Autowired
    @Qualifier
    private Map<String, ReconService> reconServiceMap;

    /**
     * 将T-1日在途资金完成对账后结算至可用金额
     * @param
     */
    @XxlJob("ReconFileJobHandler")
    public void reconFileJobHandler(){
        String param = XxlJobHelper.getJobParam(); // 获取参数

        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
        // 计算昨日在途转可用的金额
        // 1.查询所有有效商户
        // 2. 判断商户前一日的执行状况
        // 1. 计算所有支付成功(包括已退款)的交易中的订单总金额-通道手续费-退款备付金-服务费 按照商户汇总
        // 2. 根据商户号去账户中心查询 T-1日 在途账簿在退款场景下的所有出账汇总
        // 3. 计算商户汇总-商户在途退款=结算金额
        // 4. 结算接口(分账) 在途分可用

        // TODO 结算记录表  id  账单日期 商户号 结算金额 结算状态  执行日期 执行时间 创建时间 更新时间 扩展字段
    }
}
