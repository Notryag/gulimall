package com.pn.gulimall.common.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

public record PageUtils(List<?> list, long totalCount, long pageSize, long totalPage, long currPage) {

    public PageUtils(IPage<?> page) {
        this(page.getRecords(), page.getTotal(), page.getSize(), page.getPages(), page.getCurrent());
    }
}
