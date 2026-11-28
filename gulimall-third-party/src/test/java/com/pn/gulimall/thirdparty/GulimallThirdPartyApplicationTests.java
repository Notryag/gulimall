package com.pn.gulimall.thirdparty;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectResult;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import com.pn.gulimall.thirdparty.config.OssConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest(classes = OssConfiguration.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class GulimallThirdPartyApplicationTests {

    @Autowired
    private ObjectProvider<OSSClient> ossClientProvider;

    @Value("${gulimall.oss.bucket:}")
    private String bucket;

    @Value("${gulimall.oss.test-jpeg:}")
    private String testJpeg;

    @Test
    void testUpload() throws Exception {
        OSSClient ossClient = ossClientProvider.getIfAvailable();
        assumeTrue(ossClient != null, "请在 application.yml 中启用并配置 OSS");
        assertThat(bucket).as("gulimall.oss.bucket").isNotBlank();
        assertThat(testJpeg).as("gulimall.oss.test-jpeg").isNotBlank();

        byte[] image = Files.readAllBytes(Path.of(testJpeg));
        String key = "third-party/test/" + UUID.randomUUID() + ".jpg";
        PutObjectResult result = ossClient.putObject(PutObjectRequest.newBuilder()
                .bucket(bucket)
                .key(key)
                .contentType("image/jpeg")
                .body(BinaryData.fromBytes(image))
                .build());

        assertThat(result.eTag()).as("OSS upload ETag").isNotBlank();
        System.out.println("上传成功，OSS 对象：" + key);
    }
}
