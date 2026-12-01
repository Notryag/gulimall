package com.pn.gulimall.ware.vo;

import lombok.Data;

import java.util.List;

@Data
public class PurchaseMergeVO {

    /**
     *   purchaseId: 1, //整单id
     *   items:[1,2,3,4] //合并项id集合
     */
    private Long purchaseId;
    private List<Long> items;
}

