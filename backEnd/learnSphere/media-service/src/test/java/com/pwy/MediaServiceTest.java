package com.pwy;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class MediaServiceTest {
    @Autowired
    private MinioClient minioClient;
    @Test
    public void testCreateBucket() throws Exception{

        boolean isExist = minioClient.bucketExists(BucketExistsArgs.builder().bucket("ls-image").build());
        if(!isExist){
         minioClient.makeBucket(MakeBucketArgs.builder().bucket("ls-image").build());
        }
    }
}
