package com.pn.gulimall.thirdparty.config;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.CredentialsProvider;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;

@Configuration(proxyBeanMethods = false)
public class OssConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "gulimall.oss", name = "enabled", havingValue = "true")
    CredentialsProvider ossCredentialsProvider(
            @Value("${gulimall.oss.access-key-id}") String accessKeyId,
            @Value("${gulimall.oss.access-key-secret}") String accessKeySecret) {
        Assert.hasText(accessKeyId, "请配置 gulimall.oss.access-key-id");
        Assert.hasText(accessKeySecret, "请配置 gulimall.oss.access-key-secret");
        return new StaticCredentialsProvider(accessKeyId, accessKeySecret);
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(prefix = "gulimall.oss", name = "enabled", havingValue = "true")
    OSSClient ossClient(@Value("${gulimall.oss.region}") String region,
                        CredentialsProvider ossCredentialsProvider) {
        Assert.hasText(region, "请配置 gulimall.oss.region");
        return OSSClient.newBuilder()
                .region(region)
                .credentialsProvider(ossCredentialsProvider)
                .build();
    }
}
