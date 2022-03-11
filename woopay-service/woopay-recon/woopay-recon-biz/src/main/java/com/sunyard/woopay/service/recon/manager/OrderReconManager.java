package com.sunyard.woopay.service.recon.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sunyard.woopay.common.core.constant.enums.ReconOrderTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.recon.dto.OrderReconDto;
import com.sunyard.woopay.service.recon.dto.OrderReconErrDtl;
import com.sunyard.woopay.service.recon.dto.OrderReconErrDto;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.enums.ReconError;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author daoq.c
 * @description 执行订单对账
 * @createTime 2022/03/07 10:10
 */
@Slf4j
@Service
public class OrderReconManager {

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
    private ReGalleryRsltDtlService reGalleryRsltDtlService;

    @Autowired
    private ReGalleryPlatDataService reGalleryPlatDataService;

    /**
     * 执行对账
     * @param reProcessLog
     * @param reProcessDtlLog
     * @return
     */
    @Async
    public void executeRecon(ReProcessLog reProcessLog, ReProcessDtlLog reProcessDtlLog){
        try {
            log.info("执行订单对账，ProcessId：{}", reProcessLog.getProcessId());
            // 统计平台订单数据源总记录数
            int orderPlatCount = reOrderPlatDataService.count(reProcessLog.getProcessId());

            for(int i=0; i<orderPlatCount; i+=500){
                // 订单对账结果明细集合
                List<ReOrderDtlLog> reOrderDtlLogs = new ArrayList<>();
                // 分页获取平台订单数据源
                List<ReOrderPlatData> orderPlatDataList = reOrderPlatDataService.page(500, i, reProcessLog.getProcessId());
                for(ReOrderPlatData reOrderPlatData : orderPlatDataList){
                    // 订单对账结果明细
                    ReOrderDtlLog reOrderDtlLog = null;

                    // 根据订单类型，执行具体对账业务逻辑块
                    switch (ReconOrderTypeEnum.get(reOrderPlatData.getOrderType())) {
                        case PAY:
                            reOrderDtlLog = executePayRecon(reOrderPlatData);
                            break;
                        case REPAY:
                            reOrderDtlLog = executeRepayRecon(reOrderPlatData);
                            break;
                        case REFUND:
                            reOrderDtlLog = executeRefundRecon(reOrderPlatData);
                            break;
                        case REFUND_REPAY:
                            reOrderDtlLog = executeRefundRepayRecon(reOrderPlatData);
                            break;
                        default:
                            // 该订单类型不支持
                            throw new BoaException(ReconError.RECON_ORDER_NOT_SUPPORT);
                    }
                    reOrderDtlLogs.add(reOrderDtlLog);
                }
                // 批量插入
                reOrderDtlLogService.saveBatch(reOrderDtlLogs);
            }
            // 更新对账进度、对账节点明细
            updateReconProcess(reProcessLog,reProcessDtlLog);

        } catch (Exception e) {
            log.error("订单对账，执行异常失败。。。", e);
            // TODO 邮件预警告知
        }
    }

    /**
     * 更新对账进度、对账节点明细
     * @param reProcessLog
     * @param reProcessDtlLog
     */
    @Transactional(rollbackFor = {Exception.class})
    private void updateReconProcess(ReProcessLog reProcessLog, ReProcessDtlLog reProcessDtlLog){
        reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
        reProcessLogService.updateById(reProcessLog);
        reProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
        reProcessDtlLogService.updateById(reProcessDtlLog);
    }

