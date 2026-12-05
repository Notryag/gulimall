package com.pn.gulimall.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

@Configuration
public class ThreadPoolConfig {

    /**
     * corePoolSize: 核心线程数
     * maximumPoolSize: 最大线程数
     * keepAliveTime: 核心线程以外的线程空闲多长时间将被释放
     * unit: 时间单位
     * blockQueue: 核心线程忙时先排队，队列满后才创建额外线程
     * factory: 线程池创建工厂
     * handler: 阻塞队列满之后，其他请求如何处理(使用默认策略记得处理异常)
     *       ThreadPoolExecutor.AbortPolicy 默认：抛出异常 RejectedExecutionException
     *       ThreadPoolExecutor.CallerRunsPolicy,直接执行线程的call方法，相当于同步执行
     *        ThreadPoolExecutor.DiscardPolicy：直接抛弃，不处理
     *        ThreadPoolExecutor.DiscardOldestPolicy：抛弃最久未处理的请求(队列头)，尝试执行新请求
     * @param properties
     * @return
     */
    @Bean
    public ThreadPoolExecutor threadPoolExecutor(ThreadPoolProperties properties) {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                properties.getCoreSize(),
                properties.getMaximumSize(),
                properties.getKeepAliveTime(),
                TimeUnit.SECONDS,
                new LinkedBlockingDeque<>(properties.getBlockQueueSize()),
                Executors.defaultThreadFactory(),
                new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }

}
