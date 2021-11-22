package com.sunyard.woopay.service.channel.cpcn.service.impl;

import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.service.SignService;
import cpcn.institution.tools.util.Base64;
import cpcn.institution.tools.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.asn1.gm.GMObjectIdentifiers;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.Security;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/8 20:45
 */
@Slf4j
@Service
public class DefaultSignService implements SignService {

    @Autowired
    private WoopayConfig woopayConfig;

    @Override
    public boolean verify(String respMessage, String respSignature) {
        byte[] signatureBytes = StringUtil.hex2bytes(respSignature.trim());
        try {
            Signature signature = Signature.getInstance(GMObjectIdentifiers.sm2sign_with_sm3.getId(), new BouncyCastleProvider());
            Certificate certificate = getCertificate(woopayConfig.getPaymentConfigPath() + File.separator + woopayConfig.getPaymentFileName());
            signature.initVerify(certificate);
            signature.update(Base64.decode(respMessage));
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            log.error("签名验证不通过:{}", e);
        }
        return false;
    }

    /**
     * <p>
     * 获得证书
     * </p>
     *
     * @param certificatePath 证书存储路径
     * @return
     * @throws Exception
     */
    private static Certificate getCertificate(String certificatePath) throws Exception {
        InputStream in = null;
        try {
            // 引入BC库
            Security.addProvider(new BouncyCastleProvider());
            // 使用BC解析X.509证书
            CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509", "BC");
            in = new FileInputStream(certificatePath);
            Certificate certificate = certificateFactory.generateCertificate(in);
            return certificate;
        } catch (Exception e) {
            log.error("读取公钥证书失败:", e);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
        return null;
    }

    @Override
    public String decode(String ciphertext) throws Exception {
        return new String(Base64.decode(ciphertext.getBytes("UTF-8")));
    }
}