    /**
     * 执行对账（支付）
     * @param reOrderPlatData
     * @return
     */
    public ReOrderDtlLog executePayRecon(ReOrderPlatData reOrderPlatData) throws Exception{
        try {
            // 对账异常明细
            List<OrderReconErrDto> orderReconErrList = new ArrayList<OrderReconErrDto>();
            // 支付订单拆分费项
            List<OrderReconDto> orderReconDtoList = splitPayFee(reOrderPlatData);

            // 遍历支付订单拆分费项，进行订单对账操作
            for(OrderReconDto orderReconDto : orderReconDtoList){
                // 订单对账异常
                OrderReconErrDto orderReconErrDto = null;
                // 当费项为：01-商户退款备付金（商户内部账簿划转）时，不产生通道流水
                if(StringUtils.equals(orderReconDto.getFeeType(),"01")){
                    QueryWrapper queryWrapper = new QueryWrapper();
                    queryWrapper.eq("order_type", orderReconDto.getTxnType());
                    queryWrapper.eq("split_type", orderReconDto.getFeeType());
                    queryWrapper.eq("is_gallery_re", "N");
                    List<ReGalleryPlatData> galleryPlatDataList = reGalleryPlatDataService.list(queryWrapper);
                    if(galleryPlatDataList.isEmpty()){
                        // 未找到目标数据源
                        orderReconErrDto.setFeeType(orderReconDto.getFeeType());
                        orderReconErrDto.setExceType("01");
                        orderReconErrDto.setExceMsg("通道单边");
                        orderReconErrList.add(orderReconErrDto);
                        continue;
                    }
                    if(galleryPlatDataList.size()>1){
                        // 产生多笔，说明交易有异常
                        List<OrderReconErrDtl> orderReconErrDtls = new ArrayList<>();
                        for(ReGalleryPlatData galleryPlatData : galleryPlatDataList){
                            OrderReconErrDtl errDtl = new OrderReconErrDtl();
                            errDtl.setGalleryOrderId(galleryPlatData.getGalleryOrderId());
                            errDtl.setSplitOrderId(galleryPlatData.getSplitId());
                            errDtl.setOrderAmt(galleryPlatData.getPayAmt());
                            errDtl.setOrderStatus(galleryPlatData.getTxnStatus());
                            orderReconErrDtls.add(errDtl);
                        }
                        orderReconErrDto.setFeeType(orderReconDto.getFeeType());
                        orderReconErrDto.setExceType("05");
                        orderReconErrDto.setExceMsg("通道多单");
                        orderReconErrDto.setOrderReconErrDtl(orderReconErrDtls);
                        orderReconErrList.add(orderReconErrDto);
                        continue;
                    }
                    // 比对金额、状态
                    orderReconErrDto = compare(orderReconDto, galleryPlatDataList.get(0));
                    if(orderReconErrDto != null){
                        orderReconErrList.add(orderReconErrDto);
                    }
                } else {
                    // 匹配通道对账结果明细
                    QueryWrapper queryWrapper = new QueryWrapper();
                    queryWrapper.eq("order_type", orderReconDto.getTxnType());
                    queryWrapper.eq("split_type", orderReconDto.getFeeType());
                    queryWrapper.eq("is_gallery_re", "Y");
                    List<ReGalleryRsltDtl> galleryRsltDtlList = reGalleryRsltDtlService.list(queryWrapper);
                    if(galleryRsltDtlList.isEmpty()){
                        // 未找到目标数据源
                        orderReconErrDto.setFeeType(orderReconDto.getFeeType());
                        orderReconErrDto.setExceType("01");
                        orderReconErrDto.setExceMsg("通道单边");
                        orderReconErrList.add(orderReconErrDto);
                        continue;
                    }
                    if(galleryRsltDtlList.size()>1){
                        // 产生多笔，说明交易有异常
                        List<OrderReconErrDtl> orderReconErrDtls = new ArrayList<>();
                        for(ReGalleryRsltDtl galleryRsltDtl : galleryRsltDtlList){
                            OrderReconErrDtl errDtl = new OrderReconErrDtl();
                            errDtl.setGalleryOrderId(galleryRsltDtl.getGalleryOrderId());
//                            errDtl.setSplitOrderId(galleryRsltDtl.getGalleryOrderId());
                            errDtl.setOrderAmt(galleryRsltDtl.getActualAmt());
                            errDtl.setOrderStatus(galleryRsltDtl.getTrxStatus());
                            orderReconErrDtls.add(errDtl);
                        }
                        orderReconErrDto.setFeeType(orderReconDto.getFeeType());
                        orderReconErrDto.setExceType("05");
                        orderReconErrDto.setExceMsg("通道多单");
                        orderReconErrDto.setOrderReconErrDtl(orderReconErrDtls);
                        orderReconErrList.add(orderReconErrDto);
                        continue;
                    }
                    // 比对金额、状态
                    orderReconErrDto = compare(orderReconDto, galleryRsltDtlList.get(0));
                    if(orderReconErrDto != null){
                        orderReconErrList.add(orderReconErrDto);
                    }
                }
            }
            // 订单对账结果明细
            ReOrderDtlLog reOrderDtlLog = new ReOrderDtlLog();
            BeanUtils.copyProperties(reOrderPlatData, reOrderDtlLog);
            reOrderDtlLog.setOrderDtlId(sequence.nextNo());
            if(orderReconErrList.size() > 0){
                reOrderDtlLog.setReconStatus("02");
                reOrderDtlLog.setHandlerStatus("00");
                reOrderDtlLog.setErrDetails(JSONUtil.toJsonStr(orderReconErrList));
            } else {
                reOrderDtlLog.setReconStatus("01");
                reOrderDtlLog.setHandlerStatus("00");
            }

            return reOrderDtlLog;

        } catch (Exception e) {
            log.error("对账比对程序，业务处理失败：", e);
            throw new BoaException(BizException.BILLDATA_COMPARE_FAIL);
        }

    }

