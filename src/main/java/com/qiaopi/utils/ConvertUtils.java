package com.qiaopi.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ConvertUtils {

    private static final Logger log = LoggerFactory.getLogger(ConvertUtils.class);

    @Value("${convert.juhe.api-key}")
    private String apiKey;

    @Value("${convert.juhe.url}")
    private String apiUrl;

    /**
     * 调用聚合数据接口进行文字转换
     *
     * @param text 待转换的文本
     * @param type 类型（0：繁体转简体，1：简体转繁体）
     * @return API返回的JSON字符串
     */
    public String convertText(String text, String type) throws Exception {
        HashMap<String, String> map = new HashMap<>();
        map.put("key", apiKey);
        map.put("text", text);
        map.put("type", type);

        URL url = new URL(String.format("%s?%s", apiUrl, buildParams(map)));
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(url.openConnection().getInputStream(), StandardCharsets.UTF_8))) {

            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            return response.toString();
        }
    }

    private static String buildParams(Map<String, String> map) {
        return map.entrySet().stream()
                .map(entry -> {
                    try {
                        return entry.getKey() + "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.toString());
                    } catch (Exception e) {
                        return entry.getKey() + "=" + entry.getValue();
                    }
                })
                .collect(Collectors.joining("&"));
    }
}
