package com.pn.gulimall.thirdparty.controller;

import com.aliyun.sdk.service.oss2.credentials.Credentials;
import com.aliyun.sdk.service.oss2.credentials.CredentialsProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
public class OssController {

    private static final String SIGNATURE_VERSION = "OSS4-HMAC-SHA256";
    private static final String REQUEST_SCOPE = "aliyun_v4_request";
    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final DateTimeFormatter OSS_DATE =
            DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss'Z'", Locale.ROOT).withZone(ZoneOffset.UTC);

    private final ObjectProvider<CredentialsProvider> credentialsProvider;
    private final ObjectMapper objectMapper;
    private final String region;
    private final String bucket;

    public OssController(ObjectProvider<CredentialsProvider> credentialsProvider,
                         ObjectMapper objectMapper,
                         @Value("${gulimall.oss.region:}") String region,
                         @Value("${gulimall.oss.bucket:}") String bucket) {
        this.credentialsProvider = credentialsProvider;
        this.objectMapper = objectMapper;
        this.region = region;
        this.bucket = bucket;
    }

    @GetMapping(value = "/oss/policy", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> policy() throws JsonProcessingException, GeneralSecurityException {
        CredentialsProvider provider = credentialsProvider.getIfAvailable();
        if (provider == null || !StringUtils.hasText(bucket)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "请启用 OSS 并配置 Bucket");
        }

        Credentials credentials = provider.getCredentials();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(60);
        String requestTime = OSS_DATE.format(now);
        String date = requestTime.substring(0, 8);
        String directory = "product/" + now.atOffset(ZoneOffset.UTC).toLocalDate() + "/";

        Map<String, String> form = new LinkedHashMap<>();
        form.put("x-oss-signature-version", SIGNATURE_VERSION);
        form.put("x-oss-credential", credentials.accessKeyId() + "/" + date + "/" + region + "/oss/" + REQUEST_SCOPE);
        form.put("x-oss-date", requestTime);
        form.put("success_action_status", "200");

        List<Object> conditions = List.of(
                Map.of("bucket", bucket),
                Map.of("x-oss-signature-version", form.get("x-oss-signature-version")),
                Map.of("x-oss-credential", form.get("x-oss-credential")),
                Map.of("x-oss-date", requestTime),
                List.of("eq", "$success_action_status", "200"),
                List.of("starts-with", "$key", directory),
                List.of("content-length-range", 1, MAX_IMAGE_SIZE),
                List.of("in", "$content-type", List.of("image/jpeg", "image/png")));

        byte[] policyBytes = objectMapper.writeValueAsBytes(Map.of(
                "expiration", expiresAt.toString(),
                "conditions", conditions));
        String encodedPolicy = Base64.getEncoder().encodeToString(policyBytes);
        form.put("policy", encodedPolicy);
        form.put("x-oss-signature", signPolicy(encodedPolicy, credentials.accessKeySecret(), date));

        Map<String, Object> data = Map.of(
                "host", "https://" + bucket + ".oss-" + region + ".aliyuncs.com",
                "dir", directory,
                "expire", expiresAt.getEpochSecond(),
                "fields", form);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(Map.of("code", 0, "msg", "success", "data", data));
    }

    private String signPolicy(String policy, String accessKeySecret, String date) throws GeneralSecurityException {
        byte[] dateKey = hmac(("aliyun_v4" + accessKeySecret).getBytes(StandardCharsets.UTF_8), date);
        byte[] regionKey = hmac(dateKey, region);
        byte[] serviceKey = hmac(regionKey, "oss");
        byte[] signingKey = hmac(serviceKey, REQUEST_SCOPE);
        return HexFormat.of().formatHex(hmac(signingKey, policy));
    }

    private static byte[] hmac(byte[] key, String text) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(text.getBytes(StandardCharsets.UTF_8));
    }
}
