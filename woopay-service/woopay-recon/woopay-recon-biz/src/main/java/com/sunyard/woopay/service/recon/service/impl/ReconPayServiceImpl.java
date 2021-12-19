package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.FileUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.ReconFile;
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
@Service
@Qualifier("01")
public class ReconPayServiceImpl implements ReconService{

    @Value("${billFilePutPath}")
    private String billFilePutPath;

    @Autowired
    private OssService ossService;

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    private ReconFileService reconFileService;

    @Async
    @Override
    public void execute(String organtId, String reconDate) {
        try {

            // 下载对账单数据
            List<List<String>> exportData = handlerPayOrdLogs(organtId, reconDate);

            // 生成对账单文件
            log.info("预清空删除对账单文件存放临时目录：{}", billFilePutPath);
            FileUtils.deleteDir(billFilePutPath);
            String fileTempPath = new StringBuffer(billFilePutPath).toString();
            File fileFolder = new File(fileTempPath);
            if (!fileFolder.exists()) {
                fileFolder.mkdir();
            }
            String fileName = organtId + "_" + reconDate + "_业务明细.csv";
            String titles = "交易时间,商户号,业务渠道,业务场景,业务类型,商户订单号,平台订单号,订单标题,币种,总金额（元）,平台手续费（元）,通道手续费（元）,退款备付金（元）,实收金额（元）,交易状态";
            File file = FileCsvUtil.createCsvFile(exportData, fileTempPath, fileName, titles, reconDate, organtId);

            // 上传文件服务器
            boolean flag = ossService.upload(fileName, file);
            if(! flag){
                throw new RuntimeException("对账文件上传文件服务器失败！");
            }

            // 保存对账单生成记录
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("", "");
            queryWrapper.eq("", "");
            queryWrapper.eq("", "");
            queryWrapper.eq("", "");
            ReconFile reconFile = reconFileService.getOne(queryWrapper);
            if(null != reconFile){

            }

        } catch (Exception e) {
            log.error("生成对账单文件，执行异常失败！！！", e);
        }
    }

    /**
     * TODO 分页查询实现
     * 处理支付订单数据
     * @param organtId
     * @param reconDate
     * @return
     */
    public List<List<String>> handlerPayOrdLogs(String organtId, String reconDate) {
        int pageSize = 0;
        Boolean pageQuery = true;
        List<List<String>> list = new ArrayList<>();
        while (pageQuery) {
            // 查询参数
            OrderReconQueryReqDto pageQueryRecon = new OrderReconQueryReqDto();
            pageQueryRecon.setMerchantId(organtId);
            pageQueryRecon.setReconDate(reconDate);
            pageQueryRecon.setPageNo(1000);
            pageQueryRecon.setPageSize(pageSize);
            // 执行查询
            R<List<OrderLogPay>> result = woopayOrderFeign.payOrderReconQuery(pageQueryRecon, SecurityConstants.FROM_IN);
            if(result.getCode() == 1 || null == result.getData()){
                throw new RuntimeException("获取平台支付对账订单失败");
            }
            // 组装账单明细
            for(OrderLogPay orderLogPay : result.getData()){
                // "交易时间,商户号,业务渠道,业务场景,业务类型,商户订单号,平台订单号,订单标题,币种,总金额（元）,平台手续费（元）,通道手续费（元）,退款备付金（元）,实收金额（元）,交易状态"
                List<String> mchOrdLogList = new ArrayList<>();
//                mchOrdLogList.add(orderLogPay.getCreatedTime().format());
                mchOrdLogList.add(organtId);
                mchOrdLogList.add(orderLogPay.getBizChannel());
                mchOrdLogList.add(orderLogPay.getBizScenes());
                mchOrdLogList.add(orderLogPay.getBizType());
                mchOrdLogList.add(orderLogPay.getOutOrderId());
                mchOrdLogList.add(orderLogPay.getOrderId());
                mchOrdLogList.add(orderLogPay.getSubject());
                mchOrdLogList.add(orderLogPay.getCurrency());
                mchOrdLogList.add(orderLogPay.getOrderSumAmt().toString());
                mchOrdLogList.add(orderLogPay.getPlatFeeAmt().toString());
                mchOrdLogList.add(orderLogPay.getGalleryFeeAmt().toString());
                mchOrdLogList.add(orderLogPay.getRefundPreAmt().toString());
                mchOrdLogList.add(orderLogPay.getPayAmt().toString());
                mchOrdLogList.add("成功");
                list.add(mchOrdLogList);
            }
        }
        return list;
    }

}
