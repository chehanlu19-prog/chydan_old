package com.sunyard.woopay.service.channel.cpcn.dto;

import cpcn.institution.tools.security.SignatureFactory;
import cpcn.institution.tools.security.Signer;
import cpcn.institution.tools.security.Verifier;
import cpcn.institution.tools.util.Base64;
import cpcn.institution.tools.util.StringUtil;
import cpcn.institution.tools.util.XmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 16:54
 */
@Slf4j
public abstract class TxBaseRequest {
    protected String txCode;
    protected String requestPlainText;
    protected String requestMessage;
    protected String requestSignature;
    protected String dgtlEnvlp;
    protected String signAlgorithm;
    protected String signSN;
    protected String encryptSN;

    public TxBaseRequest() {
    }

    public String getRequestPlainText() {
        return this.requestPlainText;
    }

    public String getRequestMessage() {
        return this.requestMessage;
    }

    public String getRequestSignature() {
        return this.requestSignature;
    }

    public String getTxCode() {
        return this.txCode;
    }

    public String getDgtlEnvlp() {
        return this.dgtlEnvlp;
    }

    public String getSignAlgorithm() {
        return this.signAlgorithm;
    }

    public String getSignSN() {
        return this.signSN;
    }

    public String getEncryptSN() {
        return this.encryptSN;
    }

    public abstract void process() throws Exception;

    protected void postProcess(Document document) throws Exception {
        this.requestPlainText = XmlUtil.createPrettyFormat(document).trim();
        byte[] data = this.requestPlainText.getBytes("UTF-8");
        this.requestMessage = new String(Base64.encode(data));
        byte[] signature = SignatureFactory.getSigner().sign(data);
        this.requestSignature = StringUtil.bytes2hex(signature);
    }

    protected void postProcess(Document document, String institutionID) throws Exception {
        this.requestPlainText = XmlUtil.createPrettyFormat(document).trim();
        log.info("message:{}", this.requestPlainText);
        byte[] data = this.requestPlainText.getBytes("UTF-8");
        Signer signer;
        byte[] signature;
        if (PaymentEnvironment.multicertificateFlag != null) {
            log.info("开始签名。。。。");

            try {
                signer = SignatureFactory.getSigner(institutionID);
                signature = signer.sign(data);
                this.requestSignature = StringUtil.bytes2hex(signature);
                this.signAlgorithm = SignatureFactory.getSignAlgorithm(institutionID);
            } catch (Exception var9) {
                System.out.println("异常内容：" + var9);
                throw new Exception(var9 + ":未匹配到机构号" + institutionID + "对应的同名私钥，请检查配置!");
            }
        } else {
            try {
                signer = SignatureFactory.getSigner();
                signature = signer.sign(data);
                this.requestSignature = StringUtil.bytes2hex(signature);
                this.signAlgorithm = SignatureFactory.getSignAlgorithm();
            } catch (Exception var8) {
                System.out.println("异常内容：" + var8);
                throw new Exception(var8);
            }
        }

        if ("YES".equals(PaymentEnvironment.isDgEnv)) {
            log.info("开始数字信封组装。。。。。。。");

            try {
                String symmetricCipher = signer.getSymmetricCipher();
                this.signSN = signer.getSN();
                Verifier verifier;
                if (signer.getAlgorithmType().contains("RSA")) {
                    this.dgtlEnvlp = "01|" + symmetricCipher;
                    verifier = SignatureFactory.getVerifier();
                    this.encryptSN = verifier.getSN();
                    if (!SignatureFactory.getVerifierAlgorithm(this.encryptSN).contains("RSA")) {
                        this.encryptSN = SignatureFactory.getBackupVerifierSN();
                        verifier = SignatureFactory.getVerifier(this.encryptSN);
                        if (!SignatureFactory.getVerifierAlgorithm(this.encryptSN).contains("RSA")) {
                            throw new Exception("无可用对称加密公钥，请检查配置");
                        }
                    }

                    this.requestMessage = verifier.symmetricEncrypt(this.requestPlainText, symmetricCipher);
                    this.dgtlEnvlp = verifier.asymmetricEncrypt(this.dgtlEnvlp.getBytes("UTF-8"));
                    log.info("数字信封组装成功。。。。非对称加密公钥序列号：" + this.encryptSN);
                } else {
                    this.dgtlEnvlp = "02|" + symmetricCipher;
                    verifier = SignatureFactory.getVerifier();
                    this.encryptSN = verifier.getSN();
                    if (!SignatureFactory.getVerifierAlgorithm(this.encryptSN).contains("SM")) {
                        this.encryptSN = SignatureFactory.getBackupVerifierSN();
                        verifier = SignatureFactory.getVerifier(this.encryptSN);
                        if (!SignatureFactory.getVerifierAlgorithm(this.encryptSN).contains("SM")) {
                            throw new Exception("无可用对称加密公钥，请检查配置");
                        }
                    }

                    this.requestMessage = verifier.symmetricEncrypt(this.requestPlainText, symmetricCipher);
                    this.dgtlEnvlp = verifier.asymmetricEncrypt(this.dgtlEnvlp.getBytes("UTF-8"));
                    log.info("数字信封组装成功。。。。非对称加密公钥序列号：" + this.encryptSN);
                }
            } catch (Exception var7) {
                System.out.println("异常内容：" + var7);
                throw new Exception(var7 + "对称加密异常");
            }

            log.info("签名成功。。。。签名证书序列号：" + this.signSN + "+++签名算法：" + this.signAlgorithm);
        } else {
            this.signSN = signer.getSN();
            log.info("签名成功。。。。签名证书序列号：" + this.signSN + "+++签名算法：" + this.signAlgorithm);
            this.requestMessage = new String(Base64.encode(data));
        }

    }
}
