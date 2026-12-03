package com.qiaopi.utils;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

@Component
public class OcrUtils {

    private static final Logger log = LoggerFactory.getLogger(OcrUtils.class);

    @Value("${ocr.baidu.api-key}")
    private String apiKey;

    @Value("${ocr.baidu.secret-key}")
    private String secretKey;

    @Value("${ocr.baidu.url}")
    private String ocrUrl;

    @Value("${ocr.baidu.token-url}")
    private String tokenUrl;

    private final OkHttpClient httpClient;

    @Autowired
    public OcrUtils(OkHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * 调用百度 OCR 接口识别图片文字
     */
    public String recognize(String imagePath) throws IOException {
        String base64 = encodeImageToBase64(imagePath);
        String accessToken = getAccessToken();

        String params = "image=" + URLEncoder.encode(base64, StandardCharsets.UTF_8.name());

        RequestBody body = RequestBody.create(
                MediaType.parse("application/x-www-form-urlencoded"), params);

        Request request = new Request.Builder()
                .url(ocrUrl + "?access_token=" + accessToken)
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            return response.body().string();
        }
    }

    /**
     * 获取百度 API Access Token
     */
    private String getAccessToken() throws IOException {
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType,
                "grant_type=client_credentials&client_id=" + apiKey + "&client_secret=" + secretKey);

        Request request = new Request.Builder()
                .url(tokenUrl)
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            return new JSONObject(response.body().string()).getString("access_token");
        }
    }

    private static String encodeImageToBase64(String imagePath) throws IOException {
        byte[] bytes = Files.readAllBytes(new File(imagePath).toPath());
        return Base64.getEncoder().encodeToString(bytes);
    }

    /**
     * 将百度 OCR 返回的 JSON 解析为纯文字
     */
    public static String parseOcrResult(String json) {
        JSONObject obj = new JSONObject(json);
        JSONArray wordsResult = obj.getJSONArray("words_result");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wordsResult.length(); i++) {
            sb.append(wordsResult.getJSONObject(i).getString("words"));
            sb.append("\n");
        }
        return sb.toString();
    }
}

