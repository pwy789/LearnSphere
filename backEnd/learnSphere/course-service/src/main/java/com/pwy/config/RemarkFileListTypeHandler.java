package com.pwy.config;

import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pwy.entity.other.RemarkFile;

import java.util.List;

public class RemarkFileListTypeHandler extends AbstractJsonTypeHandler<List<RemarkFile>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected List<RemarkFile> parse(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON to List<RemarkFile>", e);
        }
    }

    @Override
    protected String toJson(List<RemarkFile> obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert List<RemarkFile> to JSON", e);
        }
    }
}