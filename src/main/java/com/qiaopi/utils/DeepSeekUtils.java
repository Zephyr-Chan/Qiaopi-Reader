package com.qiaopi.utils;

import okhttp3.*;
import okhttp3.logging.HttpLoggingInterceptor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.Proxy;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Component
public class DeepSeekUtils {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekUtils.class);

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    private final OkHttpClient httpClient;

    @Autowired
    public DeepSeekUtils(OkHttpClient httpClient) {

        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(log::debug);
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.HEADERS);


        this.httpClient = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .proxy(Proxy.NO_PROXY)
                .connectionPool(new ConnectionPool(0, 1, TimeUnit.SECONDS))
                .protocols(Collections.singletonList(Protocol.HTTP_1_1))
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(180, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        log.info("DeepSeekUtils 初始化完成");
    }

        public String testSimpleRequest(String prompt2) {
        String prompt = (prompt2 == null || prompt2.trim().isEmpty()) ? "你好" : prompt2;

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        requestBody.put("stream", false);

        JSONArray messages = new JSONArray();
        messages.put(new JSONObject().put("role", "user").put("content", prompt));
        requestBody.put("messages", messages);

        RequestBody body = RequestBody.create(
            requestBody.toString(), MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
            .url(apiUrl)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "Bearer " + apiKey)
            .build();

        log.info("开始发送简单测试请求，prompt长度={}", prompt.length());

        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String respStr = response.body() != null ? response.body().string() : "";
                log.info("请求成功，响应长度: {}", respStr.length());
                log.info("响应内容: {}", respStr);
                JSONObject jsonResponse = new JSONObject(respStr);
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices.length() > 0) {
                    return choices.getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");
                }
            } else {
                log.error("请求失败，状态码: {}", response.code());
                throw new IOException("DeepSeek API 调用失败，状态码: " + response.code());
            }

        } catch (IOException e) {
            log.error("请求异常", e);
        }

        return "失败";
    }
}
