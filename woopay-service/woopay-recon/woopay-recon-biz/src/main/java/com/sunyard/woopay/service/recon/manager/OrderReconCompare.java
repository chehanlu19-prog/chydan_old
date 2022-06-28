package com.sunyard.woopay.service.recon.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.data.po.ReOrderPlatDataPo;
import com.sunyard.woopay.data.po.ReOrderPlatSubPo;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.dto.OrderReconDto;
import com.sunyard.woopay.service.recon.dto.OrderReconErrDtl;
import com.sunyard.woopay.service.recon.dto.OrderReconErrDto;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.baomidou.mybatisplus.core.toolkit.StringPool.NULL;

/**
 * @author daoq.c
 * @description 执行订单对账
 * @createTime 2022/03/07 10:10
 */
@Slf4j
@Service
public class OrderReconCompare {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private ReProcessLogService reProcessLogService;

    @Autowired
    private ReProcessDtlLogService reProcessDtlLogService;

    @Autowired
    private ReOrderDtlLogService reOrderDtlLogService;

    @Autowired
    private ReOrderPlatDataService reOrderPlatDataService;

    @Autowired
    private ReGalleryPlatDataService reGalleryPlatDataService;

    @Autowired
    private OrderLogPayMapper orderLogPayMapper;

    @Autowired
    private OrderLogRefundMapper orderLogRefundMapper;

    @Autowired
    private SendMessageNotify sendMessageNotify;