    /**
     * TODO 执行对账（退款）
     * @param reOrderPlatData
     * @param orderReconDtoList
     * @return
     */
    public ReOrderDtlLog executeRefundRecon(ReOrderPlatData reOrderPlatData){
        List<OrderReconDto> orderReconDtoList = splitRefundFee(reOrderPlatData);
        return null;
    }

    /**
     * TODO 执行对账（还款）
     * @param reOrderPlatData
     * @return
     */
    public ReOrderDtlLog executeRepayRecon(ReOrderPlatData reOrderPlatData){
        try {
            // 还款订单拆分费项
            List<OrderReconDto> orderReconDtoList = splitRepayFee(reOrderPlatData);
            // 对账异常明细
            List<OrderReconErrDto> orderReconErrList = new ArrayList<OrderReconErrDto>();

            // 遍历支付订单拆分费项，进行订单对账操作
            for(OrderReconDto orderReconDto : orderReconDtoList){

                // TODO

            }
            // 订单对账结果明细
            ReOrderDtlLog reOrderDtlLog = new ReOrderDtlLog();
            BeanUtils.copyProperties(reOrderPlatData, reOrderDtlLog);
            reOrderDtlLog.setOrderDtlId(sequence.nextNo());
            reOrderDtlLog.setErrDetails(JSONUtil.toJsonStr(orderReconErrList));
            return reOrderDtlLog;

        } catch (Exception e) {
            log.error("对账比对程序，业务处理失败：", e);
            throw new BoaException(BizException.BILLDATA_COMPARE_FAIL);
        }
    }


    /**
     * TODO 执行对账（退还款）
     * @param reOrderPlatData
     * @param orderReconDtoList
     * @return
     */
    public ReOrderDtlLog executeRefundRepayRecon(ReOrderPlatData reOrderPlatData){
        List<OrderReconDto> orderReconDtoList = splitRefundRepayFee(reOrderPlatData);
        return null;
    }

    /**
     * 比对金额、状态
     * @param orderReconDto
     * @param galleryRsltDtl
     * @return
     */
    private OrderReconErrDto compare(OrderReconDto orderReconDto, ReGalleryRsltDtl galleryRsltDtl){
        OrderReconErrDto orderReconErrDto = new OrderReconErrDto();
        // 异常明细
        List<OrderReconErrDtl> orderReconErrDtlList = new ArrayList<>();
        OrderReconErrDtl orderReconErrDtl = new OrderReconErrDtl();
        if(orderReconDto.getTxnAmt().compareTo(galleryRsltDtl.getActualAmt()) != 0){
            // 对账异常详情描述
            orderReconErrDto.setFeeType(orderReconDto.getFeeType());
            orderReconErrDto.setExceType("03");
            orderReconErrDto.setExceMsg("金额不一");
            // 通道对账结果明细
            orderReconErrDtl.setGalleryOrderId(galleryRsltDtl.getGalleryOrderId());
            orderReconErrDtl.setOrderAmt(galleryRsltDtl.getActualAmt());
            orderReconErrDtl.setOrderStatus(galleryRsltDtl.getTrxStatus());
            orderReconErrDtlList.add(orderReconErrDtl);
            orderReconErrDto.setOrderReconErrDtl(orderReconErrDtlList);
            return orderReconErrDto;
        }
        if(!StringUtils.equals(orderReconDto.getTxnStatus(), galleryRsltDtl.getTrxStatus())){
            // 对账异常详情描述
            orderReconErrDto.setFeeType(orderReconDto.getFeeType());
            orderReconErrDto.setExceType("04");
            orderReconErrDto.setExceMsg("状态不符");
            // 通道对账结果明细
            orderReconErrDtl.setGalleryOrderId(galleryRsltDtl.getGalleryOrderId());
            orderReconErrDtl.setOrderAmt(galleryRsltDtl.getActualAmt());
            orderReconErrDtl.setOrderStatus(galleryRsltDtl.getTrxStatus());
            orderReconErrDtlList.add(orderReconErrDtl);
            orderReconErrDto.setOrderReconErrDtl(orderReconErrDtlList);
            return orderReconErrDto;
        }
        return null;
    }

