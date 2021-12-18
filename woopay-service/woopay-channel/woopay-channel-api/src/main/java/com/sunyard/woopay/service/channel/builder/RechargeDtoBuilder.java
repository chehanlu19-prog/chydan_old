package com.sunyard.woopay.service.channel.builder;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.service.channel.dto.request.RechargeDto;

import java.math.BigDecimal;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/18 12:37
 */
public class RechargeDtoBuilder extends RechargeDto {
    private RechargeDtoBuilder() {
        super();
    }

    public static RechargeDtoBuilder instance() {
        return new RechargeDtoBuilder();
    }

    public RechargeDto build() {
        return BeanUtils.copyProperties(this, RechargeDto.class);
    }

    public RechargeDtoBuilder txSN(String txSN) {
        this.setTxSN(txSN);
        return this;
    }

    public RechargeDtoBuilder userID(String userId) {
        this.setUserID(userId);
        return this;
    }

    public RechargeDtoBuilder amount(BigDecimal amount) {
        this.setAmount(amount.toString());
        return this;
    }

    public RechargeDtoBuilder pageURL(String pageURL) {
        this.setPageURL(pageURL);
        return this;
    }

    public RechargeDtoBuilder bankID(String bankID) {
        this.setBankID(bankID);
        return this;
    }

    public RechargeDtoBuilder bankAccountType(String bankAccountType) {
        this.setBankAccountType(bankAccountType);
        return this;
    }
}