    /**
     * 执行对账
     * @param reProcessDtlLog
     */
    public void executeRecon(ReProcessLog reProcessLog, ReProcessDtlLog reProcessDtlLog) throws Exception{
        try {
            log.info("《========================订单对账开始，ProcessId：{}",reProcessDtlLog.getProcessId());
            String retryNum = (Integer.parseInt(reProcessDtlLog.getRetryNum()) + 1) + "";
            reProcessDtlLog.setRetryNum(retryNum);
            reProcessDtlLog.setStatus(ReconProcessStatusEnum.EXECING.getCode());
            reProcessDtlLogService.updateById(reProcessDtlLog);

            // 查询当前订单对账进度编号，是否存在有历史数据，若存在先进行删除
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("process_id",reProcessDtlLog.getProcessId());
            int reOrderDtlCount = reOrderDtlLogService.count(queryWrapper);
            if(reOrderDtlCount > 0){
                log.info("清除订单对账历史冗余数据");
                reOrderDtlLogService.remove(queryWrapper);
            }
            String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

            // 同步下一日对比标识内容状态
            syncNextDayStatus(billDate);

            // 统计平台订单数据源总记录数
            int orderPlatCount = reOrderPlatDataService.count(reProcessDtlLog.getProcessId(),billDate, "1");
            log.info("统计平台订单数据源，总记录数：{} 条", orderPlatCount);

            // 批量处理业务
            for(int i=0; i<orderPlatCount; i+=500){
                // 订单对账结果明细
                List<ReOrderDtlLog> reOrderDtlLogList = new ArrayList<>();
                // 分页获取平台订单数据源
                List<ReOrderPlatDataPo> orderPlatDataPoList = reOrderPlatDataService.page(500, i, reProcessDtlLog.getProcessId(),billDate, "1");

                // 根据订单类型，执行具体对账业务逻辑块
                for(ReOrderPlatDataPo orderPlatDataPo : orderPlatDataPoList){
                    List<ReOrderDtlLog> reOrderDtlLogs = new ArrayList<>();
                    switch (ReconOrderTypeEnum.get(orderPlatDataPo.getOrderType())) {
                        case PAY:
                            // 支付
                            reOrderDtlLogs = executePayRecon(reProcessDtlLog, orderPlatDataPo);
                            break;
                        case REPAY:
                            // 还款
                            reOrderDtlLogs = executeRepayRecon(reProcessDtlLog, orderPlatDataPo);
                            break;
                        case REFUND:
                            // 退款
                            reOrderDtlLogs = executeRefundRecon(reProcessDtlLog, orderPlatDataPo);
                            break;
                        default:
                            // 该订单类型不支持
                            throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_TYPE_ERROR);
                    }
                    // 存放到订单对账结果明细
                    for(ReOrderDtlLog reOrderDtlLog : reOrderDtlLogs){
                        reOrderDtlLogList.add(reOrderDtlLog);
                    }
                }
                // 批量新增订单对账结果明细
                reOrderDtlLogService.saveBatch(reOrderDtlLogList);
            }

            // 汇总订单对账是否完成
            QueryWrapper queryWrapper1 = new QueryWrapper();
            queryWrapper1.eq("process_id",reProcessDtlLog.getProcessId());
            queryWrapper1.eq("recon_status",ReconStatusEnum.FAILD.getCode());
            int errCount = reOrderDtlLogService.count(queryWrapper1);
            if(errCount > 0){
                reProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_ERROR.getCode());
                reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXEC_ERROR.getCode());
                // 差错邮件通知
                sendMessageNotify(reProcessLog);
            } else {
                reProcessDtlLog.setErrorMsg(NULL);
                reProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
                reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
            }

            // 更新订单对账进度状态
            reProcessDtlLogService.updateById(reProcessDtlLog);
            reProcessLogService.updateById(reProcessLog);
            log.info("《========================订单对账结束，ProcessId：{}",reProcessDtlLog.getProcessId());

        } catch (Exception e) {
            log.error("订单对账比对程序，业务处理失败：", e);
            // 对账失败
            reProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_FAILD.getCode());
            reProcessDtlLog.setErrorMsg(ReconBizDealError.RE_ORDER_RECON_FAILD.getMsg());
            reProcessDtlLogService.updateById(reProcessDtlLog);
            throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_FAILD);
        }
    }

    /**
     * 同步下一日对比标识内容状态
     */
    public void syncNextDayStatus(String billDate){
        QueryWrapper syncQuery = new QueryWrapper();
        syncQuery.eq("next_recon_flag","1");
        List<ReOrderPlatData> list = reOrderPlatDataService.list(syncQuery);
        for(ReOrderPlatData orderPlatData:list){
            if(StringUtils.equals(orderPlatData.getOrderType(),"02")){
                // 同步退款订单数据
                OrderLogRefund orderLogRefund = orderLogRefundMapper.getSyncStatus(orderPlatData.getOrderId());
                if(StringUtils.isNotEmpty(orderLogRefund.getRefundTime()) && StringUtils.equals(orderLogRefund.getRefundTime().substring(0,8), billDate)){
                    // 退款完成时间不为空，并且跟账单日期（退款创建时间）是同一天，说明"退款成功"
                    orderPlatData.setTxnStatus(orderLogRefund.getRefundStatus());
                }
                orderPlatData.setSplitStatus(orderLogRefund.getSplitStatus());
            } else {
                // 同步支付、还款订单数据
                OrderLogPay orderPay = orderLogPayMapper.getSyncStatus(orderPlatData.getOrderId());
                orderPlatData.setFunderPayStatus(orderPay.getFunderPayStatus());
                orderPlatData.setSplitStatus(orderPay.getSplitStatus());
            }
            reOrderPlatDataService.updateById(orderPlatData);
        }
    }

    /**
     * 执行对账（支付）
     * @param reProcessDtlLog
     * @param orderPlatDataPo
     * @return
     */
    public List<ReOrderDtlLog> executePayRecon(ReProcessDtlLog reProcessDtlLog, ReOrderPlatDataPo orderPlatDataPo){

        // 订单对账结果明细
        List<ReOrderDtlLog> reOrderDtlLogs = new ArrayList<>();
        List<OrderReconErrDto> orderReconErrList = new ArrayList<OrderReconErrDto>();
        ReOrderDtlLog reOrderDtlLog = new ReOrderDtlLog();
        BeanUtils.copyProperties(orderPlatDataPo, reOrderDtlLog);
        reOrderDtlLog.setOrderDtlId(sequence.nextNo());
        reOrderDtlLog.setReconDate(reProcessDtlLog.getReconDate());

        // 判断是否存在结算中的标识
        boolean settleFlag = false;
        // 通道实收手续费
        BigDecimal galleryActualFeeAmt = BigDecimal.ZERO;
        String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));

        // 拆分费项：实际支付金额、平台手续费、通道手续费、退款备付金、资方垫资金额、营销金额（商家优惠和平台优惠）
        List<OrderReconDto> orderReconDtoList = splitPayFee(orderPlatDataPo);
        for(OrderReconDto orderReconDto : orderReconDtoList){
            OrderReconErrDto orderReconErrDto = null;
            if(orderReconDto.getTxnAmt().compareTo(BigDecimal.ZERO) == 0){
                // 费项金额为0，表示未产生交易，不处理
                continue;
            }
            // 查询平台通道订单数据
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("order_id", orderReconDto.getOrderId());
            queryWrapper.eq("order_type", orderReconDto.getTxnType());
            queryWrapper.in("product_type", "00","80");
            if(!StringUtils.equals(orderReconDto.getFeeType(),"99")){
                // 费项不为99的表示分账交易，查询需加上分账类型
                queryWrapper.eq("split_type", orderReconDto.getFeeType());
            }
            // 费项为营销金额时，分别对商家优惠和平台优惠进行比对
            if(orderReconDto.getFeeType().equals("03")){
				BigDecimal merchantMktAmt = BigDecimal.ZERO;
				BigDecimal platMktAmt = BigDecimal.ZERO;
                // 解析营销数据（订单调整数据）
                List<OrderLogAdjust> orderLogAdjustList = JSONUtil.toList(JSONUtil.toJsonStr(orderPlatDataPo.getOrderPayAjustData()), OrderLogAdjust.class);
                for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
					QueryWrapper wrapper = new QueryWrapper();
					wrapper.eq("order_id", orderReconDto.getOrderId());
					wrapper.eq("order_type", orderReconDto.getTxnType());
					wrapper.in("product_type", "00","80");
					wrapper.eq("split_type", orderReconDto.getFeeType());
					wrapper.eq("recon_status", "02");
					wrapper.eq("adjust_id", orderLogAdjust.getAdjustId());
                    ReGalleryPlatData galleryPlatData = reGalleryPlatDataService.getOne(queryWrapper);
                    if(galleryPlatData==null){
                        String feeType = orderReconDto.getFeeType();
                        orderReconErrDto = handlerErr(feeType, true, null);
                    } else {
                        orderReconDto.setTxnAmt(orderLogAdjust.getAdjustAmt());
                        orderReconDto.setTxnStatus(orderLogAdjust.getAdjustAcctStatus());
                        // 比对金额、状态
                        orderReconErrDto = compare(orderReconDto, galleryPlatData);
                        if(galleryPlatData.getPyerSrcTp().equals("M")){
                            // 商户优惠
							merchantMktAmt = merchantMktAmt.add(orderLogAdjust.getAdjustAmt());
                            reOrderDtlLog.setMerchantMktStatus(orderLogAdjust.getAdjustAcctStatus());
                        } else {
                            // 平台优惠
							platMktAmt = platMktAmt.add(orderLogAdjust.getAdjustAmt());
                            reOrderDtlLog.setPlatMktStatus(orderLogAdjust.getAdjustAcctStatus());
                        }
                    }
					reOrderDtlLog.setMerchantMktAmt(String.valueOf(merchantMktAmt));
					reOrderDtlLog.setPlatMktAmt(String.valueOf(platMktAmt));

                }
            } else {
              /*  if(!StringUtils.equals(orderReconDto.getFeeType(),"01")){
                    // 费项为商户退款备付金，通道对账不进行比对，其对账状态为默认值
                    queryWrapper.eq("recon_status", "02");
                }*/
				// 费项为商户退款备付金，通道对账不进行比对，其对账状态为默认值
				queryWrapper.eq("recon_status", "02");
                List<ReGalleryPlatData> galleryPlatDataList = reGalleryPlatDataService.list(queryWrapper);
                if(galleryPlatDataList.isEmpty()){
                    if(StringUtils.equals(orderReconDto.getFeeType(), "02") ||
                            StringUtils.equals(orderReconDto.getFeeType(), "03")){
                        // 结算中
                        settleFlag = true;
                        reOrderDtlLog.setReconStatus(ReconStatusEnum.SETTLE.getCode());
                        // 更新平台订单数据，下一日比对标识“是”，放到下一日进行比对
                        ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
                        BeanUtils.copyProperties(orderPlatDataPo, reOrderPlatData);
                        reOrderPlatData.setNextReconFlag("1");
                        reOrderPlatDataService.updateById(reOrderPlatData);
                    }
                    String feeType = orderReconDto.getFeeType();
                    orderReconErrDto = handlerErr(feeType, true, null);
                } else {
                    if(galleryPlatDataList.size()>1){
                        // 产生多笔，说明交易有异常
                        String feeType = orderReconDto.getFeeType();
                        orderReconErrDto = handlerErr(feeType, false, galleryPlatDataList);
                    } else {
                        // 比对金额、状态
                        orderReconErrDto = compare(orderReconDto, galleryPlatDataList.get(0));
                        // 通道手续费
                        if(StringUtils.equals(orderReconDto.getFeeType(),"99")){
                            galleryActualFeeAmt = galleryPlatDataList.get(0).getGalleryActualFeeAmt();
                        }
                    }
                }
            }
            if(null != orderReconErrDto){
                orderReconErrList.add(orderReconErrDto);
            }
        }
        if(orderReconErrList.isEmpty()){
            reOrderDtlLog.setHandlerStatus("04");
            reOrderDtlLog.setReconStatus(ReconStatusEnum.SUCCESS.getCode());
            // 更新平台订单数据
            ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
            BeanUtils.copyProperties(orderPlatDataPo, reOrderPlatData);
            reOrderPlatData.setNextReconFlag("2");
            reOrderPlatDataService.updateById(reOrderPlatData);

        } else {
            if(settleFlag){
                // 结算中
                reOrderDtlLog.setHandlerStatus("04");
                reOrderDtlLog.setReconStatus(ReconStatusEnum.SETTLE.getCode());
            } else {
                reOrderDtlLog.setHandlerStatus("00");
                reOrderDtlLog.setReconStatus(ReconStatusEnum.FAILD.getCode());
            }
        }
        reOrderDtlLog.setGalleryActualFeeAmt(galleryActualFeeAmt);
        reOrderDtlLog.setErrDetails(JSONUtil.toJsonStr(orderReconErrList));
        if(!StringUtils.equals(billDate, orderPlatDataPo.getBillDate())){
            reOrderDtlLog.setBillDate(billDate);
            reOrderDtlLog.setProcessId(reProcessDtlLog.getProcessId());
            if(StringUtils.equals(reOrderDtlLog.getReconStatus(), ReconStatusEnum.SUCCESS.getCode())){
                // 跨日交易，对账对平，更改结果明细月度账单标识
                QueryWrapper queryWrapper = new QueryWrapper();
                queryWrapper.eq("order_id", reOrderDtlLog.getOrderId());
                queryWrapper.eq("is_month_flag", "0");
                ReOrderDtlLog oldReOrderDtlLog = reOrderDtlLogService.getOne(queryWrapper);
                if(oldReOrderDtlLog != null){
                    oldReOrderDtlLog.setIsMonthFlag("1");
                    reOrderDtlLogService.updateById(oldReOrderDtlLog);
                }
                reOrderDtlLog.setIsMonthFlag("0");
            } else {
                reOrderDtlLog.setIsMonthFlag("1");
            }
        }else {
            reOrderDtlLog.setIsMonthFlag("0");
        }
        reOrderDtlLogs.add(reOrderDtlLog);
        return reOrderDtlLogs;
    }

    /**
     * 执行对账（退款）
     * @param reProcessDtlLog
     * @param orderPlatDataPo
     * @return
     */
    public List<ReOrderDtlLog> executeRefundRecon(ReProcessDtlLog reProcessDtlLog, ReOrderPlatDataPo orderPlatDataPo){

        boolean reconFlag = true;
        boolean settleFlag = false;
        List<ReOrderDtlLog> reOrderDtlLogs = new ArrayList<>();

        // 平台营销总金额
        BigDecimal totalPlatMktFeeAmt = BigDecimal.ZERO;
        // 通道手续费总金额
        BigDecimal totalGalleryActualFeeAmt = BigDecimal.ZERO;
        String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));

        // 获取退款子单明细
        List<ReOrderPlatSubPo> reOrderPlatSubPos = orderPlatDataPo.getReOrderPlatSubPos();
        if(reOrderPlatSubPos.isEmpty()){
            log.info("退款子单明细不存在，父订单：{}", JSONUtil.toJsonStr(orderPlatDataPo));
            throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_QUERY_DATA_FAILD);
        }
        for(ReOrderPlatSubPo reOrderPlatSubPo : reOrderPlatSubPos){
            // 子单结算中标识
            boolean subSettleFlag = false;
            // 通道实收手续费
            BigDecimal galleryActualFeeAmt = BigDecimal.ZERO;
            // 存放异常明细
            List<OrderReconDto> orderReconDtoList = new ArrayList<>();
            List<OrderReconErrDto> orderReconErrDtos = new ArrayList<>();

            // 订单对账结果数据
            ReOrderDtlLog reOrderDtlLog = new ReOrderDtlLog();
            BeanUtils.copyProperties(reOrderPlatSubPo, reOrderDtlLog);
            reOrderDtlLog.setOrderDtlId(sequence.nextNo());
            reOrderDtlLog.setReconDate(reProcessDtlLog.getReconDate());

            if(StringUtils.isEmpty(reOrderPlatSubPo.getTrxPayTime()) || !StringUtils.equals(reOrderPlatSubPo.getTrxPayTime().substring(0,8), billDate)){
                // 退款完成时间为空，或者跟账单日期（退款创建时间）不是同一天，说明结算中
                subSettleFlag = true;
                // 更新平台订单数据，下一日比对标识“是”，放到下一日进行比对
                ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
                BeanUtils.copyProperties(reOrderPlatSubPo, reOrderPlatData);
                reOrderPlatData.setNextReconFlag("1");
                reOrderPlatDataService.updateById(reOrderPlatData);

            } else {
                // 拆分费项
                if(RefundTypeEnum.PAY.getCode().equals(reOrderPlatSubPo.getRefundType())){
                    // 拆分退支付费项：实际退款金额、退营销金额、退资方放款金额、退通道手续费
                    orderReconDtoList = splitRefundFee(reOrderPlatSubPo);
                } else if(RefundTypeEnum.REFUND.getCode().equals(reOrderPlatSubPo.getRefundType())){
                    // 拆分退还款费项：退还款金额、退还款营销金额
                    orderReconDtoList = splitRepayRefundFee(reOrderPlatSubPo);
                } else {
                    throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_FAILD);
                }

                // 遍历费项，执行对账
                for(OrderReconDto orderReconDto : orderReconDtoList){
                    OrderReconErrDto orderReconErrDto = null;
                    if(orderReconDto.getTxnAmt().compareTo(BigDecimal.ZERO) == 0){
                        // 费项金额为0，表示未产生交易，不处理
                        continue;
                    }
                    if(orderReconDto.getFeeType().equals("06")){
						BigDecimal merchantMktAmt = BigDecimal.ZERO;
						BigDecimal platMktAmt = BigDecimal.ZERO;
                        // 费项为退营销金额时，分别对退商家优惠和退平台优惠进行比对，解析营销数据（订单调整数据）
                        List<OrderLogAdjust> orderLogAdjustList = JSONUtil.toList(JSONUtil.toJsonStr(reOrderPlatSubPo.getOrderPayAjustData()), OrderLogAdjust.class);
                        for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
                            QueryWrapper queryWrapper = new QueryWrapper();
                            queryWrapper.eq("order_id", orderReconDto.getOrderId());
                            queryWrapper.eq("order_type", orderReconDto.getTxnType());
                            queryWrapper.eq("split_type", orderReconDto.getFeeType());
                            queryWrapper.in("product_type", "00","80");
                            queryWrapper.eq("recon_status", "02");
                            queryWrapper.eq("adjust_id", orderLogAdjust.getAdjustId());
                            ReGalleryPlatData galleryPlatData = reGalleryPlatDataService.getOne(queryWrapper);
                            if(galleryPlatData==null){
                                String feeType = orderReconDto.getFeeType();
                                orderReconErrDto = handlerErr(feeType, true, null);
                            } else {
                                orderReconDto.setTxnAmt(orderLogAdjust.getAdjustAmt());
                                orderReconDto.setTxnStatus(orderLogAdjust.getAdjustAcctStatus());
                                // 比对金额、状态
                                orderReconErrDto = compare(orderReconDto, galleryPlatData);
                                if(galleryPlatData.getPyerSrcTp().equals("M")){
                                    // 商户优惠
									merchantMktAmt = merchantMktAmt.add(orderLogAdjust.getAdjustAmt());
                                    reOrderDtlLog.setMerchantMktStatus(orderLogAdjust.getAdjustAcctStatus());
                                } else {
                                    // 平台优惠
									platMktAmt = platMktAmt.add(orderLogAdjust.getAdjustAmt());
                                    reOrderDtlLog.setPlatMktStatus(orderLogAdjust.getAdjustAcctStatus());
                                    if(null != orderLogAdjust.getAdjustAmt()){
                                        totalPlatMktFeeAmt = totalPlatMktFeeAmt.add(orderLogAdjust.getAdjustAmt());
                                    }
                                }
                            }
							reOrderDtlLog.setMerchantMktAmt(String.valueOf(merchantMktAmt));
							reOrderDtlLog.setPlatMktAmt(String.valueOf(platMktAmt));

                        }
                    } else {
                        QueryWrapper queryWrapper2 = new QueryWrapper();
                        queryWrapper2.eq("order_id", orderReconDto.getOrderId());
                        queryWrapper2.eq("order_type", orderReconDto.getTxnType());
                        queryWrapper2.in("product_type", "00","80");
                        if(!StringUtils.equals(orderReconDto.getFeeType(),"99")){
                            queryWrapper2.eq("split_type", orderReconDto.getFeeType());
                        }
                        if(!StringUtils.equals(orderReconDto.getFeeType(),"01")){
                            queryWrapper2.eq("recon_status", "02");
                        }
                        List<ReGalleryPlatData> reGalleryPlatDataList1 = reGalleryPlatDataService.list(queryWrapper2);
                        if(reGalleryPlatDataList1.isEmpty()){
                        	if(!RefundStatusEnum.REFUND_SUCCESS.getCode().equals(reOrderPlatSubPo.getTxnStatus())){
								// 结算中
								subSettleFlag = true;
								reOrderDtlLog.setReconStatus(ReconStatusEnum.SETTLE.getCode());
								// 更新平台订单数据，下一日比对标识“是”，放到下一日进行比对
								ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
								BeanUtils.copyProperties(reOrderPlatSubPo, reOrderPlatData);
								reOrderPlatData.setNextReconFlag("1");
								reOrderPlatDataService.updateById(reOrderPlatData);
							}
							// 比对
							orderReconErrDto = handlerErr(orderReconDto.getFeeType(), true, null);

                        } else {
                            if(reGalleryPlatDataList1.size() > 1){
                                orderReconErrDto = handlerErr(orderReconDto.getFeeType(), false, reGalleryPlatDataList1);
                            } else {
                                // 比对交易金额、交易状态
                                orderReconErrDto = compare(orderReconDto, reGalleryPlatDataList1.get(0));
                                // 通道手续费
                                if(StringUtils.equals(orderReconDto.getFeeType(),"99")){
                                    if(null != reGalleryPlatDataList1.get(0).getGalleryActualFeeAmt()){
                                        galleryActualFeeAmt = reGalleryPlatDataList1.get(0).getGalleryActualFeeAmt();
                                        totalGalleryActualFeeAmt = totalGalleryActualFeeAmt.add(galleryActualFeeAmt);
                                    }
                                }
                            }
                        }
                    }
                    if(null != orderReconErrDto){
                        orderReconErrDtos.add(orderReconErrDto);
                    }
                }
            }

            if(orderReconErrDtos.isEmpty() && !subSettleFlag){
                // 对账成功
                reOrderDtlLog.setHandlerStatus("04");
                reOrderDtlLog.setReconStatus(ReconStatusEnum.SUCCESS.getCode());
                // 更新平台订单数据
                ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
                BeanUtils.copyProperties(reOrderPlatSubPo, reOrderPlatData);
                reOrderPlatData.setNextReconFlag("2");
                reOrderPlatDataService.updateById(reOrderPlatData);
            } else {
                reconFlag = false;
                if(subSettleFlag){
                    // 结算中
                    reOrderDtlLog.setHandlerStatus("00");
                    reOrderDtlLog.setReconStatus(ReconStatusEnum.SETTLE.getCode());
                    settleFlag = true;
                } else {
                    // 对账失败
                    reOrderDtlLog.setHandlerStatus("00");
                    reOrderDtlLog.setReconStatus(ReconStatusEnum.FAILD.getCode());
                }
            }
            reOrderDtlLog.setGalleryActualFeeAmt(galleryActualFeeAmt);
            reOrderDtlLog.setErrDetails(JSONUtil.toJsonStr(orderReconErrDtos));
            if(!StringUtils.equals(billDate, reOrderPlatSubPo.getBillDate())){
                reOrderDtlLog.setBillDate(billDate);
                reOrderDtlLog.setProcessId(reProcessDtlLog.getProcessId());
                if(StringUtils.equals(reOrderDtlLog.getReconStatus(), ReconStatusEnum.SUCCESS.getCode())){
                    // 跨日交易，对账对平，更改结果明细月度账单标识
                    QueryWrapper queryWrapper = new QueryWrapper();
                    queryWrapper.eq("order_id", reOrderDtlLog.getOrderId());
                    queryWrapper.eq("is_month_flag", "0");
                    ReOrderDtlLog oldReOrderDtlLog = reOrderDtlLogService.getOne(queryWrapper);
                    if(oldReOrderDtlLog != null){
                        oldReOrderDtlLog.setIsMonthFlag("1");
                        reOrderDtlLogService.updateById(oldReOrderDtlLog);
                    }
                    reOrderDtlLog.setIsMonthFlag("0");
                } else {
                    reOrderDtlLog.setIsMonthFlag("1");
                }
            }else {
                reOrderDtlLog.setIsMonthFlag("0");
            }
            reOrderDtlLogs.add(reOrderDtlLog);
        }

        // 将退款父订单同步到订单对账结果明细表
        ReOrderDtlLog reOrderDtlLog = new ReOrderDtlLog();
        BeanUtils.copyProperties(orderPlatDataPo, reOrderDtlLog);
        reOrderDtlLog.setOrderDtlId(sequence.nextNo());
        reOrderDtlLog.setReconDate(reProcessDtlLog.getReconDate());
        if(reconFlag){
            reOrderDtlLog.setHandlerStatus("04");
            reOrderDtlLog.setReconStatus(ReconStatusEnum.SUCCESS.getCode());
            // 更新平台订单数据
            ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
            BeanUtils.copyProperties(orderPlatDataPo, reOrderPlatData);
            reOrderPlatData.setNextReconFlag("2");
            reOrderPlatDataService.updateById(reOrderPlatData);
        } else {
            if(settleFlag){
                // 结算中
                reOrderDtlLog.setHandlerStatus("00");
                reOrderDtlLog.setReconStatus(ReconStatusEnum.SETTLE.getCode());
                // 更新平台订单数据，下一日比对标识“是”，放到下一日进行比对
                ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
                BeanUtils.copyProperties(orderPlatDataPo, reOrderPlatData);
                reOrderPlatData.setNextReconFlag("1");
                reOrderPlatDataService.updateById(reOrderPlatData);
            } else {
                // 对账失败
                reOrderDtlLog.setHandlerStatus("00");
                reOrderDtlLog.setReconStatus(ReconStatusEnum.FAILD.getCode());
            }
        }
        reOrderDtlLog.setPlatMktAmt(totalPlatMktFeeAmt.toString());
        reOrderDtlLog.setGalleryActualFeeAmt(totalGalleryActualFeeAmt);
        if(!StringUtils.equals(billDate, orderPlatDataPo.getBillDate())){
            reOrderDtlLog.setBillDate(billDate);
            reOrderDtlLog.setProcessId(reProcessDtlLog.getProcessId());
            if(StringUtils.equals(reOrderDtlLog.getReconStatus(), ReconStatusEnum.SUCCESS.getCode())){
                // 跨日交易，对账对平，更改结果明细月度账单标识
                QueryWrapper queryWrapper = new QueryWrapper();
                queryWrapper.eq("order_id", reOrderDtlLog.getOrderId());
                queryWrapper.eq("is_month_flag", "0");
                ReOrderDtlLog oldReOrderDtlLog = reOrderDtlLogService.getOne(queryWrapper);
                if(oldReOrderDtlLog != null){
                    oldReOrderDtlLog.setIsMonthFlag("1");
                    reOrderDtlLogService.updateById(oldReOrderDtlLog);
                }
                reOrderDtlLog.setIsMonthFlag("0");
            } else {
                reOrderDtlLog.setIsMonthFlag("1");
            }
        }else {
            reOrderDtlLog.setIsMonthFlag("0");
        }
        reOrderDtlLogs.add(reOrderDtlLog);
        return reOrderDtlLogs;
    }

    /**
     * 执行对账（还款）
     * @param reProcessDtlLog
     * @param orderPlatDataPo
     * @return
     */
    public List<ReOrderDtlLog> executeRepayRecon(ReProcessDtlLog reProcessDtlLog, ReOrderPlatDataPo orderPlatDataPo){

        // 订单对账结果明细
        List<ReOrderDtlLog> reOrderDtlLogs = new ArrayList<>();
        // 订单对账异常明细
        List<OrderReconErrDto> orderReconErrList = new ArrayList<OrderReconErrDto>();
        // 获取还款子单明细
        List<ReOrderPlatSubPo> reOrderPlatSubPos = orderPlatDataPo.getReOrderPlatSubPos();
        if(reOrderPlatSubPos.isEmpty()){
            log.info("还款子单明细不存在，父订单：{}", JSONUtil.toJsonStr(orderPlatDataPo));
            throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_QUERY_DATA_FAILD);
        }
        // 还款父订单拆分费项
        List<OrderReconDto> orderReconDtoList = splitRepayFee(orderPlatDataPo);
        for(OrderReconDto orderReconDto : orderReconDtoList) {
            OrderReconErrDto orderReconErrDto = null;
            if(orderReconDto.getTxnAmt().compareTo(BigDecimal.ZERO) == 0){
                // 费项金额为0，表示未产生交易，不处理
                continue;
            }
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("order_id", orderReconDto.getOrderId());
            queryWrapper.eq("order_type", orderReconDto.getTxnType());
            queryWrapper.in("product_type", "00","80");
            if(!StringUtils.equals(orderReconDto.getFeeType(),"99")){
                queryWrapper.eq("split_type", orderReconDto.getFeeType());
            }
            if(!StringUtils.equals(orderReconDto.getFeeType(),"01")){
                queryWrapper.eq("recon_status", "02");
            }
            List<ReGalleryPlatData> reGalleryPlatDataList = reGalleryPlatDataService.list(queryWrapper);
            if (reGalleryPlatDataList.isEmpty()) {
                String feeType = orderReconDto.getFeeType();
                orderReconErrDto = handlerErr(feeType, true, null);
            } else {
                if(reGalleryPlatDataList.size()>1){
                    // 产生多笔，说明交易有异常
                    String feeType = orderReconDto.getFeeType();
                    orderReconErrDto = handlerErr(feeType, false, reGalleryPlatDataList);
                } else {
                    // 比对金额、状态
                    orderReconErrDto = compare(orderReconDto, reGalleryPlatDataList.get(0));
                }
            }
            if(null != orderReconErrDto){
                orderReconErrList.add(orderReconErrDto);
            }
        }
		// 处理还款子单明细
		for(ReOrderPlatSubPo reOrderPlatSubPo : reOrderPlatSubPos){
			List<OrderReconDto> subOrderReconList = splitSubRepayFee(reOrderPlatSubPo);
			for(OrderReconDto subOrderReconDto : subOrderReconList) {
				OrderReconErrDto subOrderReconErrDto = null;
				if(subOrderReconDto.getTxnAmt().compareTo(BigDecimal.ZERO) == 0){
					// 费项金额为0，表示未产生交易，不处理
					continue;
				}
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("order_id", subOrderReconDto.getOrderId());
				queryWrapper.eq("order_type", subOrderReconDto.getTxnType());
				queryWrapper.in("product_type", "00","80");
				if(!StringUtils.equals(subOrderReconDto.getFeeType(),"99")){
					queryWrapper.eq("split_type", subOrderReconDto.getFeeType());
				}
				if(!StringUtils.equals(subOrderReconDto.getFeeType(),"01")){
					queryWrapper.eq("recon_status", "02");
				}
				List<ReGalleryPlatData> reGalleryPlatDataList = reGalleryPlatDataService.list(queryWrapper);

				// 费项为营销金额时，分别对商家优惠和平台优惠进行比对
				if("03".equals(subOrderReconDto.getFeeType())){
					// 解析营销数据（订单调整数据）
					List<OrderLogAdjust> orderLogAdjustList = JSONUtil.toList(JSONUtil.toJsonStr(reOrderPlatSubPo.getOrderPayAjustData()), OrderLogAdjust.class);
						BigDecimal merchantMktAmt = BigDecimal.ZERO;
						BigDecimal platMktAmt = BigDecimal.ZERO;
					for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
						QueryWrapper wrapper = new QueryWrapper();
						wrapper.eq("order_id", subOrderReconDto.getOrderId());
						wrapper.eq("order_type", subOrderReconDto.getTxnType());
						wrapper.in("product_type", "00","80");
						wrapper.eq("split_type", subOrderReconDto.getFeeType());
						wrapper.eq("recon_status", "02");
						wrapper.eq("adjust_id", orderLogAdjust.getAdjustId());
						ReGalleryPlatData galleryPlatData = reGalleryPlatDataService.getOne(wrapper);
						log.info("还款营销查询结果：{}",galleryPlatData);
						if(galleryPlatData==null){
							String feeType = subOrderReconDto.getFeeType();
							subOrderReconErrDto = handlerErr(feeType, true, null);
						} else {
							//String adjustStatus = AdjustAcctStatusEnum.ADJUSTED.getCode().equals(orderLogAdjust.getAdjustAcctStatus()) ? SplitStatusEnum.ACCT_SUCCESS.getCode(): SplitStatusEnum.SPLIT_FAILD.getCode();
							subOrderReconDto.setTxnAmt(orderLogAdjust.getAdjustAmt());
							subOrderReconDto.setTxnStatus(orderLogAdjust.getAdjustAcctStatus());
							if("M".equals(galleryPlatData.getPyerSrcTp())){
								// 商户优惠
								merchantMktAmt = merchantMktAmt.add(orderLogAdjust.getAdjustAmt());
								reOrderPlatSubPo.setMerchantMktStatus(orderLogAdjust.getAdjustAcctStatus());
							} else {
								// 平台优惠
								platMktAmt = platMktAmt.add(orderLogAdjust.getAdjustAmt());
								reOrderPlatSubPo.setPlatMktStatus(orderLogAdjust.getAdjustAcctStatus());
							}
							// 比对金额、状态
							subOrderReconErrDto = compare(subOrderReconDto, galleryPlatData);
						}
						reOrderPlatSubPo.setMerchantMktAmt(String.valueOf(merchantMktAmt));
						reOrderPlatSubPo.setPlatMktAmt(String.valueOf(platMktAmt));

					}
				}else{
					if (reGalleryPlatDataList.isEmpty()) {
						String feeType = subOrderReconDto.getFeeType();
						subOrderReconErrDto = handlerErr(feeType, true, null);
					} else {
						if(reGalleryPlatDataList.size()>1){
							// 产生多笔，说明交易有异常
							String feeType = subOrderReconDto.getFeeType();
							subOrderReconErrDto = handlerErr(feeType, false, reGalleryPlatDataList);
						} else {
							ReGalleryPlatData reGalleryPlatData = reGalleryPlatDataList.get(0);
							// 比对金额、状态
							subOrderReconErrDto = compare(subOrderReconDto, reGalleryPlatData);
						}
					}
				}

				if(null != subOrderReconErrDto){
					orderReconErrList.add(subOrderReconErrDto);
				}
			}
		}

        boolean reconFlag = false;
        // 订单对账结果明细
        ReOrderDtlLog reOrderDtlLog = new ReOrderDtlLog();
        BeanUtils.copyProperties(orderPlatDataPo, reOrderDtlLog);
        reOrderDtlLog.setOrderDtlId(sequence.nextNo());
        reOrderDtlLog.setReconDate(reProcessDtlLog.getReconDate());
        reOrderDtlLog.setErrDetails(JSONUtil.toJsonStr(orderReconErrList));
        // 未对出异常差错，更新对账状态为成功
        if(orderReconErrList.isEmpty()){
            reOrderDtlLog.setHandlerStatus("04");
            reOrderDtlLog.setReconStatus(ReconStatusEnum.SUCCESS.getCode());
            // 更新平台订单数据
            ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
            BeanUtils.copyProperties(orderPlatDataPo, reOrderPlatData);
            reOrderPlatData.setNextReconFlag("2");
            reOrderPlatDataService.updateById(reOrderPlatData);
            reconFlag = true;
        } else {
            reOrderDtlLog.setHandlerStatus("00");
            reOrderDtlLog.setReconStatus(ReconStatusEnum.FAILD.getCode());
        }
        reOrderDtlLog.setIsMonthFlag("0");
        reOrderDtlLogs.add(reOrderDtlLog);

        // 处理还款子单明细
        for(ReOrderPlatSubPo reOrderPlatSubPo : reOrderPlatSubPos){
            ReOrderDtlLog orderDtlLog = new ReOrderDtlLog();
            BeanUtils.copyProperties(reOrderPlatSubPo, orderDtlLog);
            orderDtlLog.setOrderDtlId(sequence.nextNo());
            orderDtlLog.setReconDate(reProcessDtlLog.getReconDate());
            if(reconFlag){
                orderDtlLog.setHandlerStatus("04");
                orderDtlLog.setReconStatus(ReconStatusEnum.SUCCESS.getCode());
                // 更新平台订单数据
                ReOrderPlatData reOrderPlatData = new ReOrderPlatData();
                BeanUtils.copyProperties(reOrderPlatSubPo, reOrderPlatData);
                reOrderPlatData.setNextReconFlag("2");
                reOrderPlatDataService.updateById(reOrderPlatData);
            } else {
                orderDtlLog.setHandlerStatus("00");
                orderDtlLog.setReconStatus(ReconStatusEnum.FAILD.getCode());
            }
            orderDtlLog.setIsMonthFlag("0");
            reOrderDtlLogs.add(orderDtlLog);
        }
        return reOrderDtlLogs;
    }

    /**
     * 比对失败异常处理
     * @param feeType
     * @param isMore
     * @param reGalleryPlatDataList
     * @return
     */
    private OrderReconErrDto handlerErr(String feeType, boolean isMore, List<ReGalleryPlatData> reGalleryPlatDataList){
        // 异常明细
        OrderReconErrDto orderReconErrDto = new OrderReconErrDto();
        orderReconErrDto.setFeeType(feeType);
        if(isMore){
            // 通道单边
            orderReconErrDto.setExceType(ReconOrdereExceEnum.GALLERY_NO.getCode());
            orderReconErrDto.setExceMsg(ReconOrdereExceEnum.GALLERY_NO.getMsg());
        } else {
            // 通道多单
            orderReconErrDto.setExceType(ReconOrdereExceEnum.GALLERY_MORE.getCode());
            orderReconErrDto.setExceMsg(ReconOrdereExceEnum.GALLERY_MORE.getMsg());
        }
        if(reGalleryPlatDataList != null){
            // 产生多笔，说明交易有异常
            List<OrderReconErrDtl> orderReconErrDtls = new ArrayList<>();
            for(ReGalleryPlatData reGalleryPlatData : reGalleryPlatDataList){
                OrderReconErrDtl errDtl = new OrderReconErrDtl();
                errDtl.setGalleryOrderId(reGalleryPlatData.getGalleryOrderId());
                errDtl.setSplitOrderId(reGalleryPlatData.getSplitId());
                errDtl.setOrderAmt(reGalleryPlatData.getPayAmt());
                errDtl.setOrderStatus(reGalleryPlatData.getTxnStatus());
                orderReconErrDtls.add(errDtl);
            }
            orderReconErrDto.setOrderReconErrDtl(orderReconErrDtls);
        }
        return orderReconErrDto;
    }

    /**
     * 比对金额、状态
     * @param orderReconDto
     * @param galleryPlatData
     * @return
     */
    private OrderReconErrDto compare(OrderReconDto orderReconDto, ReGalleryPlatData galleryPlatData){

        // 异常明细
        OrderReconErrDto orderReconErrDto = new OrderReconErrDto();
        List<OrderReconErrDtl> orderReconErrDtlList = new ArrayList<>();
        OrderReconErrDtl orderReconErrDtl = new OrderReconErrDtl();

        boolean compareTxnAmtFlag = false;
        boolean compareTxnStatusFlag = false;
        // 比对金额大小
        if(orderReconDto.getTxnAmt().compareTo(galleryPlatData.getPayAmt()) != 0){
            // 金额不一
            compareTxnAmtFlag = true;
        }

        // 转换交易状态
        String txnStatus = orderReconDto.getTxnStatus();
        if(StringUtils.equals(orderReconDto.getFeeType(), "02")){
            // 02-资方放款
            if(StringUtils.equals(orderReconDto.getTxnStatus(), "3")
                    || StringUtils.equals(orderReconDto.getTxnStatus(), "5")
                    || StringUtils.equals(orderReconDto.getTxnStatus(), "6")){
                txnStatus = "5";
            }
        } else if(StringUtils.equals(orderReconDto.getFeeType(), "99")){
            // 99-非分账
            if(StringUtils.equals(orderReconDto.getTxnStatus(), "3")
                    || StringUtils.equals(orderReconDto.getTxnStatus(), "6")
                    || StringUtils.equals(orderReconDto.getTxnStatus(), "7")){
                txnStatus = "3";
            }
        } else if(StringUtils.equals(orderReconDto.getFeeType(), "03")){
            // 03-营销
            if(StringUtils.equals(orderReconDto.getTxnStatus(), "1")
                    || StringUtils.equals(orderReconDto.getTxnStatus(), "2")){
                txnStatus = "5";
            }
        } else if(StringUtils.equals(orderReconDto.getFeeType(), "06")){
            // 06-退营销
            if(StringUtils.equals(orderReconDto.getTxnStatus(), "2")){
                txnStatus = "5";
            }
        }
        // 比对交易状态
        if(!StringUtils.equals(txnStatus, galleryPlatData.getTxnStatus())){
            // 状态不符
            compareTxnStatusFlag = true;
        }

        // 金额和状态比对一致，直接返回
        if(!compareTxnStatusFlag && !compareTxnAmtFlag){
            return null;
        }
        // 状态和金额同时比对不一致
        if(compareTxnStatusFlag && compareTxnAmtFlag){
            orderReconErrDto.setExceType(ReconOrdereExceEnum.DIFF_AMT_STATUS.getCode());
            orderReconErrDto.setExceMsg(ReconOrdereExceEnum.DIFF_AMT_STATUS.getMsg());
        }else {
            if(compareTxnStatusFlag){
                orderReconErrDto.setExceType(ReconOrdereExceEnum.DIFF_STATUS.getCode());
                orderReconErrDto.setExceMsg(ReconOrdereExceEnum.DIFF_STATUS.getMsg());
            } else if(compareTxnAmtFlag){
                orderReconErrDto.setExceType(ReconOrdereExceEnum.DIFF_AMT.getCode());
                orderReconErrDto.setExceMsg(ReconOrdereExceEnum.DIFF_AMT.getMsg());
            }
        }
        // 对比数据源
        orderReconErrDto.setFeeType(orderReconDto.getFeeType());
        orderReconErrDtl.setGalleryOrderId(galleryPlatData.getGalleryOrderId());
//        orderReconErrDtl.setSplitOrderId(galleryPlatData.getSplitId());
        orderReconErrDtl.setOrderAmt(galleryPlatData.getPayAmt());
        orderReconErrDtl.setOrderStatus(galleryPlatData.getTxnStatus());
        orderReconErrDtlList.add(orderReconErrDtl);
        orderReconErrDto.setOrderReconErrDtl(orderReconErrDtlList);

        return orderReconErrDto;
    }

    /**
     * 支付订单，拆分费项
     * @param reOrderPlat
     */
    private List<OrderReconDto> splitPayFee(ReOrderPlatDataPo reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际支付金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("00");
        orderReconDto1.setFeeType("99");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        // 2.平台手续费（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("04");
        orderReconDto2.setFeeType("00");
        orderReconDto2.setTxnAmt(reOrderPlat.getPlatFeeAmt()==null?BigDecimal.ZERO:reOrderPlat.getPlatFeeAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto2);
        /*// 3.通道手续费（分账）
        OrderReconDto orderReconDto3 = new OrderReconDto();
        orderReconDto3.setOrderId(reOrderPlat.getOrderId());
        orderReconDto3.setTxnType("00");
        orderReconDto3.setFeeType("07");
        orderReconDto3.setTxnAmt(reOrderPlat.getGalleryFeeAmt()==null?BigDecimal.ZERO:reOrderPlat.getGalleryFeeAmt());
        orderReconDto3.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto3);*/
        // 4.退款备付金（分账）
 /*       OrderReconDto orderReconDto4 = new OrderReconDto();
        orderReconDto4.setOrderId(reOrderPlat.getOrderId());
        orderReconDto4.setTxnType("04");
        orderReconDto4.setFeeType("01");
        orderReconDto4.setTxnAmt(reOrderPlat.getRefundPreAmt()==null?BigDecimal.ZERO:reOrderPlat.getRefundPreAmt());
        orderReconDto4.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto4);*/
        // 5.资方垫资金额（分账），考虑跨日到账
        if(!((StringUtils.equals(reOrderPlat.getTxnStatus(),"6")||StringUtils.equals(reOrderPlat.getTxnStatus(),"7")) && StringUtils.equals(reOrderPlat.getFunderPayStatus(),"1"))){
            OrderReconDto orderReconDto5 = new OrderReconDto();
            orderReconDto5.setOrderId(reOrderPlat.getOrderId());
            orderReconDto5.setTxnType("04");
            orderReconDto5.setFeeType("02");
            orderReconDto5.setTxnAmt(reOrderPlat.getFunderPayAmt()==null?BigDecimal.ZERO:reOrderPlat.getFunderPayAmt());
            orderReconDto5.setTxnStatus(reOrderPlat.getFunderPayStatus());
            orderReconDtoList.add(orderReconDto5);
        }
        // 6.营销金额（分账）
        OrderReconDto orderReconDto6 = new OrderReconDto();
        orderReconDto6.setOrderId(reOrderPlat.getOrderId());
        orderReconDto6.setTxnType("04");
        orderReconDto6.setFeeType("03");
        orderReconDto6.setTxnAmt(reOrderPlat.getOrderSumAjustAmt()==null?BigDecimal.ZERO:reOrderPlat.getOrderSumAjustAmt());
        orderReconDto6.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto6);
        return orderReconDtoList;
    }

    /**
     * 退款订单，拆分费项
     * @param reOrderPlat
     * @return
     */
    private List<OrderReconDto> splitRefundFee(ReOrderPlatSubPo reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际退款金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("01");
        orderReconDto1.setFeeType("99");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt()==null?BigDecimal.ZERO:reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        /*// 2.退通道手续费（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto2.setFeeType("07");
        orderReconDto2.setTxnAmt(reOrderPlat.getGalleryFeeAmt()==null?BigDecimal.ZERO:reOrderPlat.getGalleryFeeAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto2);*/
        // 3.退营销金额（分账）
        OrderReconDto orderReconDto3 = new OrderReconDto();
        orderReconDto3.setOrderId(reOrderPlat.getOrderId());
        orderReconDto3.setTxnType("04");
        orderReconDto3.setFeeType("06");
        orderReconDto3.setTxnAmt(reOrderPlat.getOrderSumAjustAmt()==null?BigDecimal.ZERO:reOrderPlat.getOrderSumAjustAmt());
        orderReconDto3.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto3);
        // 4.退资方垫资金额（分账）
        if(!StringUtils.equals(reOrderPlat.getFunderPayStatus(),"1")){
            OrderReconDto orderReconDto4 = new OrderReconDto();
            orderReconDto4.setOrderId(reOrderPlat.getOrderId());
            orderReconDto4.setTxnType("04");
            orderReconDto4.setFeeType("05");
            orderReconDto4.setTxnAmt(reOrderPlat.getFunderPayAmt()==null?BigDecimal.ZERO:reOrderPlat.getFunderPayAmt());
            orderReconDto4.setTxnStatus(reOrderPlat.getSplitStatus());
            orderReconDtoList.add(orderReconDto4);
        }
        return orderReconDtoList;
    }

    /**
     * 退还款订单，拆分费项
     * @param reOrderPlat
     * @return
     */
    private List<OrderReconDto> splitRepayRefundFee(ReOrderPlatSubPo reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.退还款金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("01");
        orderReconDto1.setFeeType("99");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt()==null?BigDecimal.ZERO:reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        // 2.退还款营销金额（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("04");
        orderReconDto2.setFeeType("06");
        orderReconDto2.setTxnAmt(reOrderPlat.getOrderPayAjustAmt()==null?BigDecimal.ZERO:reOrderPlat.getOrderPayAjustAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getSplitStatus());
        orderReconDtoList.add(orderReconDto2);
        return orderReconDtoList;
    }

    /**
     * 还款订单，拆分费项
     * @param orderPlatDataPo
     * @return
     */
    private List<OrderReconDto> splitRepayFee(ReOrderPlatDataPo orderPlatDataPo) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际支付金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(orderPlatDataPo.getOrderId());
        orderReconDto1.setTxnType("06");
        orderReconDto1.setFeeType("99");
        orderReconDto1.setTxnAmt(orderPlatDataPo.getOrderPayAmt()==null?BigDecimal.ZERO:orderPlatDataPo.getOrderPayAmt());
        orderReconDto1.setTxnStatus(orderPlatDataPo.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
  /*      // 2.营销金额（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(orderPlatDataPo.getOrderId());
        orderReconDto2.setTxnType("06");
        orderReconDto2.setFeeType("03");
        orderReconDto2.setTxnAmt(orderPlatDataPo.getOrderPayAjustAmt()==null?BigDecimal.ZERO:orderPlatDataPo.getOrderPayAjustAmt());
        orderReconDto2.setTxnStatus(orderPlatDataPo.getSplitStatus());
        orderReconDtoList.add(orderReconDto2);*/
        return orderReconDtoList;
    }

	/**
	 * 还款子订单，拆分费项
	 * @param orderPlatDataPo
	 * @return
	 */
	private List<OrderReconDto> splitSubRepayFee(ReOrderPlatSubPo orderPlatDataPo) {
		List<OrderReconDto> orderReconDtoList = new ArrayList<>();
		// 1.营销金额（分账）
		OrderReconDto orderReconDto2 = new OrderReconDto();
		orderReconDto2.setOrderId(orderPlatDataPo.getOrderId());
		orderReconDto2.setTxnType("04");
		orderReconDto2.setFeeType("03");
		orderReconDto2.setTxnAmt(orderPlatDataPo.getOrderPayAjustAmt()==null?BigDecimal.ZERO:orderPlatDataPo.getOrderPayAjustAmt());
		orderReconDto2.setTxnStatus(orderPlatDataPo.getSplitStatus());
		orderReconDtoList.add(orderReconDto2);
		return orderReconDtoList;
	}

    /**
     * 发送消息通知
     * @param reProcessLog
     */
    private void sendMessageNotify(ReProcessLog reProcessLog){
        //发送异常至消息中心
        MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
        messageNotifyDto.setEventId("EventId_00013");
        messageNotifyDto.setEventType("2");
        messageNotifyDto.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        messageNotifyDto.setReconDate(reProcessLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        messageNotifyDto.setReconNode(ReconProcessNodeEnum.ORDER_RECON.getMsg());
        sendMessageNotify.sendExceToMessage(messageNotifyDto);
    }
}
