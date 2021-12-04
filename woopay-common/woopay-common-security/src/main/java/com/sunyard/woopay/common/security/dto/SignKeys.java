package com.sunyard.woopay.common.security.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/4 10:50
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignKeys {

    private String key;

    private String organPrivateKey;

    private String organPublicKey;

    private String sysPrivateKey;

    private String sysPublicKey;
}
