package com.sunyard.woopay.service.recon.service.impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconFileEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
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
@Service("01")
@Qualifier
public class ReconPayServiceImpl implements ReconService{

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
     * 支付对账单文件
     * @param coreOrganInfo
     * @param reconDate
     */
    @Async
    @Override
    public void execute(CoreOrganInfo coreOrganInfo, String reconDate) {
        File tempfile = null;
        try {
            // 下载对账单数据
            List<List<String>> exportData = handlerPayOrdLogs(coreOrganInfo, reconDate);
            if(exportData.isEmpty()){
                return;
            }
            // 生成对账单文件
            String fileTempPath = new StringBuffer(billFilePutPath).toString();
            File fileFolder = new File(fileTempPath);
            if (!fileFolder.exists()) {
                fileFolder.mkdir();
            }
            String fileName = coreOrganInfo.getOrganId() + "_" + reconDate + "_业务明细.csv";
            // TODO 从配置文件获取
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
            log.error("生成对账单（支付）文件，执行异常失败！！！", e);
        } finally {
            // 删除临时文件
            if(null != tempfile){
                tempfile.deleteOnExit();
            }
        }
    }

    /**
     * 批量处理支付订单数据
     * @param organtId
     * @param reconDate
     * @return
     */
    public List<List<String>> handlerPayOrdLogs(CoreOrganInfo coreOrganInfo, String reconDate) {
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
            // 执行查询
            R<List<OrderLogPay>> result = woopayOrderFeign.payOrderReconQuery(pageQueryRecon, SecurityConstants.FROM_IN);
            if(result.getCode() == 1){
                throw new RuntimeException("获取平台支付对账订单失败");
            }
            if(result.getData().size() == 0){
                pageQuery = false;
            }
            // 组装账单明细
            for(OrderLogPay orderLogPay : result.getData()){
                // "交易时间,商户号,业务渠道,业务场景,业务类型,商户订单号,平台订单号,订单标题,币种,总金额（元）,平台手续费（元）,通道手续费（元）,退款备付金（元）,实收金额（元）,交易状态"
                List<String> mchOrdLogList = new ArrayList<>();
                mchOrdLogList.add(orderLogPay.getCreatedTime().toString());
                mchOrdLogList.add(coreOrganInfo.getOrganId());
                mchOrdLogList.add(orderLogPay.getBizChannel());
                mchOrdLogList.add(orderLogPay.getBizScenes());
                mchOrdLogList.add(orderLogPay.getBizType());
                mchOrdLogList.add(orderLogPay.getOutOrderId());
                mchOrdLogList.add(orderLogPay.getOrderId());
                mchOrdLogList.add(orderLogPay.getSubject());
                mchOrdLogList.add(orderLogPay.getCurrency());
                mchOrdLogList.add(orderLogPay.getOrderSumAmt() == null ? "0.00" : orderLogPay.getOrderSumAmt().toString());
                mchOrdLogList.add(orderLogPay.getPlatFeeAmt() == null ? "0.00" : orderLogPay.getPlatFeeAmt().toString());
                mchOrdLogList.add(orderLogPay.getGalleryFeeAmt() == null ? "0.00" : orderLogPay.getGalleryFeeAmt().toString());
                mchOrdLogList.add(orderLogPay.getRefundPreAmt() == null ? "0.00" : orderLogPay.getRefundPreAmt().toString());
                mchOrdLogList.add(orderLogPay.getPayAmt() == null ? "0.00" : orderLogPay.getPayAmt().toString());
                mchOrdLogList.add("成功");
                list.add(mchOrdLogList);
            }
            pageNo ++;
        }
        return list;
    }

}
