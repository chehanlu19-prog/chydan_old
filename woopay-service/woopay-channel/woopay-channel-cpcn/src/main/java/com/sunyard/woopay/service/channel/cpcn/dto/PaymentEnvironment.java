package com.sunyard.woopay.service.channel.cpcn.dto;

import cfca.sadk.x509.certificate.X509Cert;
import cpcn.institution.tools.net.SecurityContext;
import cpcn.institution.tools.security.*;
import cpcn.institution.tools.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import payment.api.system.*;

import java.io.File;
import java.io.FileInputStream;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 17:02
 */
@Slf4j
public class PaymentEnvironment {
    public static String paymentURL;
    public static String txURL;
    public static final int PERSONAL_ACCOUNT = 11;
    public static final int BUSINESS_ACCOUNT = 12;
    public static final int PAYMENT_ACCOUNT = 20;
    public static final String SUCCESS_CODE = "2000";
    public static boolean useHttpClient = false;
    public static boolean useDefaultSSLSocketFactory = true;
    public static boolean ignoreHostname = false;
    public static boolean useHttpProxy = false;
    public static String proxyHostname;
    public static int proxyPort;
    public static String proxyUserName;
    public static String proxyPassword;
    public static String multicertificateFlag;
    public static String encryptType;
    public static String isDgEnv;
    public static String institutionID;
    public static String debugMode;
    public static String loginMode;
    public static Set<String> ENVIRONMENT = new HashSet();
    public static Properties properties;
    public static Properties userproperties;
    public static Properties caproperties;
    public static String paymentConfigPath;
    public static final String SYS_CONFIG_FILE = "common.ini";
    public static final String SYS_USERCONFIG_FILE = "userid.ini";

    public PaymentEnvironment() {
    }

    public static void initialize(String paymentConfigPath) throws Exception {
        try {
            paymentConfigPath = paymentConfigPath;
            String sysConfigFile = paymentConfigPath + File.separatorChar + "common.ini";
            System.out.println(sysConfigFile);
            FileInputStream sysConFile = new FileInputStream(sysConfigFile);
            properties.load(sysConFile);
            sysConFile.close();
            Enumeration enu = properties.propertyNames();

            String environmentConfig;
            while(enu.hasMoreElements()) {
                environmentConfig = (String)enu.nextElement();
                System.out.println("key=" + environmentConfig + ";value=" + properties.get(environmentConfig));
            }

            debugMode = properties.getProperty("DebugMode");
            multicertificateFlag = properties.getProperty("MulticertificateFlag");
            loginMode = properties.getProperty("LoginMode");
            if(!"10".equals(loginMode)) {
                loginMode = "20";
            } else {
                environmentConfig = paymentConfigPath + File.separatorChar + "userid.ini";
                FileInputStream sysUserConFile = new FileInputStream(environmentConfig);
                userproperties.load(sysUserConFile);
                log.info("加载用户名成功！");
                sysUserConFile.close();
            }

            initCertificates();
            environmentConfig = properties.getProperty("environment.config");
            if(environmentConfig == null) {
                new Exception("Missing the property: environment.config");
            }

            String[] environments = environmentConfig.split(",");
            Set<String> environmentSet = new HashSet();

            for(int i = 0; i < environments.length; ++i) {
                String env = environments[i].toUpperCase().trim();
                if(!ENVIRONMENT.contains(env)) {
                    throw new Exception();
                }

                environmentSet.add(env);
            }

            if(environmentSet.contains("PAYMENT")) {
                GatewayEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("CMB")) {
                CMBEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("ABC")) {
                ABCEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("HXB")) {
                HXBEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("PAYMENTUSER")) {
                PaymentUserEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("CROSSBORDER")) {
                CrossBorderEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("GATEWAY4FILE")) {
                Gateway4FileEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("GATEWAY4DEPOSITBANK")) {
                Gateway4DepositBankEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("CONSUMER")) {
                Gateway4ConsumerEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("POS")) {
                Gateway4POSEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("CASHIER")) {
                CashierEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("AGGREGATE")) {
                AggregateEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("INTEREST")) {
                InterestEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("GATEWAY4CUSTOM")) {
                Gateway4CustomEnvironment.initialize(paymentConfigPath);
            }

            if(environmentSet.contains("OPENGATEWAY")) {
                OpengatewayEnvironment.initialize(paymentConfigPath);
            }

        } catch (Exception var9) {
            var9.printStackTrace();
            throw var9;
        }
    }

