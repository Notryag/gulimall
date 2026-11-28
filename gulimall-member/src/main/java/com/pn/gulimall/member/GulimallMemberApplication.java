package com.pn.gulimall.member;

import com.pn.gulimall.common.config.MybatisPlusConfiguration;
import com.pn.gulimall.member.feign.CouponFeignClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableFeignClients(clients = CouponFeignClient.class)
@Import(MybatisPlusConfiguration.class)
public class GulimallMemberApplication {

    public static void main(String[] args) {
        SpringApplication.run(GulimallMemberApplication.class, args);
    }
}
