package com.pn.gulimall.common.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

public class Query<T> {

    public Page<T> getPage(Map<String, Object> params) {
        long currentPage = positiveNumber(params, "page", "1");
        long pageSize = positiveNumber(params, "limit", "10");
        return new Page<>(currentPage, pageSize);
    }

    private long positiveNumber(Map<String, Object> params, String name, String defaultValue) {
        try {
            long value = Long.parseLong(params.getOrDefault(name, defaultValue).toString());
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Invalid numbers and non-positive values use the same response.
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " must be a positive integer");
    }
}
