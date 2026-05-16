package com.pwy.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

//草稿基本信息
@Data
public class DraftBaseInfo {
    private String id;

    private String name;

    private String subCategoryId;

    private String overview;

    private String preKnowledge;

    private String coverUrl;

    private Short isFree;

    private BigDecimal price;

    private String startTime;

}
