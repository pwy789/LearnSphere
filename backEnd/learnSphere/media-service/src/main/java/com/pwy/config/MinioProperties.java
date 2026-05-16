package com.pwy.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {
    private String accessKey;

    private String secretKey;

    private String video_bucket;

    private String image_bucket;

    private String endpoint;

    private String readPath;
}