    public static void initSSLProperties() throws Exception {
        String useDefaultSSLSocketFactoryStr = properties.getProperty("useDefaultSSLSocketFactory");
        String useHttpClientStr = properties.getProperty("useHttpClient");
        String ignoreHostnameStr = properties.getProperty("ignoreHostname");
        if("yes".equalsIgnoreCase(useHttpClientStr)) {
            useHttpClient = true;
            String useHttpPorxy = properties.getProperty("useHttpProxy");
            if("yes".equalsIgnoreCase(useHttpPorxy)) {
                useHttpProxy = true;
                initHttpProxy();
            } else {
                useHttpProxy = false;
            }
        } else {
            useHttpClient = false;
        }

        if("yes".equalsIgnoreCase(ignoreHostnameStr)) {
            ignoreHostname = true;
        } else {
            ignoreHostname = false;
        }

        if("yes".equalsIgnoreCase(useDefaultSSLSocketFactoryStr)) {
            useDefaultSSLSocketFactory = true;
        } else {
            useDefaultSSLSocketFactory = false;
            initSecurityContext();
        }

    }

    private static void initSecurityContext() throws Exception {
        String trustKeystoreFilename = properties.getProperty("trust.keystore.filename");
        if(trustKeystoreFilename == null) {
            throw new Exception("Missing the property: trust.keystore.filename");
        } else {
            String trustKeystoreFilePath = paymentConfigPath + File.separatorChar + properties.getProperty("trust.keystore.filename");
            String trustKeystorePassword = properties.getProperty("trust.keystore.password");
            if(trustKeystorePassword == null) {
                throw new Exception("Missing the property: trust.keystore.password");
            } else {
                SecurityContext.initSSLSocketFactory(trustKeystoreFilePath, trustKeystorePassword);
            }
        }
    }

