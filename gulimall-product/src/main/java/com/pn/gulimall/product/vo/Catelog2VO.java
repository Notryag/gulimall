package com.pn.gulimall.product.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Catelog2VO {

    private String catelog1Id;

    private List<Catelog3VO> catelog3List;

    private String id;

    private String name;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Catelog3VO {

        private String catelog2Id;

        private String id;

        private String name;
    }
}