    /**
     * 比对金额、状态
     * @param orderReconDto
     * @param galleryPlatData
     * @return
     */
    private OrderReconErrDto compare(OrderReconDto orderReconDto, ReGalleryPlatData galleryPlatData){
        OrderReconErrDto orderReconErrDto = new OrderReconErrDto();
        // 异常明细
        List<OrderReconErrDtl> orderReconErrDtlList = new ArrayList<>();
        OrderReconErrDtl orderReconErrDtl = new OrderReconErrDtl();
        if(orderReconDto.getTxnAmt().compareTo(galleryPlatData.getPayAmt()) != 0){
            // 对账异常详情描述
            orderReconErrDto.setFeeType(orderReconDto.getFeeType());
            orderReconErrDto.setExceType("03");
            orderReconErrDto.setExceMsg("金额不一");
            // 通道对账结果明细
            orderReconErrDtl.setGalleryOrderId(galleryPlatData.getGalleryOrderId());
            orderReconErrDtl.setOrderAmt(galleryPlatData.getPayAmt());
            orderReconErrDtl.setOrderStatus(galleryPlatData.getTxnStatus());
            orderReconErrDtlList.add(orderReconErrDtl);
            orderReconErrDto.setOrderReconErrDtl(orderReconErrDtlList);
            return orderReconErrDto;
        }
        if(!StringUtils.equals(orderReconDto.getTxnStatus(), galleryPlatData.getTxnStatus())){
            // 对账异常详情描述
            orderReconErrDto.setFeeType(orderReconDto.getFeeType());
            orderReconErrDto.setExceType("04");
            orderReconErrDto.setExceMsg("状态不符");
            // 通道对账结果明细
            orderReconErrDtl.setGalleryOrderId(galleryPlatData.getGalleryOrderId());
            orderReconErrDtl.setOrderAmt(galleryPlatData.getPayAmt());
            orderReconErrDtl.setOrderStatus(galleryPlatData.getTxnStatus());
            orderReconErrDtlList.add(orderReconErrDtl);
            orderReconErrDto.setOrderReconErrDtl(orderReconErrDtlList);
            return orderReconErrDto;
        }
        return null;
    }

