package com.sunyard.woopay.service.account.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.service.BoaAcctOrderDataService;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 待对账订单数据
 * @Author : daoq.c
 * @Date : 2021/5/12 14:25
 * @Version : 1.0
 */
@RestController
@AllArgsConstructor
@RequestMapping("/boa" )
public class BoaAcctOrderController {

    @Autowired
    private BoaAcctOrderDataService boaAcctOrderDataService;

    /**
     * 查询担保交易总记录数
     * @param boaDate
     * @param bizSysId
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "查询担保支付交易总记录笔数", notes = "支付记账")
    @PostMapping("/countBoaAcctConsume" )
    public R countBoaAcctConsume(@RequestParam(value = "boaDate") String boaDate,
                                 @RequestParam(value = "bizSysId") String bizSysId) {
        return R.ok(boaAcctOrderDataService.countBoaAcctConsume(boaDate, bizSysId));
    }

    /**
     * 分页查询担保交易
     * @param boaDate
     * @param bizSysId
     * @param pageSize
     * @param startIndex
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "分页查询担保支付交易", notes = "支付记账")
    @PostMapping("/pageQueryBoaAcctConsume" )
    public R pageQueryBoaAcctConsume(@RequestParam(value = "boaDate") String boaDate,
                                     @RequestParam(value = "bizSysId") String bizSysId,
                                     @RequestParam(value = "pageSize") int pageSize,
                                     @RequestParam(value = "startIndex") int startIndex) {
        return R.ok(boaAcctOrderDataService.pageQueryBoaAcctConsume(pageSize, startIndex, boaDate, bizSysId));
    }


    /**
     * 查询即时到账交易总记录数
     * @param boaDate
     * @param bizSysId
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "查询即时到账交易总记录笔数", notes = "支付记账")
    @PostMapping("/countBoaAcctRecharge" )
    public R countBoaAcctRecharge(@RequestParam(value = "boaDate") String boaDate,
                                  @RequestParam(value = "bizSysId") String bizSysId) {
        return R.ok(boaAcctOrderDataService.countBoaAcctRecharge(boaDate, bizSysId));
    }

    /**
     * 分页查询即时到账交易
     * @param boaDate
     * @param bizSysId
     * @param pageSize
     * @param startIndex
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "分页查询即时到账交易", notes = "支付记账")
    @PostMapping("/pageQueryBoaAcctRecharge" )
    public R pageQueryBoaAcctRecharge(@RequestParam(value = "boaDate") String boaDate,
                                      @RequestParam(value = "bizSysId") String bizSysId,
                                      @RequestParam(value = "pageSize") int pageSize,
                                      @RequestParam(value = "startIndex") int startIndex) {
        return R.ok(boaAcctOrderDataService.pageQueryBoaAcctRecharge(pageSize, startIndex, boaDate, bizSysId));
    }


    /**
     * 查询担保支付下账总记录笔数
     * @param boaDate
     * @param bizSysId
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "查询担保支付下账总记录笔数", notes = "退款下账")
    @PostMapping("/countBoaAcctRefundConsume" )
    public R countBoaAcctRefundConsume(@RequestParam(value = "boaDate") String boaDate,
                                       @RequestParam(value = "bizSysId") String bizSysId) {
        return R.ok(boaAcctOrderDataService.countBoaAcctRefundConsume(boaDate, bizSysId));
    }

    /**
     * 分页查询担保支付交易下账记录
     * @param boaDate
     * @param bizSysId
     * @param pageSize
     * @param startIndex
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "分页查询担保支付交易下账", notes = "退款下账")
    @PostMapping("/pageQueryBoaAcctRefundConsume" )
    public R pageQueryBoaAcctRefundConsume(@RequestParam(value = "boaDate") String boaDate,
                                           @RequestParam(value = "bizSysId") String bizSysId,
                                           @RequestParam(value = "pageSize") int pageSize,
                                           @RequestParam(value = "startIndex") int startIndex) {
        return R.ok(boaAcctOrderDataService.pageQueryBoaAcctRefundConsume(pageSize, startIndex, boaDate, bizSysId));
    }

    /**
     * 查询即时到账交易下账总记录笔数
     * @param boaDate
     * @param bizSysId
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "查询即时到账交易下账总记录笔数", notes = "退款下账")
    @PostMapping("/countBoaAcctRefundRecharge" )
    public R countBoaAcctRefundRecharge(@RequestParam(value = "boaDate") String boaDate,
                                        @RequestParam(value = "bizSysId") String bizSysId) {
        return R.ok(boaAcctOrderDataService.countBoaAcctRefundRecharge(boaDate, bizSysId));
    }

    /**
     * 分页查询即时到账交易下账记录
     * @param boaDate
     * @param bizSysId
     * @param pageSize
     * @param startIndex
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "分页查询即时到账交易下账", notes = "退款下账")
    @PostMapping("/pageQueryBoaAcctRefundRecharge" )
    public R pageQueryBoaAcctRefundRecharge(@RequestParam(value = "boaDate") String boaDate,
                                            @RequestParam(value = "bizSysId") String bizSysId,
                                            @RequestParam(value = "pageSize") int pageSize,
                                            @RequestParam(value = "startIndex") int startIndex) {
        return R.ok(boaAcctOrderDataService.pageQueryBoaAcctRefundRecharge(pageSize, startIndex, boaDate, bizSysId));
    }
}
