package com.sunyard.woopay.service.order.account.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.mapper.AcctLogTradeMapper;
import com.sunyard.woopay.service.order.account.service.AcctSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分账
 *
 * @author daoq.c
 * @date 2021-12-9 10:23:16
 */
@Slf4j
@Service
public class AcctSplitServiceImpl implements AcctSplitService {

    @Autowired
    private AcctInfoMainMapper acctInfoMainMapper;

    @Autowired
    private AcctInfoElecBookMapper acctInfoElecBookMapper;

    @Autowired
    private AcctLogTradeMapper acctLogTradeMapper;

    @Override
    @Transactional
    public void spilt(List<AcctLogTrade> acctLogTradeList,
                      List<AcctInfoMain> inMainList, List<AcctInfoMain> outMainList,
                      List<AcctInfoElecBook> inBookList, List<AcctInfoElecBook> outBookList) {
        log.info("登记更新分账数据 acctLogTrade：{}，inMainList：{}，outMainList：{}，inBookList：{}，outBookList：{}",
                JSONUtil.toJsonStr(acctLogTradeList),JSONUtil.toJsonStr(inMainList),
                JSONUtil.toJsonStr(outMainList),JSONUtil.toJsonStr(inBookList),JSONUtil.toJsonStr(outBookList));
        acctInfoMainMapper.updateUsableAmtIn(inMainList);
        acctInfoMainMapper.updateUsableAmtOut(outMainList);
//        acctInfoElecBookMapper.updateUsableAmtIn(inBookList);
//        acctInfoElecBookMapper.updateUsableAmtOut(outBookList);

		String trxScenes = acctLogTradeList.get(0).getTrxScenes();
        //遍历区分营销账簿单独处理 平台账簿划转出营销的可用余额里面出-xiangli
        for(int i=0;i<inBookList.size();i++){
            if(AcctBookTypeEnum.MKT_BOOK.getCode().equals(inBookList.get(i).getBookType())
					&& !AcctTrxScenesEnum.INNER_SPLIT.getCode().equals(trxScenes)){
                acctInfoElecBookMapper.updateFreeAmtIn(inBookList.get(i));
                inBookList.remove(i);
            }
        }
        if(inBookList.size()>0){
            acctInfoElecBookMapper.updateUsableAmtIn(inBookList);
        }
        //遍历区分营销账簿单独处理 平台账簿划转出营销的可用余额里面出-xiangli
        for(int i=0;i<outBookList.size();i++){
            if(AcctBookTypeEnum.MKT_BOOK.getCode().equals(outBookList.get(i).getBookType())
					&& !AcctTrxScenesEnum.INNER_SPLIT.getCode().equals(trxScenes)){
                acctInfoElecBookMapper.updateFreeAmtOut(outBookList.get(i));
                outBookList.remove(i);
            }
        }
        if(outBookList.size()>0){
            acctInfoElecBookMapper.updateUsableAmtOut(outBookList);
        }
        LocalDateTime currentTime = LocalDateTime.now();
        for(AcctLogTrade acctLogTrade : acctLogTradeList){
            acctLogTrade.setAcctDate(DateUtils.getDate());
            acctLogTrade.setCreatedTime(currentTime);
            acctLogTrade.setUpdatedTime(currentTime);
        }
        acctLogTradeMapper.insertBatchSomeColumn(acctLogTradeList);
    }
}
