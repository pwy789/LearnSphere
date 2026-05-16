package com.pwy.entity.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
@Data
public class ChunkInfo {
    private String fileMd5;

    private String index;

    private MultipartFile chunk;
}
