package com.pn.gulimall.ware.vo;

import lombok.Data;

@Data
public class PurchaseDetailDoneVO {

    /**
     * items: [{itemId:1,status:4,reason:""}]//完成/失败的需求详情
     */
    Long itemId;

    Integer status;

    String reason;
}

