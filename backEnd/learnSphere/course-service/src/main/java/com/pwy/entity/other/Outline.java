package com.pwy.entity.other;

import lombok.Data;

import java.util.List;

@Data
public class Outline {
    private String title;

    private List<Sections> sections;
}
