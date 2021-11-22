package com.sunyard.woopay.service.channel.cpcn.config;

import cfca.sadk.x509.certificate.X509Cert;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import cpcn.institution.tools.security.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/2 10:49
 */
@Slf4j
@Data
@Configuration
public class CpcnCertificatesConfig {

    @Autowired
    private WoopayConfig woopayConfig;

    @PostConstruct
    private void initCertificates() throws Exception {
        String algorithm = woopayConfig.getSignatureAlgorithm();
        if (StringUtils.isEmpty(algorithm)) {
            algorithm = "SHA1withRSA";
        } else {
            algorithm = SecurityUtil.convertSignatureAlgorithm(algorithm);
            if (algorithm == null) {
                throw new Exception("签名算法不合法");
            }
        }
        if (woopayConfig.getMyFileName() == null) {
            throw new Exception("Missing the property: my.keystore.filename");
        } else {
            String backupcertificateFilepath = woopayConfig.getPaymentConfigPath() + File.separatorChar + woopayConfig.getMyFileName();
            String[] institutionSign = woopayConfig.getMyFileName().split("\\.");
            String extention = woopayConfig.getMyFileName().substring(woopayConfig.getMyFileName().lastIndexOf(46) + 1);
            if ("sm2".equalsIgnoreCase(extention)) {
                String smAlgorithm = "SM3withSM2";
                SMSigner smsigner = new SMSigner(backupcertificateFilepath, woopayConfig.getMyPassword());
                SignatureFactory.addSigner(institutionSign[0], smsigner);
                SignatureFactory.addSignAlgorithm(institutionSign[0], smAlgorithm);
                SignatureFactory.addSignSN(smsigner.getSN(), institutionSign[0]);
                log.info("加载国密私钥" + institutionSign[0] + ".sm2(国密" + smAlgorithm + "证书序列号：" + smsigner.getSN() + ")成功！");
            } else if ("pfx".equalsIgnoreCase(extention)) {
                PfxSigner signer = new PfxSigner(backupcertificateFilepath, woopayConfig.getMyPassword(), algorithm);
                SignatureFactory.addSigner(institutionSign[0], signer);
                SignatureFactory.addSignAlgorithm(institutionSign[0], algorithm);
                SignatureFactory.addSignSN(signer.getSN(), institutionSign[0]);
                log.info("加载国际私钥" + institutionSign[0] + ".pfx(国际" + algorithm + "证书序列号：" + signer.getSN() + ")成功！");
            }

            if (woopayConfig.getPaymentFileName() == null) {
                throw new Exception("Missing the property: payment.maincertificate.filename");
            } else {
                backupcertificateFilepath = woopayConfig.getPaymentConfigPath() + File.separatorChar + woopayConfig.getPaymentFileName();
                X509Cert x509Cert = new X509Cert(backupcertificateFilepath);
                System.out.println("算法名字：" + x509Cert.getSignatureAlgName());
                algorithm = "SHA1withRSA";
                Verifier verifier;
                if (x509Cert.getSignatureAlgName().contains("RSA")) {
                    verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                    SignatureFactory.addMainVerifierSN(verifier.getSN());
                    SignatureFactory.addVerifier(verifier.getSN(), verifier);
                    SignatureFactory.addVerifierAlgorithm(verifier.getSN(), algorithm);
                    log.info("加载国际公钥(主)" + algorithm + "序列号" + verifier.getSN() + "成功！");
                    if (algorithm.contains("256")) {
                        algorithm = "SHA1withRSA";
                        verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                        SignatureFactory.addVerifier(verifier.getSN() + "backup", verifier);
                        SignatureFactory.addVerifierAlgorithm(verifier.getSN() + "backup", algorithm);
                        log.info("加载国际公钥(主)" + algorithm + "序列号" + verifier.getSN() + "backup成功！");
                    } else {
                        algorithm = "SHA256withRSA";
                        verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                        SignatureFactory.addVerifier(verifier.getSN() + "backup", verifier);
                        SignatureFactory.addVerifierAlgorithm(verifier.getSN() + "backup", algorithm);
                        log.info("加载国际公钥(主)" + algorithm + "序列号" + verifier.getSN() + "backup成功！");
                    }
                } else {
                    verifier = new SMVerifier(x509Cert);
                    SignatureFactory.addMainVerifierSN(verifier.getSN());
                    SignatureFactory.addVerifier(verifier.getSN(), verifier);
                    SignatureFactory.addVerifierAlgorithm(verifier.getSN(), "SM3withSM2");
                    log.info("加载国密公钥(主)SM3withSM2序列号" + verifier.getSN() + "成功！");
                }
            }
        }
    }
}
