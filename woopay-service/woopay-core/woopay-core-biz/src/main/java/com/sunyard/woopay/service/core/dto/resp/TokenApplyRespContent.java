package com.sunyard.woopay.service.core.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/5 12:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenApplyRespContent {

    /**
     * 返回token
     */
    private String token;
}
