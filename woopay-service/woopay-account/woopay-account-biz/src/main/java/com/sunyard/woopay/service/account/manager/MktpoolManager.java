//package com.sunyard.woopay.service.account.manager;
//
//import cn.hutool.json.JSONUtil;
//import com.alibaba.nacos.common.utils.StringUtils;
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.core.toolkit.Wrappers;
//import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
//import com.sunyard.woopay.common.core.util.BeanUtils;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.core.util.enums.RespCode;
//import com.sunyard.woopay.data.entity.AcctInfoElecBook;
//import com.sunyard.woopay.data.entity.AcctInfoMain;
//import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
//import com.sunyard.woopay.service.account.dto.req.MktPoolReqDto;
//import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
//import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
//import com.sunyard.woopay.service.account.service.AcctInfoMainService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.autoconfigure.klock.annotation.Klock;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @author ：hwx
// * @date ：Created in 2022/4/27 17:02
// * @description：营销池控制
// * @modified By：
// * @version: 1.0
// */
//
//@Slf4j
//@Service
//public class MktpoolManager {
//
//    @Autowired
//    private AcctInfoElecBookService acctInfoElecBookService;
//
//    @Autowired
//    private AcctInfoMainService acctInfoMainService;
//
//    @Klock(keys = {"#reqDto.organId"})
//    public R applyAndAppendMkt(MktPoolReqDto reqDto) {
//        try {
//            log.info("收到营销池资金申请/追加请求:{}", JSONUtil.toJsonStr(reqDto));
//            // 查询机构账户
//            QueryWrapper<AcctInfoMain> queryWrapperMain=new QueryWrapper<>();
//            queryWrapperMain.eq("blng_src_Id",reqDto.getOrganId());
//            AcctInfoMain acctInfoMain=acctInfoMainService.getOne(queryWrapperMain);
//            if(null==acctInfoMain){
//                log.info("未查询到电子账户记录【"+reqDto+"】！");
//                return R.failed("未查询到电子账户记录【"+reqDto+"】！");
//            }
//            AcctInfoElecBook acctInfoElecBook=acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(), AcctBookTypeEnum.MKT_BOOK.getCode());
//            if(null==acctInfoElecBook){
//                log.info("未查询到电子账簿记录【"+reqDto+"】！");
//                return R.failed("未查询到电子账簿记录【"+reqDto+"】！");
//            }
//            Boolean flag=false;
//            String msg="";
//            if("1".equals(reqDto.getMktType())){
//                //营销池资金申请
//                log.info("营销账簿可用余额【{}】,冻结余额【{}】",acctInfoElecBook.getUsableAmt(),acctInfoElecBook.getFreezeAmt());
//                flag=transfer(acctInfoElecBook,reqDto.getApplyAmount());
//                msg="apply";
//            }else if("2".equals(reqDto.getMktType())){
//                //营销池资金追加
//                log.info("营销账簿可用余额【{}】,冻结余额【{}】",acctInfoElecBook.getUsableAmt(),acctInfoElecBook.getFreezeAmt());
//                flag=transfer(acctInfoElecBook,reqDto.getAppendAmount());
//                msg="append";
//            }else {
//                //
//            }
//            if(!flag){
//               return R.failed(msg);
//            }
//            return R.ok();
//        } catch (Exception e) {
//            log.error("营销池资金申请/追加，处理异常失败！！！", e);
//            return R.failed(RespCode.FAIL.value(), e.getMessage());
//        }
//    }
//
//    /**
//     * 营销账簿资金划转
//     */
//    private Boolean transfer(AcctInfoElecBook acctInfoElecBook, BigDecimal amount){
//        if(acctInfoElecBook.getUsableAmt().compareTo(amount)==-1){
//            return false;
//        }
//        return acctInfoElecBookService.quotaChangeByElecFreeze(acctInfoElecBook.getBookNo(),amount);
//
//    }
//
//    @Klock(keys = {"#reqDto.organId"})
//    public R releaseMkt(MktPoolReqDto reqDto){
//        try {
//            log.info("收到营销池资金释放请求:{}", JSONUtil.toJsonStr(reqDto));
//            // 查询机构账户
//            QueryWrapper<AcctInfoMain> queryWrapperMain=new QueryWrapper<>();
//            queryWrapperMain.eq("blng_src_Id",reqDto.getOrganId());
//            AcctInfoMain acctInfoMain=acctInfoMainService.getOne(queryWrapperMain);
//            if(null==acctInfoMain){
//                log.info("未查询到电子账户记录【"+reqDto+"】！");
//                return R.failed("未查询到电子账户记录【"+reqDto+"】！");
//            }
//            AcctInfoElecBook acctInfoElecBook=acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(), AcctBookTypeEnum.MKT_BOOK.getCode());
//            if(null==acctInfoElecBook){
//                log.info("未查询到电子账簿记录【"+reqDto+"】！");
//                return R.failed("未查询到电子账簿记录【"+reqDto+"】！");
//            }
//            Boolean flag=false;
//            String msg="release";
//            flag=release(acctInfoElecBook,reqDto.getReleaseAmount());
//            if(!flag){
//                log.info("营销账簿可用余额【{}】,冻结余额【{}】",acctInfoElecBook.getUsableAmt(),acctInfoElecBook.getFreezeAmt());
//                return R.failed(msg);
//            }
//            return R.ok();
//        } catch (Exception e) {
//            log.error("营销池资金申请/追加，处理异常失败！！！", e);
//            return R.failed(RespCode.FAIL.value(), e.getMessage());
//        }
//    }
//
//    private Boolean release(AcctInfoElecBook acctInfoElecBook, BigDecimal amount){
//        if(acctInfoElecBook.getFreezeAmt().compareTo(amount)==-1){
//            return false;
//        }
//        return acctInfoElecBookService.releaseAmount(acctInfoElecBook.getBookNo(),amount);
//
//    }
//
//}
