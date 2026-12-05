package com.pn.gulimall.product.config;

import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "thread.pool.config")
@Component
@Data
@ToString
public class ThreadPoolProperties {

    private int coreSize = 4;

    private int maximumSize = 8;

    private long keepAliveTime = 60;

    private int blockQueueSize = 64;
}
