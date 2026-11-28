package com.pn.gulimall.member.feign;

import com.pn.gulimall.common.utils.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "gulimall-coupon")
public interface CouponFeignClient {

    @GetMapping("/coupon/coupon/member/list")
    R getMemberCoupons();
}
