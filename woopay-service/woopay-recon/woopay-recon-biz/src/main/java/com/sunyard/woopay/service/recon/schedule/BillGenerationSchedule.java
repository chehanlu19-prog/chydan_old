package com.sunyard.woopay.service.recon.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconFileEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.recon.service.ReconService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author daoq.c
 * @description 对账文件
 * @createTime 2021/12/18 10:10
 */
@Slf4j
@Service
public class BillGenerationSchedule {

    @Autowired
    private CoreFeign coreFeign;

    @Autowired
    @Qualifier
    private Map<String, ReconService> reconServiceMap;

    /**
     * 对账文件生成任务
     * @param executeParams
     */
    @XxlJob("BillGenerationHandler")
    public void billGenerationHandler(String executeParams){
        // 获取对账日 T+1
        String reconDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);

        // TODO 预留，根据对账任务结果生成对账单文件，暂未实现，目前只查询机构数据来触发
        R<List<CoreOrganInfo>> result = coreFeign.queryCoreOrganInfos(SecurityConstants.FROM_IN);
        if(result.isFail()){
            log.error("机构信息查询失败！！！");
            return;
        }
        // TODO 目前就一个通道，后续都是通过对账任务结果自动读取
        String galleryId = "517796156869181440";
        for (CoreOrganInfo coreOrganInfo : result.getData()) {
            for(ReconFileEnum reconFileEnum : ReconFileEnum.getList().values()){
                ReconService reconService = reconServiceMap.get(reconFileEnum.getCode());
                if(reconService == null){
                    continue;
                }
                reconService.execute(coreOrganInfo, galleryId, reconDate);
            }
        }
    }
}
