package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.CustFirstOrderReq;
import com.kuye.chydan.service.core.dto.resp.CustFirstOrderResp;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.CoreCustFirstOrderLog;
import com.sunyard.woopay.data.mapper.CoreCustFirstOrderLogMapper;
import com.sunyard.woopay.service.core.service.CoreCustFirstOrderLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ：hwx
 * @date ：Created in 2022/10/26 11:10
 * @description：
 * @modified By：
 * @version:
 */
@Service
@Slf4j
public class CoreCustFirstOrderLogServiceImpl extends ServiceImpl<CoreCustFirstOrderLogMapper, CoreCustFirstOrderLog> implements CoreCustFirstOrderLogService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public SingleResponse<CustFirstOrderResp> custFirstOrderQuery(CustFirstOrderReq req) {
        CustFirstOrderResp custFirstOrderResp=new CustFirstOrderResp();
        QueryWrapper<CoreCustFirstOrderLog> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("customer_id",req.getCustomerId());
        List<CoreCustFirstOrderLog> listPlat=baseMapper.selectList(queryWrapper);
        queryWrapper.eq("merchant_id",req.getMerchantId());
        List<CoreCustFirstOrderLog> listMch=baseMapper.selectList(queryWrapper);
        custFirstOrderResp.setCustomerId(req.getCustomerId());
        custFirstOrderResp.setMerchantId(req.getMerchantId());
        if(listMch.size()==0){
            custFirstOrderResp.setCustMchType("NEW");
            //记录订单
            createLog(req);
        }else {
            Boolean flag=true;
            for(CoreCustFirstOrderLog log:listMch){
                if(log.getOrderType().equals(req.getOrderType())){
                    flag=false;
                }
            }
            if(flag){
                createLog(req);
            }
            custFirstOrderResp.setCustMchType("OLD");
        }
        if(listPlat.size()==0){
            custFirstOrderResp.setCustPlatType("NEW_CUST");
            return SingleResponse.buildSuccess(custFirstOrderResp);
        }
        for(CoreCustFirstOrderLog orderLog:listPlat){
          if(orderLog.getOrderType().equals("CHYDAN_PAY")){
              custFirstOrderResp.setCustomerId(orderLog.getCustomerId());
              custFirstOrderResp.setCustPlatType("OLD_CUST");
              break;
          }else if(orderLog.getOrderType().equals("CHYDAN_PAY")){
             custFirstOrderResp.setCustPlatType("NEW_CUST_FOUR");
          }
        }
        return SingleResponse.buildSuccess(custFirstOrderResp);
    }

    public Boolean createLog(CustFirstOrderReq req){
        CoreCustFirstOrderLog coreCustFirstOrderLog=new CoreCustFirstOrderLog();
        BeanUtils.copyProperties(req,coreCustFirstOrderLog);
        coreCustFirstOrderLog.setCreatedTime(LocalDateTime.now());
        coreCustFirstOrderLog.setUpdatedTime(LocalDateTime.now());
        return SqlHelper.retBool(baseMapper.insert(coreCustFirstOrderLog));
    }
}
