package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.nacos.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.service.account.dto.req.*;
import com.sunyard.woopay.service.account.dto.resp.*;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
public class OpenElecBookManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 电子账户查询
     *
     * @param reqDto
     * @return
     */
    public R queryElecAcct(ElecAcctQueryReqDto reqDto) {
        try {
            log.info("收到电子账户查询请求:{}", JSONUtil.toJsonStr(reqDto));
            // 参数校验
            reqDto.validateParam();

            // 查询电子账号信息
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, reqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, reqDto.getBlngSrcId())
                            .eq(AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
            log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
            if (null == acctInfoMain) {
                return R.failed("未查询到电子账户记录！");
            }
            ElecAcctQueryRespDto elecAcctQueryRespDto = new ElecAcctQueryRespDto();
            BeanUtils.copyProperties(acctInfoMain, elecAcctQueryRespDto);
            return R.ok(elecAcctQueryRespDto);

        } catch (Exception e) {
            log.error("查询电子账户，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 电子账簿批量查询
     *
     * @param bookBatchQueryReqDto
     * @return
     */
    public R batchQueryElecBook(BookBatchQueryReqDto bookBatchQueryReqDto) {
        try {
            log.info("收到电子账簿查询请求:{}", JSONUtil.toJsonStr(bookBatchQueryReqDto));
            // 存放集合
            List<BookBatchQueryRespDto.ElecBookRespDto> elecBookRespDtoList = new ArrayList<>();
            BookBatchQueryRespDto bookBatchQueryRespDto = new BookBatchQueryRespDto();
            // 参数校验
            bookBatchQueryReqDto.validateParam();
            // 遍历批量查询参数
            for (BookBatchQueryReqDto.ElecBookReqDto elecBookReqDto : bookBatchQueryReqDto.getElecBookReqDtos()) {
                // 1、查询电子账户
                AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                        Wrappers.<AcctInfoMain>query().lambda()
                                .eq(AcctInfoMain::getBlngSrcTp, elecBookReqDto.getBlngSrcTp())
                                .eq(AcctInfoMain::getBlngSrcId, elecBookReqDto.getBlngSrcId())
                                .eq(AcctInfoMain::getGalleryId, elecBookReqDto.getGalleryId()));
                if (null == acctInfoMain) {
                    return R.failed("未查询到电子账户记录【"+elecBookReqDto+"】！");
                }
                /*if (!StringUtils.equals(acctInfoMain.getStatus(), AcctBookStatusEnum.NORMAL.getCode())) {
                    return R.failed("电子账户【"+acctInfoMain.getAcctNo()+"】状态非正常！");
                }*/
                // 2、查询电子账簿
                QueryWrapper queryWrapper = new QueryWrapper();
                queryWrapper.eq("acct_no", acctInfoMain.getAcctNo());
                if (StringUtils.isNotEmpty(elecBookReqDto.getBookType())) {
                    queryWrapper.eq("book_type", elecBookReqDto.getBookType());
                }
                List<AcctInfoElecBook> elecBooks = acctInfoElecBookService.list(queryWrapper);
                if (elecBooks.isEmpty()) {
                    return R.failed("未查询到电子账簿记录【"+elecBookReqDto+"】！");
                }
                for (AcctInfoElecBook acctInfoElecBook : elecBooks) {
                    /*if (!StringUtils.equals(acctInfoElecBook.getStatus(), AcctBookStatusEnum.NORMAL.getCode())) {
                        return R.failed("电子账簿【"+acctInfoElecBook.getBookNo()+"】状态非正常！");
                    }*/
                    // 转换应答DTO
                    BookBatchQueryRespDto.ElecBookRespDto elecBookRespDto = new BookBatchQueryRespDto.ElecBookRespDto();
                    BeanUtils.copyProperties(acctInfoElecBook, elecBookRespDto);
                    BeanUtils.copyProperties(acctInfoMain, elecBookRespDto);
                    elecBookRespDtoList.add(elecBookRespDto);
                }
            }
            // 应答返回
            bookBatchQueryRespDto.setElecBookRespDtos(elecBookRespDtoList);
            return R.ok(bookBatchQueryRespDto);

        } catch (Exception e) {
            log.error("查询电子账簿信息，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 电子账簿查询
     *
     * @param reqDto
     * @return
     */
    public R queryElecBook(ElecBookBatchQueryReqDto reqDto) {
        try {
            log.info("收到电子账簿查询请求:{}", JSONUtil.toJsonStr(reqDto));
            // 参数校验
            reqDto.validateParam();
            // 查询电子账户
            List<AcctInfoMain> acctInfoMainList = acctInfoMainService.list(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, reqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, reqDto.getBlngSrcId())
                            .eq(StringUtils.isNotEmpty(reqDto.getGalleryId()), AcctInfoMain::getGalleryId, reqDto.getGalleryId()));
            log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMainList));
            if (acctInfoMainList.size() <= 0) {
                return R.failed("未查询到电子账户记录【"+reqDto+"】！");
            }
            // 查询电子账簿
            ElecBookBatchQueryRespDto elecBookBatchQueryRespDto = new ElecBookBatchQueryRespDto();
            List<ElecBookBatchQueryRespDto.ElecBook> elecBookList = new ArrayList<>();
            for (AcctInfoMain acctInfoMain : acctInfoMainList) {
                // 查询电子账簿
                List<AcctInfoElecBook> acctInfoElecBooks = acctInfoElecBookService.findAll(acctInfoMain.getAcctNo(), reqDto.getBookType());
                if (acctInfoElecBooks.isEmpty()) {
                    return R.failed("未查询到电子账簿记录【"+reqDto+"】！");
                }
                // 解析组装返回数据
                for (AcctInfoElecBook acctInfoElecBook : acctInfoElecBooks) {
                    // 查询电子账户
                    ElecBookBatchQueryRespDto.ElecBook elecBook = new ElecBookBatchQueryRespDto.ElecBook();
                    BeanUtils.copyProperties(acctInfoElecBook, elecBook);
                    BeanUtils.copyProperties(acctInfoMain, elecBook);
                    elecBookList.add(elecBook);
                }
            }
            elecBookBatchQueryRespDto.setElecBooks(elecBookList);
            return R.ok(elecBookBatchQueryRespDto);

        } catch (Exception e) {
            log.error("查询电子账簿信息，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 根据账簿号，查询电子账簿
     *
     * @param bookNo
     * @return
     */
    public R queryByBookNo(String bookNo) {
        try {
            log.info("根查询电子账簿，bookNo：{}", bookNo);
            // 查询电子账簿
            AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.getById(bookNo);
            if (null == acctInfoElecBook) {
                return R.failed("未查询到电子账簿记录！");
            }
            // 查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.getById(acctInfoElecBook.getAcctNo());
            if (null == acctInfoMain) {
                return R.failed("未查询到电子账户记录！");
            }
            // 解析组装返回数据
            ElecBookQueryRespDto elecBookBatchQueryRespDto = new ElecBookQueryRespDto();
            BeanUtils.copyProperties(acctInfoElecBook, elecBookBatchQueryRespDto);
            BeanUtils.copyProperties(acctInfoMain, elecBookBatchQueryRespDto);
            return R.ok(elecBookBatchQueryRespDto);
        } catch (Exception e) {
            log.error("查询电子账簿信息，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 创建电子账簿
     *
     * @param elecBookCreateReqDto
     * @return
     */
    public R createElecBook(ElecBookCreateReqDto elecBookCreateReqDto) {
        try {
            log.info("收到电子账簿创建请求:{}", JSONUtil.toJsonStr(elecBookCreateReqDto));
            elecBookCreateReqDto.validateParam();

            // 查询电子账户信息
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda().eq(AcctInfoMain::getAcctNo, elecBookCreateReqDto.getAcctNo()));
            log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
            if (null == acctInfoMain) {
                return R.failed("未查询到电子账户【"+elecBookCreateReqDto.getAcctNo()+"】记录！");
            }
            // 校验电子账簿是否已经完成创建
            List<AcctInfoElecBook> acctInfoElecBooks = acctInfoElecBookService.list(
                    Wrappers.<AcctInfoElecBook>query().lambda()
                            .eq(AcctInfoElecBook::getAcctNo, elecBookCreateReqDto.getAcctNo()));
            for (AcctInfoElecBook elecBook : acctInfoElecBooks) {
                // 01-收款账簿，02-退款备付金账簿，03-营销账簿，04-服务费账簿，05-资金账簿
                if (StringUtils.equals(elecBook.getBookType(), elecBookCreateReqDto.getBookType())
                        && (StringUtils.equals(elecBook.getBookType(), "01") || StringUtils.equals(elecBook.getBookType(), "02") ||
                        StringUtils.equals(elecBook.getBookType(), "03") || StringUtils.equals(elecBook.getBookType(), "04") ||
                        StringUtils.equals(elecBook.getBookType(), "05"))){
                    return R.failed("电子账簿已创建，不可重复创建！");
                }
            }
            // 创建电子账簿
            AcctInfoElecBook acctInfoElecBook = new AcctInfoElecBook();
            BeanUtils.copyProperties(elecBookCreateReqDto, acctInfoElecBook);
            acctInfoElecBook.setBookNo(sequence.nextNo());
            Boolean status = acctInfoElecBookService.insert(acctInfoElecBook);
            if (!status) {
                return R.failed("电子账簿创建失败！");
            }
            // 处理应答回执数据
            ElecBookCreateRespDto createRespDto = new ElecBookCreateRespDto();
            BeanUtils.copyProperties(elecBookCreateReqDto, createRespDto);
            createRespDto.setBookNo(acctInfoElecBook.getBookNo());
            return R.ok(createRespDto);

        } catch (Exception e) {
            log.error("创建电子账簿，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * @param acctNo
     * @param bookType
     * @return
     */
    public ElecBookPo queryElecBook(String acctNo, String bookType) {
        return acctInfoElecBookService.queryElecBook(acctNo, bookType);
    }


    /**
     * 查询电子账簿
     * @param bookQueryReqDto
     * @return
     */
    public R<BookQueryRespDto> findElecBook(BookQueryReqDto bookQueryReqDto) {
        try {
            log.info("查询电子账簿，参数：{}", bookQueryReqDto);
            // 参数校验
            bookQueryReqDto.validateParam();
            // 查询电子账户
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("blng_src_id", bookQueryReqDto.getBlngSrcId());
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(queryWrapper);
            if (null == acctInfoMain) {
                return R.failed("未查询到电子账户记录！");
            }
            // 查询电子账簿
            AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(), bookQueryReqDto.getBookType());
            if (null == acctInfoElecBook) {
                return R.failed("未查询到电子账簿记录！");
            }
            // 解析组装返回数据
            BookQueryRespDto bookQueryRespDto = new BookQueryRespDto();
            BeanUtils.copyProperties(acctInfoMain, bookQueryRespDto);
            BeanUtils.copyProperties(acctInfoElecBook, bookQueryRespDto);
            return R.ok(bookQueryRespDto);
        } catch (Exception e) {
            log.error("查询电子账簿信息，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
    }
}
