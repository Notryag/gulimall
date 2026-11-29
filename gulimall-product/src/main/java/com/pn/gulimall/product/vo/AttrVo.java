package com.pn.gulimall.product.vo;

import com.pn.gulimall.product.entity.AttrEntity;
import lombok.Data;

import java.util.List;

@Data
public class AttrVo extends AttrDTO {
    private String catelogName; // 手机/数码
    private String groupName; // 主体/基础信息

    private Long[] catelogPath;
}
