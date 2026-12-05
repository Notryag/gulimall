package com.pn.gulimall.product.vo;

import lombok.Data;

@Data
public class ItemAttrVO {

    /**
     * attr_id
     */
    private Long attrId;
    /**
     * 属性名
     */
    private String attrName;
    /**
     * 属性值，规格参数(基本属性)里面，他是单个值
     */
    private String attrValue;
}
