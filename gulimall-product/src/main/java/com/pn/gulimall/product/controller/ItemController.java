package com.pn.gulimall.product.controller;

import com.pn.gulimall.common.utils.R;
import com.pn.gulimall.product.service.SkuInfoService;
import com.pn.gulimall.product.vo.ItemDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("product/item")
public class ItemController {

    @Autowired
    private SkuInfoService skuInfoService;

    @GetMapping("/{skuId}")
    public R item(@PathVariable("skuId") String skuId) {
        ItemDetailVO detail = skuInfoService.detail(skuId);
        return R.ok().put("data", detail);
    }
}
