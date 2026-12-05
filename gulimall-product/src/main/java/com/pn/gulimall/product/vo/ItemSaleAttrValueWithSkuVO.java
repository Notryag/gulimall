package com.pn.gulimall.product.vo;

import lombok.Data;

@Data
public class ItemSaleAttrValueWithSkuVO {

    String attrValue;
    String skuIds; // 逗号分隔的多个skuId
}
