package com.pn.gulimall.common.utils;

import java.util.LinkedHashMap;

public class R extends LinkedHashMap<String, Object> {

    private R() {
        super.put("code", 0);
        super.put("msg", "success");
    }

    public static R ok() {
        return new R();
    }

    @Override
    public R put(String key, Object value) {
        super.put(key, value);
        return this;
    }
}
