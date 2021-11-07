package org.bouncycastle.jcajce.provider.config;

import org.bouncycastle.jce.spec.ECParameterSpec;

import javax.crypto.spec.DHParameterSpec;
import java.util.Map;
import java.util.Set;

public interface ProviderConfiguration
{
    ECParameterSpec getEcImplicitlyCa();

    DHParameterSpec getDHDefaultParameters(int keySize);

    Set getAcceptableNamedCurves();

    Map getAdditionalECParameters();
}
