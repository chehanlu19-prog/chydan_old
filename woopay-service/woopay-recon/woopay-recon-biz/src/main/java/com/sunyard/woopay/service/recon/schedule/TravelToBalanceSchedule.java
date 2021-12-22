package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.feign.WoopayOrderReconFeign;
import com.sunyard.woopay.service.recon.service.ReconService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    @Autowired
    private WoopayOrderReconFeign woopayOrderReconFeign;

    /**
     * 将T-1日在途资金完成对账后结算至可用金额
     *
     * @param
     */
    @XxlJob("TravelToBalanceHandler")
    public boolean travelToBalanceHandler() {
        String param = XxlJobHelper.getJobParam(); // 获取参数
        String organId = read(param, "organId");
        List<String> organList = null;
        // 确定本次交易的商户范围
        if (StringUtils.isEmpty(organId)) {
            organList = new ArrayList<>(); // TODO 查询所有商户信息
        } else {
            organList = new ArrayList<>();
            organList.add(organId);
        }
        // 确定账单日期
        String billDate = read(param, "billDate");
        if (StringUtils.isEmpty(billDate)) {
            billDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);
        } else if (!DateUtils.isValidDate(billDate, "yyyyMMdd")) {
            return XxlJobHelper.handleFail("传入的billDate参数格式异常"); // v2.3.0 设置任务结果
        }
        travelToBalance(organList, billDate);
        // 1.查询所有有效商户
        // 2. 判断商户前一日的执行状况
        // 1. 计算所有支付成功(包括已退款)的交易中的订单总金额-通道手续费-退款备付金-服务费 按照商户汇总
        // 2. 根据商户号去账户中心查询 T-1日 在途账簿在退款场景下的所有出账汇总
        // 3. 计算商户汇总-商户在途退款=结算金额
        // 4. 结算接口(分账) 在途分可用
        return XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    private void travelToBalance(List<String> organList, String billDate) {
        for (String organId : organList) {
            travelToBalance(organId, billDate);
        }
    }

    private void travelToBalance(String organId, String billDate) {
        // 判断机构+日期是否已经做过结算
        OrderLogSettle orderLogSettle = woopayOrderReconFeign.findOne(organId, billDate, SecurityConstants.FROM_IN);
        // 该日未结算或结算失败的商户需再次进行结算
        if (orderLogSettle == null || StringUtils.equals(orderLogSettle.getSettleStatus(), "0")) {
            executeSettle(organId, billDate);
        } else if (StringUtils.equals(orderLogSettle.getSettleStatus(), "1")) {
            log.error("商户:[{}],账单日期[{}],资金正在结算中, 不可重复发起");
        } else {
            log.error("商户:[{}],账单日期[{}],资金已经结算完成, 不可重复发起");
        }
    }

    private void executeSettle(String organId, String billDate) {
        // 1. 计算应结算金额， 根据机构号、账单日期, 统计当日该机构所有支付订单信息
    }

    private String read(String param, String organId) {
        if (StringUtils.isEmpty(param)) {
            return null;
        }
        if (JSONUtil.isJson(param)) {
            return JSONUtil.parseObj(param).get(organId, String.class);
        }
        return null;
    }
}