    private static void initCertificates() throws Exception {
        String algorithm = properties.getProperty("signatureAlgorithm");
        encryptType = properties.getProperty("encryptType");
        isDgEnv = properties.getProperty("isDgEnv");
        if(isDgEnv != null) {
            isDgEnv = isDgEnv.toUpperCase();
        }

        institutionID = properties.getProperty("institutionID");
        if(StringUtil.isNotEmpty(algorithm)) {
            algorithm = SecurityUtil.convertSignatureAlgorithm(algorithm);
            if(algorithm == null) {
                throw new Exception("签名算法不合法");
            }
        } else {
            algorithm = "SHA1withRSA";
        }

        System.out.println(algorithm);
        String myKeystoreFilename = properties.getProperty("my.keystore.filename");
        String myKeystorePassword = properties.getProperty("my.keystore.password");
        if(myKeystoreFilename == null) {
            throw new Exception("Missing the property: my.keystore.filename");
        } else {
            String[] filenamestrs = myKeystoreFilename.split(",");
            String[] passwordstrs = myKeystorePassword.split(",");

            String backupcertificateFilepath;
            for(int i = 0; i < filenamestrs.length; ++i) {
                backupcertificateFilepath = paymentConfigPath + File.separatorChar + filenamestrs[i];
                System.out.println(backupcertificateFilepath);
                String[] institutionSign = filenamestrs[i].split("\\.");
                String extention = filenamestrs[i].substring(filenamestrs[i].lastIndexOf(46) + 1);
                if("sm2".equalsIgnoreCase(extention)) {
                    String smAlgorithm = "SM3withSM2";
                    SMSigner smsigner = new SMSigner(backupcertificateFilepath, passwordstrs[i]);
                    SignatureFactory.addSigner(institutionSign[0], smsigner);
                    SignatureFactory.addSignAlgorithm(institutionSign[0], smAlgorithm);
                    SignatureFactory.addSignSN(smsigner.getSN(), institutionSign[0]);
                    log.info("加载国密私钥" + institutionSign[0] + ".sm2(国密" + smAlgorithm + "证书序列号：" + smsigner.getSN() + ")成功！");
                } else if("pfx".equalsIgnoreCase(extention)) {
                    PfxSigner signer = new PfxSigner(backupcertificateFilepath, passwordstrs[i], algorithm);
                    SignatureFactory.addSigner(institutionSign[0], signer);
                    SignatureFactory.addSignAlgorithm(institutionSign[0], algorithm);
                    SignatureFactory.addSignSN(signer.getSN(), institutionSign[0]);
                    log.info("加载国际私钥" + institutionSign[0] + ".pfx(国际" + algorithm + "证书序列号：" + signer.getSN() + ")成功！");
                }
            }

            String maincertificateFilename = properties.getProperty("payment.maincertificate.filename");
            String backupcertificateFilename = properties.getProperty("payment.backupcertificate.filename");
            String certificateFilename = properties.getProperty("payment.certificate.filename");
            if(certificateFilename != null) {
                maincertificateFilename = certificateFilename;
                backupcertificateFilename = certificateFilename;
            }

            if(maincertificateFilename == null) {
                throw new Exception("Missing the property: payment.maincertificate.filename");
            } else {
                backupcertificateFilepath = paymentConfigPath + File.separatorChar + maincertificateFilename;
                System.out.println(backupcertificateFilepath);
                X509Cert x509Cert = new X509Cert(backupcertificateFilepath);
                System.out.println("算法名字：" + x509Cert.getSignatureAlgName());
                algorithm = "SHA1withRSA";
                Verifier verifier;
                if(x509Cert.getSignatureAlgName().contains("RSA")) {
                    verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                    SignatureFactory.addMainVerifierSN(verifier.getSN());
                    SignatureFactory.addVerifier(verifier.getSN(), verifier);
                    SignatureFactory.addVerifierAlgorithm(verifier.getSN(), algorithm);
                    log.info("加载国际公钥(主)" + algorithm + "序列号" + verifier.getSN() + "成功！");
                    if(algorithm.contains("256")) {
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

                if(backupcertificateFilename == null) {
                    throw new Exception("Missing the property: payment.backupcertificate.filename");
                } else {
                    backupcertificateFilepath = paymentConfigPath + File.separatorChar + backupcertificateFilename;
                    System.out.println(backupcertificateFilepath);
                    x509Cert = new X509Cert(backupcertificateFilepath);
                    if(x509Cert.getSignatureAlgName().contains("RSA")) {
                        algorithm = "SHA1withRSA";
                        verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                        SignatureFactory.addBackupVerifierSN(verifier.getSN());
                        SignatureFactory.addVerifier(verifier.getSN(), verifier);
                        SignatureFactory.addVerifierAlgorithm(verifier.getSN(), algorithm);
                        log.info("加载国际公钥(备)" + algorithm + "序列号" + verifier.getSN() + "成功！");
                        if(algorithm.contains("256")) {
                            algorithm = "SHA1withRSA";
                            verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                            SignatureFactory.addVerifier(verifier.getSN() + "backup", verifier);
                            SignatureFactory.addVerifierAlgorithm(verifier.getSN() + "backup", algorithm);
                            log.info("加载国际公钥(备)" + algorithm + "序列号" + verifier.getSN() + "backup成功！");
                        } else {
                            algorithm = "SHA256withRSA";
                            verifier = new CertificateVerifier(backupcertificateFilepath, algorithm);
                            SignatureFactory.addVerifier(verifier.getSN() + "backup", verifier);
                            SignatureFactory.addVerifierAlgorithm(verifier.getSN() + "backup", algorithm);
                            log.info("加载国际公钥(备)" + algorithm + "序列号" + verifier.getSN() + "backup成功！");
                        }
                    } else {
                        System.out.println("国密公钥++++" + x509Cert.getStringSerialNumber());
                        verifier = new SMVerifier(x509Cert);
                        SignatureFactory.addBackupVerifierSN(verifier.getSN());
                        SignatureFactory.addVerifier(verifier.getSN(), verifier);
                        SignatureFactory.addVerifierAlgorithm(verifier.getSN(), "SM3withSM2");
                        log.info("加载国密公钥(备)SM3withSM2序列号" + verifier.getSN() + "成功！");
                    }

                }
            }
        }
    }

    private static void initHttpProxy() throws Exception {
        proxyHostname = properties.getProperty("proxy.hostname");
        if(proxyHostname == null) {
            throw new Exception("Missing the property: proxy.hostname");
        } else {
            String proxyPortStr = properties.getProperty("proxy.port");
            if(proxyPortStr == null) {
                throw new Exception("Missing the property: proxy.port");
            } else {
                proxyPort = Integer.parseInt(proxyPortStr);
                proxyUserName = properties.getProperty("proxy.username");
                proxyPassword = properties.getProperty("proxy.password");
            }
        }
    }

    static {
        ENVIRONMENT.add("PAYMENT");
        ENVIRONMENT.add("CMB");
        ENVIRONMENT.add("PAYMENTUSER");
        ENVIRONMENT.add("HXB");
        ENVIRONMENT.add("ABC");
        ENVIRONMENT.add("CROSSBORDER");
        ENVIRONMENT.add("GATEWAY4FILE");
        ENVIRONMENT.add("GATEWAY4DEPOSITBANK");
        ENVIRONMENT.add("CONSUMER");
        ENVIRONMENT.add("POS");
        ENVIRONMENT.add("CASHIER");
        ENVIRONMENT.add("AGGREGATE");
        ENVIRONMENT.add("INTEREST");
        ENVIRONMENT.add("GATEWAY4CUSTOM");
        ENVIRONMENT.add("OPENGATEWAY");
        properties = new Properties();
        userproperties = new Properties();
        caproperties = new Properties();
    }
}

