package com.sunyard.woopay.common.security.service.Impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.dto.SignKeys;
import com.sunyard.woopay.common.security.service.SignService;
import com.sunyard.woopay.common.security.util.RsaUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * @Description 签名服务实现
 * @Author zhangxin
 * @Date 2020/3/31 16:47
 * @Version 1.0
 */
@Slf4j
@Service("signServiceRSA")
public class SignServiceRSAImpl implements SignService {

    public boolean validateSign(JSONObject request, String signKey, String publicKey) {
        String sign = (String) request.get(signKey);
        request.remove(signKey);
        String signData = this.getSignData(request);
        log.info("验证签名数据:{}", signData);
        return RsaUtils.verify(signData, sign, publicKey);
    }

    private String getSignData(JSONObject data) {
        Map<String, Object> map = new HashMap<>();
        for (Map.Entry entry : data.entrySet()) {
            if (entry.getValue() instanceof String) {
                map.put((String) entry.getKey(), ((String) entry.getValue()).trim());
            } else if (entry.getValue() instanceof BigDecimal) {
                map.put((String) entry.getKey(), entry.getValue());
            } else if (entry.getValue() instanceof Integer) {
                map.put((String) entry.getKey(), entry.getValue());
            } else if (entry.getValue() instanceof JSONObject) {
                String jsonString = getSignData((JSONObject) entry.getValue());
                if (StringUtils.isEmpty(jsonString)) {
                    continue;
                }
                map.put((String) entry.getKey(), jsonString);
            } else if (entry.getValue() instanceof JSONArray) {
                JSONArray jsonArray = (JSONArray) entry.getValue();
                Map<String, String> listMap = new HashMap<>();
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject jsonObject = (JSONObject) jsonArray.get(i);
                    String jsonString = getSignData(jsonObject);
                    if (StringUtils.isNotEmpty(jsonString)) {
                        listMap.put(getSignData(jsonObject), jsonString);
                    }
                }
                if (listMap.size() == 0) {
                    continue;
                }
                TreeMap<String, String> listTreeMap = new TreeMap(listMap);
                StringBuilder sb = new StringBuilder();
                for (String listObject : listTreeMap.keySet()) {
                    sb.append(listObject).append(",");
                }
                map.put((String) entry.getKey(), sb.deleteCharAt(sb.length() - 1).toString());
            }
        }
        TreeMap treeMap = new TreeMap(map);
        return joint(treeMap);
    }

    public String signResponse(JSONObject response, String signKey, String sysPriKey) {
        response.remove(signKey);
        String signData = this.getSignData(response);
        log.info("签名数据:{}", signData);
        return RsaUtils.sign(signData, sysPriKey);
    }

    public String signRequest(JSONObject request, String signKey, String sysPriKey) {
        request.remove(signKey);
        String signData = this.getSignData(request);
        log.info("生成签名数据:{}", signData);
        return RsaUtils.sign(signData, sysPriKey);
    }

    public String sign(JSONObject request, String signKey, String sysPriKey) {
        return null;
    }

    private String joint(TreeMap<String, Object> params) {
        StringBuilder s1 = new StringBuilder();
        for (String key : params.keySet()) {
            Object value = params.get(key);
            if (value == null) {
                continue;
            }
            if (value instanceof String && StringUtils.isEmpty((String) value)) {
                continue;
            }
            s1.append(key).append("=").append(value.toString()).append("&");
        }
        if (s1.length() == 0) {
            return null;
        }
        s1.deleteCharAt(s1.length() - 1);
        return s1.toString();
    }

    @Override
    public boolean validateSign(Map<String, String> parameters, String sign, SignKeys keys) {
        return false;
    }

    @Override
    public String sign(Map<String, String> parameters, SignKeys keys) {
        return null;
    }
}