    /**
     * 支付订单，拆分费项
     * @param reOrderPlat
     */
    private List<OrderReconDto> splitPayFee(ReOrderPlatData reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际支付金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("00");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        // 2.平台手续费（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("04");
        orderReconDto2.setFeeType("00");
        orderReconDto2.setTxnAmt(reOrderPlat.getPlatFeeAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto2);
        // 3.TODO 通道手续费（分账）
        OrderReconDto orderReconDto3 = new OrderReconDto();
        orderReconDto3.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("00");
        orderReconDto2.setFeeType("07");
        orderReconDto3.setTxnAmt(reOrderPlat.getGalleryFeeAmt());
        orderReconDto3.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto3);
        // 4.退款备付金（分账）
        OrderReconDto orderReconDto4 = new OrderReconDto();
        orderReconDto4.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("04");
        orderReconDto2.setFeeType("01");
        orderReconDto4.setTxnAmt(reOrderPlat.getRefundPreAmt());
        orderReconDto4.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto4);
        // 5.TODO 资方垫资金额（分账），考虑跨日到账
        OrderReconDto orderReconDto5 = new OrderReconDto();
        orderReconDto5.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("04");
        orderReconDto2.setFeeType("02");
        orderReconDto5.setTxnAmt(reOrderPlat.getFunderPayAmt());
        orderReconDto5.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto5);
        // 6.营销金额（分账）
        OrderReconDto orderReconDto6 = new OrderReconDto();
        orderReconDto6.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("04");
        orderReconDto2.setFeeType("03");
        orderReconDto6.setTxnAmt(reOrderPlat.getOrderPayAjustAmt());
        orderReconDto6.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto6);
        return orderReconDtoList;
    }

    /**
     * 退款订单，拆分费项
     * @param reOrderPlat
     */
    private List<OrderReconDto> splitRefundFee(ReOrderPlatData reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际退款金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("01");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        // 2.退通道手续费（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto2.setFeeType("03");
        orderReconDto2.setTxnAmt(reOrderPlat.getPlatFeeAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto2);
        // 3.退营销金额（分账）
        OrderReconDto orderReconDto3 = new OrderReconDto();
        orderReconDto3.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto3.setFeeType("03");
        orderReconDto3.setTxnAmt(reOrderPlat.getGalleryFeeAmt());
        orderReconDto3.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto3);
        // 4.退资方垫资金额（分账）
        OrderReconDto orderReconDto4 = new OrderReconDto();
        orderReconDto4.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto4.setFeeType("04");
        orderReconDto4.setTxnAmt(reOrderPlat.getRefundPreAmt());
        orderReconDto4.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto4);
        // 5.退还款金额（分账）
        OrderReconDto orderReconDto5 = new OrderReconDto();
        orderReconDto5.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto5.setFeeType("05");
        orderReconDto5.setTxnAmt(reOrderPlat.getFunderPayAmt());
        orderReconDto5.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto5);
        // 6.退还款营销金额（分账）
        OrderReconDto orderReconDto6 = new OrderReconDto();
        orderReconDto6.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto6.setFeeType("06");
        orderReconDto6.setTxnAmt(reOrderPlat.getOrderPayAjustAmt());
        orderReconDto6.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto6);
        return orderReconDtoList;
    }

    /**
     * 还款订单，拆分费项
     * @param reOrderPlat
     */
    private List<OrderReconDto> splitRepayFee(ReOrderPlatData reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际支付金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("06");
        orderReconDto1.setFeeType("01");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        // 2.营销金额（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("06");
        orderReconDto1.setFeeType("03");
        orderReconDto2.setTxnAmt(reOrderPlat.getOrderPayAjustAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto2);
        return orderReconDtoList;
    }

    /**
     * TODO 退还款订单，拆分费项
     * @param reOrderPlat
     */
    private List<OrderReconDto> splitRefundRepayFee(ReOrderPlatData reOrderPlat) {
        List<OrderReconDto> orderReconDtoList = new ArrayList<>();
        // 1.实际退款金额
        OrderReconDto orderReconDto1 = new OrderReconDto();
        orderReconDto1.setOrderId(reOrderPlat.getOrderId());
        orderReconDto1.setTxnType("01");
        orderReconDto1.setTxnAmt(reOrderPlat.getOrderPayAmt());
        orderReconDto1.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto1);
        // 2.退通道手续费（分账）
        OrderReconDto orderReconDto2 = new OrderReconDto();
        orderReconDto2.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto2.setFeeType("03");
        orderReconDto2.setTxnAmt(reOrderPlat.getPlatFeeAmt());
        orderReconDto2.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto2);
        // 3.退营销金额（分账）
        OrderReconDto orderReconDto3 = new OrderReconDto();
        orderReconDto3.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto3.setFeeType("03");
        orderReconDto3.setTxnAmt(reOrderPlat.getGalleryFeeAmt());
        orderReconDto3.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto3);
        // 4.退资方垫资金额（分账）
        OrderReconDto orderReconDto4 = new OrderReconDto();
        orderReconDto4.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto4.setFeeType("04");
        orderReconDto4.setTxnAmt(reOrderPlat.getRefundPreAmt());
        orderReconDto4.setTxnStatus(reOrderPlat.getTxnStatus());
        orderReconDtoList.add(orderReconDto4);
        // 5.退还款金额（分账）
        OrderReconDto orderReconDto5 = new OrderReconDto();
        orderReconDto5.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto5.setFeeType("05");
        orderReconDto5.setTxnAmt(reOrderPlat.getFunderPayAmt());
        orderReconDto5.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto5);
        // 6.退还款营销金额（分账）
        OrderReconDto orderReconDto6 = new OrderReconDto();
        orderReconDto6.setOrderId(reOrderPlat.getOrderId());
        orderReconDto2.setTxnType("01");
        orderReconDto6.setFeeType("06");
        orderReconDto6.setTxnAmt(reOrderPlat.getOrderPayAjustAmt());
        orderReconDto6.setTxnStatus(reOrderPlat.getFunderPayStatus());
        orderReconDtoList.add(orderReconDto6);
        return orderReconDtoList;
    }

}
