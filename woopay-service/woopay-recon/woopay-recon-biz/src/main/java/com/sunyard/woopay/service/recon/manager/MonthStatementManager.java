//package com.sunyard.woopay.service.recon.manager;
//
//import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
//import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
//import com.sunyard.woopay.common.sequence.sequence.Sequence;
//import com.sunyard.woopay.service.recon.service.*;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
///**
// * @author daoq.c
// * @description 执行订单对账
// * @createTime 2022/03/07 10:10
// */
//@Slf4j
//@Service
//public class MonthStatementManager {
//
//    @Autowired
//    @Qualifier("snowflakeSequence")
//    private Sequence sequence;
//
//    @Autowired
//    private ReProcessLogService reProcessLogService;
//
//    @Autowired
//    private ReProcessDtlLogService reProcessDtlLogService;
//
//    @Autowired
//    private ReOrderDtlLogService reOrderDtlLogService;
//
//    @Autowired
//    private ReOrderPlatDataService reOrderPlatDataService;
//
//    @Autowired
//    private ReGalleryPlatDataService reGalleryPlatDataService;
//
//    @Autowired
//    private SendMessageNotify sendMessageNotify;
//
//    /**
//     * 生成对账单
//     * @param organtId
//     * @param month
//     * @throws Exception
//     */
//    public void generateStatement(String organtId, String month) throws Exception{
//        try {
//            log.info("《===开始，月度对账单文件生成，日期：{}",month);
//
//            log.info("《===结束，月度对账单文件生成");
//
//        } catch (Exception e) {
//            log.error("月度对账单文件生成，业务处理失败：", e);
//            throw new BusinessProcessFailException(ReconBizDealError.RE_MONTH_STATEMENT_GENERATE_FAILD);
//        }
//    }
//}
