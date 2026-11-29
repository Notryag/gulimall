package com.pn.gulimall.product.controller;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectResult;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import com.pn.gulimall.product.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Slf4j
class GulimallProductApplicationTests {

    @Autowired
    CategoryService categoryService;

    @Test
    public void TestFindPath() {
        Long[] catelogPath = categoryService.findCatelogPath(1L);
        log.info("catelogPath:{}", Arrays.toString(catelogPath));
    }

    @Test
    void testUpload() throws Exception {
        String region = "cn-beijing";
        String bucket = "gulimall-z-x";
        String accessKeyId = "";
        String accessKeySecret = "";
        Path image = Path.of("C:\\Users\\zx\\Desktop\\1.jpg");

        assumeTrue(!accessKeyId.isBlank() && !accessKeySecret.isBlank(), "请先填写测试专用 AccessKey");
        byte[] imageBytes = Files.readAllBytes(image);
        String key = "product/test/" + UUID.randomUUID() + ".jpg";

        try (OSSClient client = OSSClient.newBuilder()
                .region(region)
                .credentialsProvider(new StaticCredentialsProvider(accessKeyId, accessKeySecret))
                .build()) {
            PutObjectResult result = client.putObject(PutObjectRequest.newBuilder()
                    .bucket(bucket)
                    .key(key)
                    .contentType("image/jpeg")
                    .body(BinaryData.fromBytes(imageBytes))
                    .build());
            assertThat(result.eTag()).as("OSS upload ETag").isNotBlank();
            System.out.println("上传成功，OSS 对象：" + key);
        }
    }

}
