package com.sunyard.woopay.service.recon.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.data.dto.resp.ReFundBillFileLogRespDto;
import com.sunyard.woopay.data.dto.resp.ReMchBillFileLogRespDto;
import com.sunyard.woopay.data.dto.resp.RePlatBillFileLogRespDto;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.service.*;
import com.sunyard.woopay.service.recon.utils.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static com.sunyard.woopay.service.recon.manager.FrontManagerReconManager.getDay;
import static com.sunyard.woopay.service.recon.service.impl.AgencyStatementServiceImpl.createCsvFile;

/**
 * @author daoq.c
 * @description 执行订单对账
 * @createTime 2022/03/07 10:10
 */
@Slf4j
@Service
public class MonthStatementManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Value("${billFilePutPath}")
    private String billFilePutPath;

    @Value("${recon.mchantZipPath}")
    private String mchantZipPath;

    @Autowired
    private OssService ossService;

    @Autowired
    private SendMessageNotify sendMessageNotify;

    @Autowired
    private CoreOrganInfoMapper coreOrganInfoMapper;

    @Autowired
    private ReOrganFileLogService reOrganFileLogService;

    @Autowired
    private ReOrderDtlLogService reOrderDtlLogService;

    @Autowired
    private ReStatisticsMchService reStatisticsMchService;

    @Autowired
    private OrderLogPayMapper orderLogPayMapper;

    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @Autowired
    private ReOrderDtlLogMapper reOrderDtlLogMapper;

    @Autowired
    private ReBillRecordLogService reBillRecordLogService;

    @Autowired
    private ReOrganBillFileLogMapper reOrganBillFileLogMapper;

    @Autowired
    private ReStatisticsCollectMchMapper reStatisticsCollectMchMapper;

    @Autowired
    private ReStatisticsFundService reStatisticsFundService;

    @Autowired
    private ReStatisticsPlatService  reStatisticsPlatService;

    @Autowired
    private OrderLogRefundMapper orderLogRefundMapper;

    @Autowired
    private ReProcessLogMapper reProcessLogMapper;

    @Autowired
    private ReStatisticsFundMapper reStatisticsFundMapper;

    @Autowired
    private ReStatisticsPlatMapper reStatisticsPlatMapper;

    /**
     * 生成对账单
     * @param organtId
     * @param billMonth
     * @throws Exception
     */
    public void generateStatement(String organtId, String billMonth) throws Exception{
        try {
            log.info("====》开始，月度对账单文件生成，日期：{}",billMonth);
            QueryWrapper queryWrappers = new QueryWrapper();
            queryWrappers.eq(StringUtils.isNotEmpty(organtId),"organ_id", organtId);
            queryWrappers.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
            List<CoreOrganInfo> organList = coreOrganInfoMapper.selectList(queryWrappers);

            for (CoreOrganInfo coreOrganInfo : organList) {
                // 校验月度账单是否已生成
                QueryWrapper queryWrapper1 = new QueryWrapper();
                queryWrapper1.eq("organ_id", coreOrganInfo.getOrganId());
                queryWrapper1.eq("file_type", "02");
                queryWrapper1.eq("bill_date", billMonth);
                ReOrganBillFileLog reOrganBillFileLog = reOrganFileLogService.getOne(queryWrapper1);
                if(null != reOrganBillFileLog){
                    log.error("====》商户:[{}]，账单日期[{}]，月度账单已经生成, 不可重复发起", coreOrganInfo.getOrganId(), billMonth);
                    continue;
                }
                // 转换日期范围
                String startBillDate = billMonth + "01";
                String endBillDate = DateUtils.lastDateOfMonth(startBillDate, "yyyyMMdd");

                // 校验日账单是否有生成完成
                Page page = new Page();
                page.setSize(31);
                ReOrganFileLogReqDto bizContent = new ReOrganFileLogReqDto();
                bizContent.setBillStartDate(startBillDate);
                bizContent.setBillEndDate(endBillDate);
                bizContent.setOrganId(coreOrganInfo.getOrganId());
                bizContent.setFileType("01");
                // 拆分账单日期查询范围
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                Calendar cal = Calendar.getInstance();
                cal.setTime(sdf.parse(bizContent.getBillStartDate()));

                if(StringUtils.equals(coreOrganInfo.getType(), "M")){

                    IPage<ReMchBillFileLogRespDto> respDtoIPage = reOrganBillFileLogMapper.selectReOrganBillFileLogRespDtoList(page,bizContent);
                    for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getDay(cal)) {
                        String billDate = sdf.format(d);
                        boolean isHandler = false;
                        for(ReMchBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
                            if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
                                // 已生成
                                isHandler = true;
                                break;
                            }
                        }
                        if(!isHandler){
                            // 查询对账总流程进度
                            QueryWrapper queryWrapper2 = new QueryWrapper();
                            queryWrapper2.eq("bill_date", billDate);
                            ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper2);
                            if(null==reProcessLog || !(reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
                                // 未生成
                                log.error("====》商户:[{}]，账单日期[{}]，日账单文件未生成", coreOrganInfo.getOrganId(), billDate);
                                throw new RuntimeException("商户日账单文件未生成！");
                            }
                            // 查询订单对账明细结果，判断是否为无收支
                            queryWrapper2.eq("merchant_id", coreOrganInfo.getOrganId());
                            queryWrapper2.notIn("order_type", "03");
                            Integer total = reOrderDtlLogMapper.selectCount(queryWrapper2);
                            if(total!=0){
                                // 未生成
                                log.error("====》商户:[{}]，账单日期[{}]，日账单文件未生成", coreOrganInfo.getOrganId(), billDate);
                                throw new RuntimeException("商户日账单文件未生成！");
                            }
                        }
                    }
                    // 商户月度账单
                    generateStatementMch(coreOrganInfo, startBillDate, endBillDate, billMonth);

                } else if(StringUtils.equals(coreOrganInfo.getType(), "F")){
                    IPage<ReFundBillFileLogRespDto> respDtoIPage = reStatisticsFundMapper.selectBillFileLogRespDtoList(page,bizContent);
                    for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getDay(cal)) {
                        String billDate = sdf.format(d);
                        boolean isHandler = false;
                        for(ReFundBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
                            if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
                                // 已生成
                                isHandler = true;
                                break;
                            }
                        }
                        if(!isHandler){
                            // 查询对账总流程进度
                            QueryWrapper queryWrapper3 = new QueryWrapper();
                            queryWrapper3.eq("bill_date", billDate);
                            ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper3);
                            if(null==reProcessLog || !(reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
                                // 未生成
                                log.error("====》资方:[{}]，账单日期[{}]，日账单文件未生成", coreOrganInfo.getOrganId(), billDate);
                                throw new RuntimeException("资方日账单文件未生成！");
                            }
                            queryWrapper3.eq("organ_id", coreOrganInfo.getOrganId());
                            ReStatisticsFund reStatisticsFund = reStatisticsFundMapper.selectOne(queryWrapper3);
                            if(reStatisticsFund!=null
                                    && Integer.valueOf(reStatisticsFund.getPayCnt())==0
                                    && Integer.valueOf(reStatisticsFund.getRefundCnt())==0
                                    && Integer.valueOf(reStatisticsFund.getRepayCnt())==0 ){
                                continue;
                            } else {
                                // 未生成
                                log.error("====》资方:[{}]，账单日期[{}]，日账单文件未生成", coreOrganInfo.getOrganId(), billDate);
                                throw new RuntimeException("资方日账单文件未生成！");
                            }
                        }
                    }
                    // 资方月度账单
                    generateStatementFund(coreOrganInfo, startBillDate, endBillDate, billMonth);

                } else if(StringUtils.equals(coreOrganInfo.getType(), "P")){
                    IPage<RePlatBillFileLogRespDto> respDtoIPage = reStatisticsPlatMapper.selectBillFileLogRespDtoList(page,bizContent);
                    for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getDay(cal)) {
                        String billDate = sdf.format(d);
                        boolean isHandler = false;
                        for(RePlatBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
                            if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
                                // 已生成
                                isHandler = true;
                                break;
                            }
                        }
                        if(!isHandler){
                            // 查询对账总流程进度
                            QueryWrapper queryWrapper4 = new QueryWrapper();
                            queryWrapper4.eq("bill_date", billDate);
                            ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper4);
                            if(null==reProcessLog || !(reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
                                // 未生成
                                log.error("====》平台:[{}]，账单日期[{}]，日账单文件未生成", coreOrganInfo.getOrganId(), billDate);
                                throw new RuntimeException("平台日账单文件未生成！");
                            }
                            queryWrapper4.eq("organ_id", coreOrganInfo.getOrganId());
                            ReStatisticsPlat reStatisticsPlat = reStatisticsPlatMapper.selectOne(queryWrapper4);
                            if(reStatisticsPlat!=null){
                                continue;
                            } else {
                                // 未生成
                                log.error("====》平台:[{}]，账单日期[{}]，日账单文件未生成", coreOrganInfo.getOrganId(), billDate);
                                throw new RuntimeException("平台日账单文件未生成！");
                            }
                        }
                    }
                    // 平台月度账单
                    generateStatementPlat(coreOrganInfo, startBillDate, endBillDate, billMonth);
                }
            }
            // 发送邮件通知
            sendMessageNotify(billMonth);
            log.info("====》结束，月度对账单文件生成");

        } catch (Exception e) {
            log.error("月度对账单文件生成，业务处理失败：", e);
            throw new BusinessProcessFailException(ReconBizDealError.RE_MONTH_STATEMENT_GENERATE_FAILD);
        }
    }

    /**
     * 发送消息通知
     * @param billMonth
     */
    private void sendMessageNotify(String billMonth){
        MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
        messageNotifyDto.setEventId("EventId_00016");
        messageNotifyDto.setEventType("2");
        messageNotifyDto.setBillDate(billMonth);
        messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        messageNotifyDto.setReconNode(ReconProcessNodeEnum.ORDER_RECON.getMsg());
        sendMessageNotify.sendMonthExceToMessage(messageNotifyDto);
    }

    /**
     * 平台月度对账单
     * @param coreOrganInfo
     * @param startBillDate
     * @param endBillDate
     * @param billMonth
     */
    private void generateStatementPlat(CoreOrganInfo coreOrganInfo, String startBillDate, String endBillDate, String billMonth) {
        try {
            // 删除历史数据
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("organ_id",coreOrganInfo.getOrganId());
            queryWrapper.eq("bill_date",billMonth);
            reOrganBillFileLogMapper.delete(queryWrapper);
            reStatisticsPlatService.remove(queryWrapper);
            reBillRecordLogService.remove(queryWrapper);

            QueryWrapper wrapper2 = new QueryWrapper();
            wrapper2.ge("bill_date", startBillDate);
            wrapper2.le("bill_date", endBillDate);
            int count = reStatisticsPlatService.count(wrapper2);
            if(count==0){
                return;
            }
            List<List<String>> list = new ArrayList<>();
            List<List<String>> list1 = new ArrayList<>();

            List<ReOrderDtlLog> platList = reOrderDtlLogMapper.findMonthReOrderDtlLogByPalt(startBillDate,endBillDate);
            DateTimeFormatter smf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            //明细
            for(ReOrderDtlLog dtlLog:platList){
                List<String> platLists = new ArrayList<>();
                //拆蛋交易号
//                platLists.add(dtlLog.getOrderId());
                if ("02".equals(dtlLog.getOrderType())) {
                    platLists.add(dtlLog.getRefundOriOrderId());
                } else {
                    platLists.add(dtlLog.getOrderId());
                }
                //商户订单号
                if ("02".equals(dtlLog.getOrderType())) {
                    OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
                    platLists.add(logPay.getOutOrderId() != null ? logPay.getOutOrderId() : "");
                } else if("03".equals(dtlLog.getOrderType())){
                    QueryWrapper wrapper1 = new QueryWrapper();
                    wrapper1.eq("order_id",dtlLog.getPrntOrderId());
                    ReOrderDtlLog reOrderDtlLog = reOrderDtlLogService.getOne(wrapper1);
                    platLists.add(reOrderDtlLog.getOutOrderId() !=null ? reOrderDtlLog.getOutOrderId() : "");
                }else {
                    String outOrderId = dtlLog.getOutOrderId() != null ? dtlLog.getOutOrderId() : "";
                    platLists.add(outOrderId);
                }
                //业务类型
                if("01".equals(dtlLog.getOrderType())){
                    platLists.add("支付");
                }
                if("02".equals(dtlLog.getOrderType())){
                    platLists.add("退款");
                }
                if("03".equals(dtlLog.getOrderType())){
                    platLists.add("还款");
                }
                //支付类型
                if ("01".equals(dtlLog.getOrderType())) {
                    if("00".equals(dtlLog.getPayType())){
                        platLists.add("全款支付");
                    } else {
                        platLists.add("拆4次付");
                    }
                } else {
                    platLists.add("");
                }
                //商品名称
                if ("02".equals(dtlLog.getOrderType())) {
                    OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
                    platLists.add(logPay.getSubject());
                } else {
                    platLists.add(dtlLog.getSubject());
                }
                //交易状态
                if ("01".equals(dtlLog.getOrderType())) {
                    if ("3".equals(dtlLog.getTxnStatus()) || "7".equals(dtlLog.getTxnStatus()) || "6".equals(dtlLog.getTxnStatus())) {
                        platLists.add("成功");
                    } else{
                        platLists.add("失败");
                    }
                } else if ("02".equals(dtlLog.getOrderType())) {
                    if ("3".equals(dtlLog.getTxnStatus())) {
                        platLists.add("成功");
                    } else {
                        platLists.add("退款中");
                    }
                }else if("03".equals(dtlLog.getOrderType())){
                    if ("3".equals(dtlLog.getTxnStatus()) || "7".equals(dtlLog.getTxnStatus()) || "6".equals(dtlLog.getTxnStatus())) {
                        platLists.add("成功");
                    } else{
                        platLists.add("失败");
                    }
                }
                //结算状态
                if ("02".equals(dtlLog.getReconStatus())) {
                    platLists.add("结算成功");
                } else {
                    platLists.add("结算中");
                }
                //创建时间
                platLists.add(smf.format(dtlLog.getTrxPayCreateTime()));
                //完成时间
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                if("02".equals(dtlLog.getReconStatus()) && StringUtils.isNotEmpty(dtlLog.getTrxPayTime())){
                    Date time = sdf.parse(dtlLog.getTrxPayTime());
                    platLists.add(sdf1.format(time));
                } else {
                    platLists.add("");
                }
                //商户号/PID
                platLists.add(dtlLog.getMerchantId()!= null ? dtlLog.getMerchantId() : "");
                //商家主体
                platLists.add(dtlLog.getMerchantName()!= null ? dtlLog.getMerchantName() : "");
                //用户账户
                CustNameResultDto custName = coreCustomerInfMapper.queryCustNameById(dtlLog.getCustomerId());
                if(custName != null){
                    StringBuilder customerName = new StringBuilder(custName.getCustomerName());
                    StringBuilder customerPhone = new StringBuilder(custName.getPhoneNumber());
                    platLists.add(customerName.replace(1,2,"*").toString()+"  "+customerPhone.replace(3,7,"****"));
                } else {
                    platLists.add(" ");
                }
                //订单金额
                String orderSumAmt = dtlLog.getOrderSumAmt() != null ? dtlLog.getOrderSumAmt().toString() : "0.00";
                //首付用户实付金额 /尾款用户实付金额
                String orderPayAmt = dtlLog.getOrderPayAmt() != null ? dtlLog.getOrderPayAmt().toString() : "0.00";
                //拆蛋优惠
                String platMktAmt = dtlLog.getPlatMktAmt() != null ? dtlLog.getPlatMktAmt() : "0.00";
                //商家优惠
                String merchantMktAmt = dtlLog.getMerchantMktAmt() != null ? dtlLog.getMerchantMktAmt() : "0.00";
                //资方垫资金额
                String funderPayAmt = dtlLog.getFunderPayAmt() != null ? dtlLog.getFunderPayAmt().toString() : "0.00";
                //拆蛋服务费
                String platFeeAmt = dtlLog.getPlatFeeAmt() != null ? dtlLog.getPlatFeeAmt().toString() : "0.00";
                //收单手续费
                String acqFeeAmt = dtlLog.getGalleryFeeAmt() != null ? dtlLog.getGalleryFeeAmt().toString() : "0.00";
                //中金通道费
                String galleryActualFeeAmt = dtlLog.getGalleryActualFeeAmt() != null ? dtlLog.getGalleryActualFeeAmt().toString() : "0.00";
                if ("02".equals(dtlLog.getOrderType())) {
                    if (!"0.00".equals(orderSumAmt)) {
                        orderSumAmt = "-" + orderSumAmt;
                    }
                    if (!"0.00".equals(orderPayAmt)) {
                        orderPayAmt = "-" + orderPayAmt;
                    }
                    if (!"0.00".equals(platMktAmt)) {
                        platMktAmt = "-" + platMktAmt;
                    }
                    if (!"0.00".equals(merchantMktAmt)) {
                        merchantMktAmt = "-" + merchantMktAmt;
                    }
                    if (!"0.00".equals(funderPayAmt)) {
                        funderPayAmt = "-" + funderPayAmt;
                    }
                    if (!"0.00".equals(acqFeeAmt)) {
                        acqFeeAmt = "-" + acqFeeAmt;
                    }
                    if (!"0.00".equals(galleryActualFeeAmt)) {
                        galleryActualFeeAmt = "-" + galleryActualFeeAmt;
                    }
                }
                //订单金额
                platLists.add(orderSumAmt);
                //首付用户实付金额
                if("01".equals(dtlLog.getOrderType())){
                    platLists.add(orderPayAmt);
                }else if("02".equals(dtlLog.getOrderType())){
                    //查询退款用户首付金额
                    String onePayAmt =orderLogRefundMapper.getSumRefRepayAmt(dtlLog.getPrntOrderId(),"00");
                    platLists.add(onePayAmt);
                }else if("03".equals(dtlLog.getOrderType())){
                    platLists.add("");
                }
                //尾款用户实付金额
                if("01".equals(dtlLog.getOrderType())){
                    platLists.add("");
                }else if("02".equals(dtlLog.getOrderType())){
                    //查询退款用户已还款金额
                    String refRepayAmt =orderLogRefundMapper.getSumRefRepayAmt(dtlLog.getPrntOrderId(),"01");
                    platLists.add(refRepayAmt);
                }else if("03".equals(dtlLog.getOrderType())){
                    platLists.add(orderPayAmt);
                }
                //拆蛋优惠
                platLists.add(platMktAmt);
                //商家优惠
                platLists.add(merchantMktAmt);
                //券核销金额
                platLists.add("");
                //券名称
                platLists.add("");
                //资方垫资金额
                if("01".equals(dtlLog.getOrderType())){
                    platLists.add(funderPayAmt);
                }else if("02".equals(dtlLog.getOrderType())){
                    platLists.add(funderPayAmt);
                }else if("03".equals(dtlLog.getOrderType())){
                    platLists.add("0.00");
                }
                //拆蛋服务费
                if("01".equals(dtlLog.getOrderType()) && "01".equals(dtlLog.getPayType())){
                    platLists.add(platFeeAmt);
                }else{
                    platLists.add("0.00");
                }
                //收单手续费
                if("01".equals(dtlLog.getOrderType())){
                    platLists.add(acqFeeAmt);
                }else if("02".equals(dtlLog.getOrderType())){
                    platLists.add(acqFeeAmt);
                }else if("03".equals(dtlLog.getOrderType())){
                    platLists.add("0.00");
                }
                //中金通道费
                platLists.add(galleryActualFeeAmt);
                //退款批次号
                if ("02".equals(dtlLog.getOrderType())) {
                    String outOrderId = dtlLog.getPrntOrderId() != null ? dtlLog.getPrntOrderId() : "";
                    platLists.add(outOrderId);
                } else {
                    platLists.add("");
                }
                list.add(platLists);
            }
            File r = agencyStatementPlat(list,coreOrganInfo.getOrganId(),billMonth, startBillDate, endBillDate);
            //汇总
            List<String> platLists = new ArrayList<>();
            // 查询平台汇总统计金额
            ReStatisticsPlat reStatisticsPlat = reStatisticsPlatService.collectFeeAmt(coreOrganInfo.getOrganId(),startBillDate,endBillDate);
            log.info("=========================平台月度对账单，汇总统计金额：{}", JSONUtil.toJsonStr(reStatisticsPlat));
            if(reStatisticsPlat == null){
                throw new BusinessProcessFailException(ReconBizDealError.RE_STATISTIC_PLAT_FAILD);
            }
            platLists.add(reStatisticsPlat.getPlatRecvAmt().toString());//平台收入（元）
            platLists.add(reStatisticsPlat.getPlatOutAmt().toString());//平台支出（元）
            platLists.add(reStatisticsPlat.getFunderPayAmt().toString());//资方垫资金额（元）
            platLists.add(reStatisticsPlat.getOnePayAmt().toString());//首付用户实付金额（元）
            platLists.add(reStatisticsPlat.getRepayPayAmt().toString());//尾款用户实付金额（元）
            platLists.add(reStatisticsPlat.getRefundOrderCnt());//退款订单数（元）
            platLists.add(reStatisticsPlat.getRefundSerialCnt());//退款流水笔数（元）
            platLists.add(reStatisticsPlat.getOneRefundAmt().toString());//首付退款金额（元）
            platLists.add(reStatisticsPlat.getRepayRefundAmt().toString());//尾款退款金额（元）
            platLists.add(reStatisticsPlat.getAcqRefundFee().toString());//收单手续费退款金额（元）
            platLists.add(reStatisticsPlat.getGalleryRefundFee().toString());//中金通道费退款金额（元）
            list1.add(platLists);

            File r1 = agencyStatementPlatCollect(list1,coreOrganInfo.getOrganId(),billMonth,startBillDate,endBillDate);
            List<File> fileList = new ArrayList<>();
            fileList.add(r);
            fileList.add(r1);
            //压缩文件
            String zipFileName = coreOrganInfo.getOrganId()+"_"+billMonth+".zip";
            File zipFileFolder = new File(mchantZipPath);
            if (!zipFileFolder.exists()) {
                zipFileFolder.mkdir();
            }
            File zipFile = new File(mchantZipPath+zipFileName);
            FileOutputStream fos2 = new FileOutputStream(zipFile);
            ZipUtil.toZip(fileList,fos2);

            //上传
            boolean flag = ossService.upload(zipFileName, zipFile);
            if(!flag){
                ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
                reBillRecordLog.setOrganId(coreOrganInfo.getOrganId());
                reBillRecordLog.setBillDate(billMonth);
                reBillRecordLog.setRecorddate(LocalDate.now());
                reBillRecordLog.setBillType("06");
                reBillRecordLog.setFileType("02");
                reBillRecordLog.setBillFileName(zipFileName);
                reBillRecordLog.setStatus("02");
                reBillRecordLogService.save(reBillRecordLog);
                throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_FILE_FAILD);
            }
            ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
            reBillRecordLog.setOrganId(coreOrganInfo.getOrganId());
            reBillRecordLog.setBillDate(billMonth);
            reBillRecordLog.setRecorddate(LocalDate.now());
            reBillRecordLog.setBillType("06");
            reBillRecordLog.setFileType("02");
            reBillRecordLog.setBillFileName(zipFileName);
            reBillRecordLog.setStatus("01");
            reBillRecordLogService.save(reBillRecordLog);

            //插入机构对账单文件表
            insertPlatReOrganBillFileLog(coreOrganInfo, billMonth, zipFileName, reStatisticsPlat);
            log.info("平台月度对账单生成结束!!!!");
        } catch (Exception e) {
            log.error("生成平台月度对账单失败，业务处理失败：", e);
            throw new BusinessProcessFailException(ReconBizDealError.RE_MONTH_PLAT_CSV_FAILD);
        }
    }

    /**
     * 平台机构对账单生成-明细
     * @return
     */
    private File agencyStatementPlat(List<List<String>> exportData,String organId,String billMonth, String startBillDate, String endBillDate){
        String reconDateS = DateUtils.toDateYmdStr(startBillDate) + " 00:00:00";
        String reconDateE = DateUtils.toDateYmdStr(endBillDate) + " 23:59:59";
        // 生成对账单文件
        String fileTempPath = new StringBuffer(mchantZipPath).toString();
        // 创建商户对账单文件生成存放目录
        File fileFolder = new File(fileTempPath);
        if (!fileFolder.exists()) {
            fileFolder.mkdir();
        }
        String fileName = organId + "_" + billMonth + "_业务明细.csv";
        String titleOne = "#拆蛋业务明细查询";
        String titles = "拆蛋交易号,商户订单号,业务类型,支付类型,商品名称,交易状态,结算状态,创建时间,完成时间,商户号/PID,商家主体,用户账户,订单金额（元）,首付用户实付金额（元）,尾款用户实付金额（元）,拆蛋优惠（元）,商家优惠（元）,券核销金额（元）,券名称,资方垫资金额（元）,拆蛋服务费（元）,收单手续费（元）,中金通道费（元）,退款批次号";
        File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务明细列表");

        return tempfile;
    }

    /**
     * 平台月度对账单生成-汇总
     * @param exportData
     * @param organId
     * @param startBillDate
     * @param endBillDate
     * @param billMonth
     * @return
     */
    private File agencyStatementPlatCollect(List<List<String>> exportData, String organId, String billMonth, String startBillDate,String endBillDate){
        String reconDateS = DateUtils.toDateYmdStr(startBillDate) + " 00:00:00";
        String reconDateE = DateUtils.toDateYmdStr(endBillDate) + " 23:59:59";
        // 生成对账单文件
        String fileTempPath = new StringBuffer(mchantZipPath).toString();
        // 创建商户对账单文件生成存放目录
        File fileFolder = new File(fileTempPath);
        if (!fileFolder.exists()) {
            fileFolder.mkdir();
        }
        String fileName = organId + "_" + billMonth + "_业务明细(汇总).csv";
        String titleOne = "#拆蛋业务汇总查询";
        String titles = "平台收入（元）,平台支出（元）,资方垫资金额（元）,首付用户实付金额（元）,尾款用户实付金额（元）,退款订单数,退款流水笔数,首付退款金额（元）,尾款退款金额（元）,收单手续费退款金额（元）,中金通道费退款金额）（元）";
        File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务汇总列表");

        return tempfile;
    }

    @Transactional(rollbackFor = Exception.class)
    private void insertPlatReOrganBillFileLog(CoreOrganInfo coreOrganInfo,String billDate,String zipFileName, ReStatisticsPlat reStatisticsPlat){
        LocalDate reconDay = LocalDate.now();
        DateTimeFormatter dtfs = DateTimeFormatter.ofPattern("yyyyMMdd");
        ReOrganBillFileLog robFLog = new ReOrganBillFileLog();
        robFLog.setBillId(sequence.nextNo());
        robFLog.setOrganId(coreOrganInfo.getOrganId());
        robFLog.setOrganType(coreOrganInfo.getType());
        robFLog.setFileType("02");
        robFLog.setBillDate(billDate);
        robFLog.setGenerateDate(dtfs.format(reconDay));
        robFLog.setBillFileName(zipFileName);
        reOrganBillFileLogMapper.insert(robFLog);

        reStatisticsPlat.setPlatDataId(sequence.nextNo());
        reStatisticsPlat.setOrganId(coreOrganInfo.getOrganId());
        reStatisticsPlat.setBillDate(billDate);
        reStatisticsPlatService.save(reStatisticsPlat);
    }

    /**
     * 资方月度账单
     * @param coreOrganInfo
     * @param startBillDate
     * @param endBillDate
     * @param billMonth
     */
    private void generateStatementFund(CoreOrganInfo coreOrganInfo, String startBillDate, String endBillDate, String billMonth) {
        try{
            // 删除历史数据
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("organ_id",coreOrganInfo.getOrganId());
            queryWrapper.eq("bill_date",billMonth);
            reOrganBillFileLogMapper.delete(queryWrapper);
            reStatisticsFundService.remove(queryWrapper);
            reBillRecordLogService.remove(queryWrapper);

            DateTimeFormatter smf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            QueryWrapper wrapper2 = new QueryWrapper();
            wrapper2.ge("bill_date", startBillDate);
            wrapper2.le("bill_date", endBillDate);
            wrapper2.eq("organ_id",coreOrganInfo.getOrganId());
            int count = reStatisticsFundService.count(wrapper2);
            if(count==0){
                return;
            }
            List<List<String>> list = new ArrayList<>();
            List<List<String>> list1 = new ArrayList<>();
            List<ReOrderDtlLog> funderList = reOrderDtlLogService.findFundReOrderDtlLog(coreOrganInfo.getOrganId(), startBillDate, endBillDate);
            //明细
            for(ReOrderDtlLog dtlLog:funderList){
                List<String> funderLists = new ArrayList<>();
                //拆蛋交易号
                funderLists.add(dtlLog.getOrderId());
                //还款计划编号
                if("03".equals(dtlLog.getOrderType())){
                    funderLists.add(dtlLog.getRepayPlanId());
                } else {
                    funderLists.add("");
                }
                //业务类型
                if("01".equals(dtlLog.getOrderType())){
                    funderLists.add("支付");
                }
                if("02".equals(dtlLog.getOrderType())){
                    funderLists.add("退款");
                }
                if("03".equals(dtlLog.getOrderType())){
                    funderLists.add("还款");
                }
                //商品名称
                if("02".equals(dtlLog.getOrderType())){
                    OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
                    funderLists.add(logPay.getSubject());
                } else {
                    funderLists.add(dtlLog.getSubject());
                }
                //创建时间
                funderLists.add(smf.format(dtlLog.getTrxPayCreateTime()));
                //完成时间
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                if("02".equals(dtlLog.getReconStatus()) && StringUtils.isNotEmpty(dtlLog.getTrxPayTime())){
                    Date time = sdf.parse(dtlLog.getTrxPayTime());
                    funderLists.add(sdf1.format(time));
                } else {
                    funderLists.add("");
                }
                //对方账户
                CustNameResultDto custName = coreCustomerInfMapper.queryCustNameById(dtlLog.getCustomerId());
                if(custName != null){
                    StringBuilder customerName = new StringBuilder(custName.getCustomerName());
                    StringBuilder customerPhone = new StringBuilder(custName.getPhoneNumber());
                    funderLists.add(customerName.replace(1,2,"*").toString()+"  "+customerPhone.replace(3,7,"****"));
                } else {
                    funderLists.add(" ");
                }
                //放款金额
                if("01".equals(dtlLog.getOrderType()) && "01".equals(dtlLog.getPayType())){
                    if(null!=dtlLog.getFunderPayAmt() && dtlLog.getFunderPayAmt().compareTo(BigDecimal.ZERO)==1){
                        funderLists.add("-"+dtlLog.getFunderPayAmt().toString());
                    } else {
                        funderLists.add("0.00");
                    }
                } else {
                    funderLists.add("0.00");
                }
                //还款金额
                if("03".equals(dtlLog.getOrderType())){
                    if(null!=dtlLog.getOrderSumAmt() && dtlLog.getOrderSumAmt().compareTo(BigDecimal.ZERO)==1){
                        funderLists.add(dtlLog.getOrderSumAmt().toString());
                    } else {
                        funderLists.add("0.00");
                    }
                } else {
                    funderLists.add("0.00");
                }
                //商家退款金额
                if("02".equals(dtlLog.getOrderType())){
                    if(null!=dtlLog.getFunderPayAmt() && dtlLog.getFunderPayAmt().compareTo(BigDecimal.ZERO)==1){
                        funderLists.add(dtlLog.getFunderPayAmt().toString());
                    } else {
                        funderLists.add("0.00");
                    }
                } else {
                    funderLists.add("0.00");
                }
                //资方退客户金额
                if("02".equals(dtlLog.getOrderType())){
                    String mchFundSumAmt = reOrderDtlLogMapper.getMchFunderOrderSumAmt(dtlLog.getPrntOrderId());
                    if(new BigDecimal(mchFundSumAmt).compareTo(BigDecimal.ZERO)==1){
                        funderLists.add("-"+mchFundSumAmt);
                    } else {
                        funderLists.add(mchFundSumAmt);
                    }
                } else {
                    funderLists.add("0.00");
                }
                funderLists.add("");
                list.add(funderLists);
            }
            File r = agencyStatementFund(list,coreOrganInfo.getOrganId(),startBillDate,endBillDate,billMonth);
            //汇总
            List<String> funderLists = new ArrayList<>();

            // 查询资方汇总统计金额
            ReStatisticsFund reStatisticsFund = reStatisticsFundService.collectFeeAmt(coreOrganInfo.getOrganId(),startBillDate,endBillDate);
            if(reStatisticsFund == null){
                throw new BusinessProcessFailException(ReconBizDealError.RE_STATISTIC_FUND_FAILD);
            }

            //资方放款总笔数
            QueryWrapper mchQuery = new QueryWrapper();
            mchQuery.eq("funder_id",coreOrganInfo.getOrganId());
            mchQuery.eq("order_type","01");
            mchQuery.ge("bill_date", startBillDate);
            mchQuery.le("bill_date", endBillDate);
            mchQuery.eq("pay_type","01");
            mchQuery.eq("recon_status","02");
            mchQuery.eq("funder_pay_status","6");
            int payCnt = reOrderDtlLogService.count(mchQuery);
            funderLists.add(String.valueOf(payCnt));
            reStatisticsFund.setPayCnt(String.valueOf(payCnt));

            //尾款支付总笔数
            QueryWrapper mchQuery1 = new QueryWrapper();
            mchQuery1.eq("funder_id",coreOrganInfo.getOrganId());
            mchQuery1.eq("order_type","03");
            mchQuery1.ge("bill_date", startBillDate);
            mchQuery1.le("bill_date", endBillDate);
            mchQuery1.eq("recon_status","02");
            mchQuery1.apply("order_id != prnt_order_id","");
            int payCnt1 = reOrderDtlLogService.count(mchQuery1);
            funderLists.add(String.valueOf(payCnt1));
            reStatisticsFund.setRepayCnt(String.valueOf(payCnt1));

            //退款订单总笔数
            QueryWrapper mchQuery2 = new QueryWrapper();
            mchQuery2.eq("funder_id",coreOrganInfo.getOrganId());
            mchQuery2.eq("order_type","02");
            mchQuery2.ge("bill_date", startBillDate);
            mchQuery2.le("bill_date", endBillDate);
            mchQuery2.eq("funder_pay_status","6");
            mchQuery2.eq("pay_type","01");
            mchQuery2.eq("recon_status","02");
            mchQuery2.apply("order_id = prnt_order_id","");
            int refundCnt = reOrderDtlLogService.count(mchQuery2);
            funderLists.add(String.valueOf(refundCnt));
            reStatisticsFund.setRefundCnt(String.valueOf(refundCnt));

            funderLists.add(reStatisticsFund.getFunderPayAmt().toString());//放款金额（元）
            funderLists.add(reStatisticsFund.getRepayAmt().toString());//还款金额（元）
            funderLists.add(reStatisticsFund.getMchRefundAmt().toString());//商家退款金额（元）
            funderLists.add(reStatisticsFund.getRefundCustAmt().toString());//资方退客户金额（元）
            list1.add(funderLists);

            File r1 = agencyStatementFundCollect(list1,coreOrganInfo.getOrganId(),startBillDate,endBillDate,billMonth);
            List<File> fileList = new ArrayList<>();
            fileList.add(r);
            fileList.add(r1);
            //压缩文件
            String zipFileName = coreOrganInfo.getOrganId()+"_"+billMonth+".zip";
            File zipFileFolder = new File(mchantZipPath);
            if (!zipFileFolder.exists()) {
                zipFileFolder.mkdir();
            }
            File zipFile = new File(mchantZipPath+zipFileName);
            FileOutputStream fos2 = new FileOutputStream(zipFile);
            ZipUtil.toZip(fileList,fos2);

            //上传
            DateTimeFormatter smf1 = DateTimeFormatter.ofPattern("yyyyMMdd");
            boolean flag = ossService.upload(zipFileName, zipFile);
            if(! flag){
                ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
                reBillRecordLog.setOrganId(coreOrganInfo.getOrganId());
                reBillRecordLog.setBillDate(billMonth);
                reBillRecordLog.setRecorddate(LocalDate.now());
                reBillRecordLog.setBillType("05");
                reBillRecordLog.setFileType("02");
                reBillRecordLog.setBillFileName(zipFileName);
                reBillRecordLog.setStatus("02");
                reBillRecordLogService.save(reBillRecordLog);
                throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_FILE_FAILD);
            }
            ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
            reBillRecordLog.setOrganId(coreOrganInfo.getOrganId());
            reBillRecordLog.setBillDate(billMonth);
            reBillRecordLog.setRecorddate(LocalDate.now());
            reBillRecordLog.setBillType("05");
            reBillRecordLog.setFileType("02");
            reBillRecordLog.setBillFileName(zipFileName);
            reBillRecordLog.setStatus("01");
            reBillRecordLogService.save(reBillRecordLog);

            //插入机构对账单文件表
            insertFundReOrganBillFileLog(coreOrganInfo, billMonth, zipFileName, reStatisticsFund,startBillDate,endBillDate);
            log.info("资方月度对账单生成结束!!!!");
        } catch (Exception e){
            log.error("生成资方月度对账单失败，业务处理失败：", e);
            throw new BusinessProcessFailException(ReconBizDealError.RE_FUND_CSV_FAILD);
        }
    }

    /**
     * 资方机构对账单生成-汇总
     * @param exportData
     * @param organId
     * @param startBillDate
     * @param endBillDate
     * @param billMonth
     * @return
     */
    private File agencyStatementFundCollect(List<List<String>> exportData, String organId, String startBillDate,String endBillDate,String billMonth){
        String reconDateS = DateUtils.toDateYmdStr(startBillDate) + " 00:00:00";
        String reconDateE = DateUtils.toDateYmdStr(endBillDate) + " 23:59:59";
        // 生成对账单文件
        String fileTempPath = new StringBuffer(mchantZipPath).toString();
        // 创建商户对账单文件生成存放目录
        File fileFolder = new File(fileTempPath);
        if (!fileFolder.exists()) {
            fileFolder.mkdir();
        }
        String fileName = organId + "_" + billMonth + "_业务明细(汇总).csv";
        String titleOne = "#拆蛋业务汇总查询";
        String titles = "资方放款总笔数,尾款支付总笔数,退款订单总笔数,放款金额（元）,还款金额（元）,商家退款金额（元）,资方退客户金额（元）";
        File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务汇总列表");

        return tempfile;
    }

    /**
     * 资方机构对账单生成-明细
     * @param exportData
     * @param organId
     * @param startBillDate
     * @param endBillDate
     * @param billMonth
     * @return
     */
    private File agencyStatementFund(List<List<String>> exportData,String organId,String startBillDate,String endBillDate,String billMonth){
        String reconDateS = DateUtils.toDateYmdStr(startBillDate) + " 00:00:00";
        String reconDateE = DateUtils.toDateYmdStr(endBillDate) + " 23:59:59";
        // 生成对账单文件
        String fileTempPath = new StringBuffer(mchantZipPath).toString();
        // 创建商户对账单文件生成存放目录
        File fileFolder = new File(fileTempPath);
        if (!fileFolder.exists()) {
            fileFolder.mkdir();
        }
        String fileName = organId + "_" + billMonth + "_业务明细.csv";
        String titleOne = "#拆蛋账务明细查询";
        String titles = "拆蛋交易号,还款计划编号,业务类型,商品名称,创建时间,完成时间,对方账户,放款金额（元）,还款金额（元）,商家退款金额（元）,资方退客户金额（元）,备注";
        File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务明细列表");
        return tempfile;
    }

    @Transactional(rollbackFor = Exception.class)
    private void insertFundReOrganBillFileLog(CoreOrganInfo coreOrganInfo,String billDate,String zipFileName, ReStatisticsFund reStatisticsFund, String startBillDate, String endBillDate){
        LocalDate reconDay = LocalDate.now();
        DateTimeFormatter dtfs = DateTimeFormatter.ofPattern("yyyyMMdd");
        ReOrganBillFileLog robFLog = new ReOrganBillFileLog();
        robFLog.setBillId(sequence.nextNo());
        robFLog.setOrganId(coreOrganInfo.getOrganId());
        robFLog.setOrganType(coreOrganInfo.getType());
        robFLog.setFileType("02");
        robFLog.setBillDate(billDate);
        robFLog.setGenerateDate(dtfs.format(reconDay));
        robFLog.setBillFileName(zipFileName);
        reOrganBillFileLogMapper.insert(robFLog);

        BigDecimal funderPayAmt = reStatisticsFund.getFunderPayAmt();
        BigDecimal repayAmt = reStatisticsFund.getRepayAmt();
        BigDecimal mchRefundAmt = reStatisticsFund.getMchRefundAmt();
        BigDecimal refundCustAmt = reStatisticsFund.getRefundCustAmt();
        // 资方总垫资金额 = 资方放款金额+资方退客户金额-商家退款金额-还款金额
        BigDecimal funderPayTotalAmt = funderPayAmt.add(refundCustAmt).subtract(repayAmt).subtract(mchRefundAmt);
        // 记录资方账户统计
        reStatisticsFund.setFundDataId(sequence.nextNo());
        reStatisticsFund.setOrganId(coreOrganInfo.getOrganId());
        reStatisticsFund.setBillDate(billDate);
        reStatisticsFund.setFunderPayAmt(funderPayAmt);
        reStatisticsFund.setRepayAmt(repayAmt);
        reStatisticsFund.setRefundCustAmt(refundCustAmt);
        reStatisticsFund.setMchRefundAmt(mchRefundAmt);
        reStatisticsFund.setFunderPayTotalAmt(funderPayTotalAmt);
        reStatisticsFundService.save(reStatisticsFund);
    }

    /**
     * 商户月度对账单
     * @param coreOrganInfo
     * @param startBillDate
     * @param endBillDate
     * @param billMonth
     * @throws Exception
     */
    private void generateStatementMch(CoreOrganInfo coreOrganInfo, String startBillDate, String endBillDate, String billMonth) throws Exception {
        DateTimeFormatter smf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try{
            // 删除历史数据
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("organ_id",coreOrganInfo.getOrganId());
            queryWrapper.eq("bill_date",billMonth);
            reOrganBillFileLogMapper.delete(queryWrapper);
            reStatisticsCollectMchMapper.delete(queryWrapper);
            reBillRecordLogService.remove(queryWrapper);

            String organId = coreOrganInfo.getOrganId();
            QueryWrapper wrapper2 = new QueryWrapper();
            wrapper2.eq("organ_id", organId);
            wrapper2.ge("bill_date", startBillDate);
            wrapper2.le("bill_date", endBillDate);
            int count = reStatisticsMchService.count(wrapper2);
            if (count == 0) {
                return;
            }
            List<List<String>> list = new ArrayList<>();
            List<List<String>> list1 = new ArrayList<>();
            List<ReOrderDtlLog> mchList = reOrderDtlLogService.findMchReOrderDtlLog(organId,startBillDate,endBillDate);
            //明细
            for (ReOrderDtlLog dtlLog : mchList) {
                List<String> mchLists = new ArrayList<>();
                //拆蛋交易号
                if ("02".equals(dtlLog.getOrderType())) {
                    mchLists.add(dtlLog.getRefundOriOrderId());
                } else {
                    mchLists.add(dtlLog.getOrderId());
                }
                //商户订单号
                if ("02".equals(dtlLog.getOrderType())) {
                    OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
                    mchLists.add(logPay.getOutOrderId() != null ? logPay.getOutOrderId() : "");
                } else {
                    String outOrderId = dtlLog.getOutOrderId() != null ? dtlLog.getOutOrderId() : "";
                    mchLists.add(outOrderId);
                }
                //业务类型
                if ("01".equals(dtlLog.getOrderType())) {
                    mchLists.add("支付");
                } else if ("02".equals(dtlLog.getOrderType())) {
                    mchLists.add("退款");
                }
                // 支付类型
                if ("01".equals(dtlLog.getOrderType())) {
                    if("00".equals(dtlLog.getPayType())){
                        mchLists.add("全款支付");
                    } else {
                        mchLists.add("拆4次付");
                    }
                } else {
                    mchLists.add("");
                }
                //商品名称
                if ("02".equals(dtlLog.getOrderType())) {
                    OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
                    mchLists.add(logPay.getSubject());
                } else {
                    mchLists.add(dtlLog.getSubject());
                }
                //交易状态
                if ("01".equals(dtlLog.getOrderType())) {
                    if ("3".equals(dtlLog.getTxnStatus()) || "7".equals(dtlLog.getTxnStatus()) || "6".equals(dtlLog.getTxnStatus())) {
                        mchLists.add("成功");
                    }
                } else if ("02".equals(dtlLog.getOrderType())) {
                    if ("3".equals(dtlLog.getTxnStatus())) {
                        mchLists.add("成功");
                    } else {
                        mchLists.add("退款中");
                    }
                }
                //结算状态
                if ("02".equals(dtlLog.getReconStatus())) {
                    mchLists.add("结算成功");
                } else {
                    mchLists.add("结算中");
                }
                //创建时间
                mchLists.add(smf.format(dtlLog.getTrxPayCreateTime()));
                //完成时间
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                if("02".equals(dtlLog.getReconStatus()) && StringUtils.isNotEmpty(dtlLog.getTrxPayTime())){
                    Date time = sdf.parse(dtlLog.getTrxPayTime());
                    mchLists.add(sdf1.format(time));
                } else {
                    mchLists.add("");
                }
                //门店
                mchLists.add(dtlLog.getStoreId());
                mchLists.add(dtlLog.getStoreName());
                //操作员
                if(StringUtils.isNotEmpty(dtlLog.getOperatorName())){
                    mchLists.add(dtlLog.getOperatorName());
                } else {
                    mchLists.add("");
                }
                //对方账户
                CustNameResultDto custName = coreCustomerInfMapper.queryCustNameById(dtlLog.getCustomerId());
                if (custName != null) {
                    StringBuilder customerName = new StringBuilder(custName.getCustomerName());
                    StringBuilder customerPhone = new StringBuilder(custName.getPhoneNumber());
                    mchLists.add(customerName.replace(1, 2, "*").toString() + "  " + customerPhone.replace(3, 7, "****"));
                } else {
                    mchLists.add("");
                }
                //订单金额
                String orderSumAmt = dtlLog.getOrderSumAmt() != null ? dtlLog.getOrderSumAmt().toString() : "0.00";
                // 商家实收：订单应付金额-平台服务费+资方放款金额-收单手续费
                String merchantAmt = "";
                if ("01".equals(dtlLog.getOrderType()) || "02".equals(dtlLog.getOrderType())) {
                    // 商家实收 = 订单金额-商家优惠
                    BigDecimal merchantMktAmt = dtlLog.getMerchantMktAmt()==null?BigDecimal.ZERO:new BigDecimal(dtlLog.getMerchantMktAmt());
                    merchantAmt = String.valueOf(dtlLog.getOrderSumAmt().subtract(merchantMktAmt));
                }
                //收单手续费
                String galleryFeeAmt = dtlLog.getGalleryFeeAmt() != null ? dtlLog.getGalleryFeeAmt().toString() : "0.00";
                //平台服务费-退款默认0
                String platFeeAmt = dtlLog.getPlatFeeAmt() != null ? dtlLog.getPlatFeeAmt().toString() : "0.00";
                if ("02".equals(dtlLog.getOrderType())) {
                    if (!"0.00".equals(orderSumAmt)) {
                        orderSumAmt = "-" + orderSumAmt;
                    }
                    if (!"0.00".equals(merchantAmt)) {
                        merchantAmt = "-" + merchantAmt;
                    }
                    if (!"0.00".equals(galleryFeeAmt)) {
                        galleryFeeAmt = "-" + galleryFeeAmt;
                    }
                    platFeeAmt = "0.00";
                }
                //订单金额
                mchLists.add(orderSumAmt);
                //商家实收
                mchLists.add(merchantAmt);
                //拆蛋优惠
                BigDecimal orderSumAjustAmt = dtlLog.getOrderSumAjustAmt() != null ? dtlLog.getOrderSumAjustAmt() : new BigDecimal("0.00");
                String orderSumAjustAmt1 = orderSumAjustAmt.toString();
                if ("02".equals(dtlLog.getOrderType())) {
                    if (!"0.00".equals(orderSumAjustAmt1)) {
                        orderSumAjustAmt1 = "-" + orderSumAjustAmt1;
                    }
                }
                mchLists.add(orderSumAjustAmt1);
                mchLists.add("");
                mchLists.add("");
                mchLists.add("");
                if ("02".equals(dtlLog.getOrderType())) {
                    String outOrderId = dtlLog.getPrntOrderId() != null ? dtlLog.getPrntOrderId() : "";
                    mchLists.add(outOrderId);
                } else {
                    mchLists.add("");
                }
                mchLists.add(platFeeAmt);
                mchLists.add(galleryFeeAmt);
                mchLists.add("");
                list.add(mchLists);
            }
            // 生成文件
            File r = agencyStatementMch(list, organId, startBillDate, endBillDate, billMonth);
            //汇总
            List<ReOrderDtlLog> storeIds = reOrderDtlLogMapper.getStoreIdDtls(startBillDate, endBillDate, organId);
            BigDecimal allorderAmt = new BigDecimal("0.00");
            BigDecimal allReFundAmt = new BigDecimal("0.00");
            BigDecimal allpaidIn = new BigDecimal("0.00");
            BigDecimal allmktAmt = new BigDecimal("0.00");
            BigDecimal allplatMktAmt = new BigDecimal("0.00");
            BigDecimal allplatFeeAmt = new BigDecimal("0.00");
            int payCnt = 0;
            int refundCnt = 0;
            BigDecimal allPayCnt = new BigDecimal("0");
            BigDecimal allReFundCnt = new BigDecimal("0");
            // 统计各门店交易数据
            for (ReOrderDtlLog store : storeIds) {
                List<String> mchLists = new ArrayList<>();
                ReStatisticsMch rsMch = reStatisticsMchService.collectFeeAmt(store.getStoreId(), startBillDate, endBillDate);
                log.info("当前账务汇总商户号为：" + rsMch.getOrganId());
                //门店编号
                mchLists.add(store.getStoreId());
                //门店名称
                mchLists.add(store.getStoreName() != null ? store.getStoreName() : "");

                //交易订单总笔数
                QueryWrapper mchQuery = new QueryWrapper();
                mchQuery.eq("store_id", store.getStoreId());
                mchQuery.eq("order_type", "01");
                mchQuery.ge("bill_date", startBillDate);
                mchQuery.le("bill_date", endBillDate);
                mchQuery.eq("recon_status", "02");
                payCnt = reOrderDtlLogService.count(mchQuery);
                mchLists.add(String.valueOf(payCnt));
                //退款订单总笔数
                QueryWrapper mchQuery1 = new QueryWrapper();
                mchQuery1.eq("store_id", store.getStoreId());
                mchQuery1.eq("order_type", "02");
                mchQuery1.ge("bill_date", startBillDate);
                mchQuery1.le("bill_date", endBillDate);
                mchQuery1.eq("recon_status", "02");
                mchQuery1.apply("order_id = prnt_order_id", "");
                refundCnt = reOrderDtlLogService.count(mchQuery1);
                mchLists.add(String.valueOf(refundCnt));
                //订单金额（元）
                BigDecimal orderAmt = rsMch.getPayOrderSumAmt().subtract(rsMch.getRefOrderSumAmt());
                mchLists.add(orderAmt.toString());
                //退款金额（元）
                BigDecimal refundAmt = rsMch.getRefOrderSumAmt();
                mchLists.add(refundAmt.toString());
                //商家实收（元）
                BigDecimal paidIn = rsMch.getPayActualAmt().subtract(rsMch.getRefActualAmt());
                mchLists.add(paidIn.toString());
                //商家优惠（元）
                BigDecimal mktAmt = rsMch.getPayMchMktAmt().subtract(rsMch.getRefMchMktAmt());
                mchLists.add(mktAmt.toString());
                //拆蛋服务费（元）
                BigDecimal platMktAmt = rsMch.getPayPlatFeeAmt().subtract(rsMch.getRefPlatFeeAmt());
                mchLists.add(platMktAmt.toString());
                //收单手续费（元）
                BigDecimal platFeeAmt = rsMch.getPayGalleryFeeAmt().subtract(rsMch.getRefGalleryFeeAmt());
                mchLists.add(platFeeAmt.toString());
                allorderAmt = allorderAmt.add(orderAmt);
                allpaidIn = allpaidIn.add(paidIn);
                allmktAmt = allmktAmt.add(mktAmt);
                allplatMktAmt = allplatMktAmt.add(platMktAmt);
                allplatFeeAmt = allplatFeeAmt.add(platFeeAmt);
                allReFundAmt = allReFundAmt.add(refundAmt);
                allPayCnt = allPayCnt.add(new BigDecimal(payCnt));
                allReFundCnt = allReFundCnt.add(new BigDecimal(refundCnt));
                list1.add(mchLists);
            }
            List<String> mchLists = new ArrayList<>();
            mchLists.add("合计");
            mchLists.add("");
            mchLists.add(allPayCnt.toString());
            mchLists.add(allReFundCnt.toString());
            mchLists.add(allorderAmt.toString());
            mchLists.add(allReFundAmt.toString());
            mchLists.add(allpaidIn.toString());
            mchLists.add(allmktAmt.toString());
            mchLists.add(allplatMktAmt.toString());
            mchLists.add(allplatFeeAmt.toString());
            list1.add(mchLists);
            // 生成文件
            File r1 = agencyStatementMchCollect(list1, organId, startBillDate, endBillDate, billMonth);

            List<File> fileList = new ArrayList<>();
            fileList.add(r);
            fileList.add(r1);
            //压缩文件
            String zipFileName = organId + "_" + billMonth + ".zip";
            File zipFileFolder = new File(mchantZipPath);
            if (!zipFileFolder.exists()) {
                zipFileFolder.mkdir();
            }
            File zipFile = new File(mchantZipPath + zipFileName);
            FileOutputStream fos2 = new FileOutputStream(zipFile);
            ZipUtil.toZip(fileList, fos2);

            //上传
            boolean flag = ossService.upload(zipFileName, zipFile);
            if (!flag) {
                ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
                reBillRecordLog.setOrganId(organId);
                reBillRecordLog.setBillDate(billMonth);
                reBillRecordLog.setRecorddate(LocalDate.now());
                reBillRecordLog.setBillType("04");
                reBillRecordLog.setFileType("02");
                reBillRecordLog.setBillFileName(zipFileName);
                reBillRecordLog.setStatus("02");
                reBillRecordLogService.save(reBillRecordLog);
                throw new RuntimeException("机构对账单上传文件服务器失败。");
            }
            ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
            reBillRecordLog.setOrganId(organId);
            reBillRecordLog.setBillDate(billMonth);
            reBillRecordLog.setRecorddate(LocalDate.now());
            reBillRecordLog.setBillType("04");
            reBillRecordLog.setFileType("02");
            reBillRecordLog.setBillFileName(zipFileName);
            reBillRecordLog.setStatus("01");

            reBillRecordLogService.save(reBillRecordLog);
            //插入机构对账单文件表
            insertMchReOrganBillFileLog(coreOrganInfo, billMonth, startBillDate, endBillDate, zipFileName);
        }catch (Exception e){
            log.error("生成商户对账单失败，业务处理失败：", e);
            throw new BusinessProcessFailException(ReconBizDealError.RE_MCH_CSV_FAILD);
        }
        log.info("商户对账单生成结束！！！！");
    }

    @Transactional(rollbackFor = Exception.class)
    private void insertMchReOrganBillFileLog(CoreOrganInfo orderDtlLog,String billMonth, String startBillDate, String endBillDate,String zipFileName){
        // 机构对账单文件
        LocalDate reconDay = LocalDate.now();
        DateTimeFormatter dtfs = DateTimeFormatter.ofPattern("yyyyMMdd");
        ReOrganBillFileLog robFLog = new ReOrganBillFileLog();
        robFLog.setBillId(sequence.nextNo());
        robFLog.setOrganId(orderDtlLog.getOrganId());
        robFLog.setOrganType(orderDtlLog.getType());
        robFLog.setFileType("02");
        robFLog.setBillDate(billMonth);
        robFLog.setGenerateDate(dtfs.format(reconDay));
        robFLog.setBillFileName(zipFileName);

        // 商户机构对账汇总统计
        ReStatisticsCollectMch collectMch = new ReStatisticsCollectMch();
        collectMch.setCollectDataId(sequence.nextNo());
        collectMch.setOrganId(orderDtlLog.getOrganId());
        collectMch.setBillDate(billMonth);
        QueryWrapper mchQuery = new QueryWrapper();
        mchQuery.eq("merchant_id",orderDtlLog.getOrganId());
        mchQuery.eq("order_type","01");
        mchQuery.ge("bill_date", startBillDate);
        mchQuery.le("bill_date", endBillDate);
        mchQuery.eq("recon_status", "02");
        int billPayCnt = reOrderDtlLogService.count(mchQuery);
        collectMch.setPayCnt(String.valueOf(billPayCnt));

        QueryWrapper mchQuery1 = new QueryWrapper();
        mchQuery1.eq("merchant_id",orderDtlLog.getOrganId());
        mchQuery1.eq("order_type","02");
        mchQuery1.ge("bill_date", startBillDate);
        mchQuery1.le("bill_date", endBillDate);
        mchQuery1.eq("recon_status", "02");
        mchQuery1.apply("order_id = prnt_order_id","");
        int billRefundCnt = reOrderDtlLogService.count(mchQuery1);
        collectMch.setRefundCnt(String.valueOf(billRefundCnt));

        QueryWrapper mchQuery2 = new QueryWrapper();
        mchQuery2.eq("organ_id",orderDtlLog.getOrganId());
        mchQuery2.ge("bill_date", startBillDate);
        mchQuery2.le("bill_date", endBillDate);
        List<ReStatisticsMch> mch = reStatisticsMchService.list(mchQuery2);
        BigDecimal payAmt = new BigDecimal(0);
        BigDecimal refundAmt = new BigDecimal(0);
        BigDecimal preRefundAmt = new BigDecimal(0);
        BigDecimal settleAmt = new BigDecimal(0);
        BigDecimal actualAmt = new BigDecimal(0);
        BigDecimal actualNetAmt = new BigDecimal(0);
        for(ReStatisticsMch reStatisticsMch : mch){
            payAmt = payAmt.add(reStatisticsMch.getPayOrderSumAmt());
            preRefundAmt = preRefundAmt.add(reStatisticsMch.getPayRefundPreAmt());
            refundAmt = refundAmt.add(reStatisticsMch.getRefOrderSumAmt());
//            settleAmt = settleAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getPayRefundPreAmt()));
            actualAmt = actualAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getRefActualAmt()));

            BigDecimal platFeeAmt = reStatisticsMch.getPayPlatFeeAmt().subtract(reStatisticsMch.getRefPlatFeeAmt());
            BigDecimal galleryFeeAmt = reStatisticsMch.getPayGalleryFeeAmt().subtract(reStatisticsMch.getRefGalleryFeeAmt());
            actualNetAmt = actualNetAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getRefActualAmt()).subtract(platFeeAmt).subtract(galleryFeeAmt));
            // 结算金额=商家实收净额-退款备付金
            settleAmt = settleAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getRefActualAmt()).subtract(platFeeAmt).subtract(galleryFeeAmt).subtract(reStatisticsMch.getPayRefundPreAmt()));
        }
        collectMch.setPayAmt(payAmt);
        collectMch.setRefundAmt(refundAmt);
        // 商家实收总金额（账务统计->商家支付实收金额和-退商家实收金额和）
        collectMch.setActualAmt(actualAmt);
        collectMch.setSettleAmt(settleAmt);
        collectMch.setActualNetAmt(actualNetAmt);
        reStatisticsCollectMchMapper.insert(collectMch);
        reOrganBillFileLogMapper.insert(robFLog);
    }

    /**
     * 商户机构对账单生成-明细
     * @return
     */
    private File agencyStatementMch(List<List<String>> exportData,String organId,String startBillDate,String endBillDate, String billMonth){
        String reconDateS = DateUtils.toDateYmdStr(startBillDate) + " 00:00:00";
        String reconDateE = DateUtils.toDateYmdStr(endBillDate) + " 23:59:59";
        // 生成对账单文件
        String fileTempPath = new StringBuffer(mchantZipPath).toString();
        // 创建商户对账单文件生成存放目录
        File fileFolder = new File(fileTempPath);
        if (!fileFolder.exists()) {
            fileFolder.mkdir();
        }
        String fileName = organId + "_" + billMonth + "_业务明细.csv";
        String titleOne = "#拆蛋账务明细查询";
        String titles = "拆蛋交易号,商户订单号,业务类型,支付类型,商品名称,交易状态,结算状态,创建时间,完成时间,门店编号,门店名称,操作员,对方账户,订单金额（元）,商家实收（元）,拆蛋优惠（元）,商家优惠（元）,券核销金额（元）,券名称,退款批次号/请求号,拆蛋服务费（元）,收单手续费（元）,备注";
        File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务明细列表");
        return tempfile;
    }

    /**
     * 商户机构对账单生成-汇总
     * @return
     */
    private File agencyStatementMchCollect(List<List<String>> exportData,String organId,String startBillDate,String endBillDate, String billMonth){
        String reconDateS = DateUtils.toDateYmdStr(startBillDate) + " 00:00:00";
        String reconDateE = DateUtils.toDateYmdStr(endBillDate) + " 23:59:59";
        // 生成对账单文件
        String fileTempPath = new StringBuffer(mchantZipPath).toString();
        // 创建商户对账单文件生成存放目录
        File fileFolder = new File(fileTempPath);
        if (!fileFolder.exists()) {
            fileFolder.mkdir();
        }
        String fileName = organId + "_" + billMonth + "_业务明细(汇总).csv";
        String titleOne = "#拆蛋业务汇总查询";
        String titles = "门店编号,门店名称,交易订单总笔数,退款订单总笔数,订单金额（元）,退款金额（元）,商家实收（元）,商家优惠（元）,拆蛋服务费（元）,收单手续费（元）";
        File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务汇总列表");
        return tempfile;
    }
}
