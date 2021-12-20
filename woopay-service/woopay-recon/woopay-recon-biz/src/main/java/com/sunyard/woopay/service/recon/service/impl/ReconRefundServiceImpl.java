package com.sunyard.woopay.service.recon.service.impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconFileEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.recon.service.ReconFileService;
import com.sunyard.woopay.service.recon.service.ReconService;
import com.sunyard.woopay.service.recon.utils.FileCsvUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * @author daoq.c
 * @date 2021-12-18 11:54:19
 */
@Slf4j
@Service("02")
@Qualifier
public class ReconRefundServiceImpl implements ReconService{

    @Value("${billFilePutPath}")
    private String billFilePutPath;

    @Autowired
    private OssService ossService;

    @Autowired
    private OssProperties properties;

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    private ReconFileService reconFileService;

    /**
     * 退款对账单文件
     * @param coreOrganInfo
     * @param reconDate
     */
    @Async
    @Override
    public void execute(CoreOrganInfo coreOrganInfo, String reconDate) {
        File tempfile = null;
        try {
            // 下载对账单数据
            List<List<String>> exportData = handlerRefundOrdLogs(coreOrganInfo, reconDate);
            if(exportData.isEmpty()){
                return;
            }
            // 生成对账单文件
            String fileTempPath = new StringBuffer(billFilePutPath).toString();
            // 创建商户对账单文件生成存放目录
            File fileFolder = new File(fileTempPath);
            if (!fileFolder.exists()) {
                fileFolder.mkdir();
            }
            String fileName = coreOrganInfo.getOrganId() + "_" + reconDate + "_业务明细.csv";
            // TODO 待优化
            String titles = "交易时间,商户号,业务渠道,业务场景,业务类型,商户订单号,平台订单号,订单标题,币种,总金额（元）,平台手续费（元）,通道手续费（元）,退款备付金（元）,实收金额（元）,交易状态";
            tempfile = FileCsvUtil.createCsvFile(exportData, fileTempPath, fileName, titles, reconDate, coreOrganInfo.getOrganId());

            // 上传文件服务器
            boolean flag = ossService.upload(fileName, tempfile);
            if(! flag){
                throw new RuntimeException("对账文件上传文件服务器失败！");
            }
            // 保存对账单生成记录
            String galleryId = "517796156869181440";
            String trxScences = ReconFileEnum.PAY.getCode();
            reconFileService.saveOrUpdateReconLog(coreOrganInfo, galleryId, reconDate, trxScences, fileName, properties.getBucketName());

        } catch (Exception e) {
            log.error("生成对账单（退款）文件，执行异常失败！！！", e);
        } finally {
            // 删除临时文件
            if(null != tempfile){
//                tempfile.deleteOnExit();
            }
        }
    }

    /**
     * 批量处理退款订单数据
     * @param coreOrganInfo
     * @param reconDate
     * @return
     */
    public List<List<String>> handlerRefundOrdLogs(CoreOrganInfo coreOrganInfo, String reconDate) {
        int pageNo = 1;
        Boolean pageQuery = true;
        List<List<String>> list = new ArrayList<>();
        while (pageQuery) {
            // 查询参数
            OrderReconQueryReqDto pageQueryRecon = new OrderReconQueryReqDto();
            pageQueryRecon.setMerchantId(coreOrganInfo.getOrganId());
            pageQueryRecon.setReconDate(reconDate);
            pageQueryRecon.setPageNo(pageNo);
            pageQueryRecon.setPageSize(500);
            // 调用查询接口
            R<List<OrderLogRefund>> result = woopayOrderFeign.refundOrderReconQuery(pageQueryRecon, SecurityConstants.FROM_IN);
            if(result.getCode() == 1){
                throw new RuntimeException("获取平台退款对账订单失败");
            }
            if(result.getData().size() == 0){
                pageQuery = false;
            }
            for(OrderLogRefund orderLogRefund : result.getData()){
                // "交易时间,商户号,业务渠道,业务场景,业务类型,商户订单号,平台订单号,订单标题,币种,总金额（元）,平台手续费（元）,通道手续费（元）,退款备付金（元）,实收金额（元）,交易状态"
                List<String> refundLogList = new ArrayList<>();
                refundLogList.add(orderLogRefund.getCreatedTime().toString());
                refundLogList.add(coreOrganInfo.getOrganId());
                refundLogList.add("");
                refundLogList.add("");
                refundLogList.add("");
                refundLogList.add(orderLogRefund.getOutRefundId());// 商户订单号
                refundLogList.add(orderLogRefund.getRefundId());
                refundLogList.add(orderLogRefund.getReason());
                refundLogList.add(orderLogRefund.getCurrency());
                // TODO 金额待调整
                refundLogList.add(orderLogRefund.getOrderSumAmt() == null ? "0.00" : orderLogRefund.getOrderSumAmt().toString());
                refundLogList.add(orderLogRefund.getGalleryFeeAmt() == null ? "0.00" : orderLogRefund.getGalleryFeeAmt().toString());
                refundLogList.add(orderLogRefund.getGalleryFeeAmt() == null ? "0.00" : orderLogRefund.getGalleryFeeAmt().toString());
                refundLogList.add(orderLogRefund.getGalleryFeeAmt() == null ? "0.00" : orderLogRefund.getGalleryFeeAmt().toString());
                refundLogList.add(orderLogRefund.getGalleryFeeAmt() == null ? "0.00" : orderLogRefund.getGalleryFeeAmt().toString());
                refundLogList.add("成功");
                list.add(refundLogList);
            }
            pageNo ++;
        }
        return list;
    }

}
