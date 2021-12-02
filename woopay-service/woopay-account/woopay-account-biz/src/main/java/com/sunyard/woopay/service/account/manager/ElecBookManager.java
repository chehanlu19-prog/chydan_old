package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.service.account.dto.req.ElecAcctQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecAcctQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookQueryRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author daoq.c
 * @description 电子账户账簿
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class ElecBookManager {

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 主体电子账户查询
     * @param reqDto
     * @return
     */
    public R queryAcctInfoMain(ElecAcctQueryReqDto reqDto){
        try {
            log.info("收到电子账户查询请求:{}", JSONUtil.toJsonStr(reqDto));
            // 参数校验
            reqDto.validateParam();

            // 查询主体账号信息
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, reqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, reqDto.getBlngSrcId())
                            .eq(AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
            log.info("查询主体电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                return R.failed("主体电子账户未开通");
            }
            ElecAcctQueryRespDto elecAcctQueryRespDto = new ElecAcctQueryRespDto();
            BeanUtils.copyProperties(acctInfoMain, elecAcctQueryRespDto);
            return R.ok(elecAcctQueryRespDto);

        } catch (Exception e) {
            log.error("查询主体电子账户，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 电子账簿查询
     * @param reqDto
     * @return
     */
    public R queryElecBook(ElecBookQueryReqDto reqDto){
        try {
            log.info("收到电子账簿查询请求:{}", JSONUtil.toJsonStr(reqDto));
            // 参数校验
            reqDto.validateParam();

            // 查询主体账号信息
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, reqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, reqDto.getBlngSrcId())
                            .eq(AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
            log.info("查询主体电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                return R.failed("主体电子账户未开通");
            }
            // 查询电子账簿
            List<AcctInfoElecBook> acctInfoElecBooks = acctInfoElecBookService.findAll(acctInfoMain.getAcctNo(), reqDto.getBookType());
            if(acctInfoElecBooks.isEmpty()){
                return R.failed("电子账簿未创建");
            }
            // 解析组装返回数据
            ElecBookQueryRespDto elecBookQueryRespDto = new ElecBookQueryRespDto();
            List<ElecBookQueryRespDto.ElecBook> elecBookList = new ArrayList<>();
            for(AcctInfoElecBook acctInfoElecBook : acctInfoElecBooks){
                ElecBookQueryRespDto.ElecBook elecBook = new ElecBookQueryRespDto.ElecBook();
                BeanUtils.copyProperties(acctInfoElecBook, elecBook);
                elecBookList.add(elecBook);
            }
            elecBookQueryRespDto.setElecBooks(elecBookList);
            return R.ok(elecBookQueryRespDto);

        } catch (Exception e) {
            log.error("查询电子账簿信息，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }


    /**
     * TODO 电子账簿批量查询
     * @param reqDto
     * @return
     */
    public R batchQueryElecBook(ElecBookQueryReqDto reqDto){
        try {
            log.info("收到电子账簿查询请求:{}", JSONUtil.toJsonStr(reqDto));

            return R.ok();
        } catch (Exception e) {
            log.error("查询电子账簿信息，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }


    /**
     * 创建电子账簿
     * @param elecBookReqDto
     * @return
     */
    private R createElecBook(ElecBookReqDto elecBookReqDto){
        try {
            log.info("收到电子账簿创建请求:{}", JSONUtil.toJsonStr(elecBookReqDto));
            elecBookReqDto.validateParam();

            //
            return R.ok();
        } catch (Exception e) {
            log.error("创建电子账簿，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
