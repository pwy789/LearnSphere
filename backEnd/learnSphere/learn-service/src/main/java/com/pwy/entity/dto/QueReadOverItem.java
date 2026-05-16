package com.pwy.entity.dto;

import lombok.Data;

import java.math.BigDecimal;

//批阅的每一道题目
@Data
public class QueReadOverItem {
    private String queId;

    private BigDecimal score; //得分
}
