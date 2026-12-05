package com.pn.gulimall.product.vo;

import lombok.Data;

import java.util.List;

@Data
public class ItemAttrGroupWithAttrVO {

    private Long attrGroupId;

    private String attrGroupName;

    private List<ItemAttrVO> attrs;
}
