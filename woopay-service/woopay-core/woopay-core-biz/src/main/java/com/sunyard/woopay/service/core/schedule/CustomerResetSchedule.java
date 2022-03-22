package com.sunyard.woopay.service.core.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ：hwx
 * @date ：Created in 2022/3/14 20:19
 * @description：客户实名/人脸失败次数重置定时任务
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@Service
@AllArgsConstructor
public class CustomerResetSchedule {

    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

    @XxlJob("resetCustomerFailAuthNum")
    public void resetCustomerFailAuthNum(){
        log.info("客户实名/人脸失败次数重置定时任务-------------开始");
        //筛选出有错误次数的
        List<CoreCustomerInf> list=coreCustomerInfMapper.listFailNum();
        log.info("失败次数待重置的客户信息数量：{}",list.size());
        if(list.size()>0){
            coreCustomerInfMapper.updateBatch(list);
        }
        log.info("客户实名/人脸失败次数重置定时任务-------------结束");
    }
}
