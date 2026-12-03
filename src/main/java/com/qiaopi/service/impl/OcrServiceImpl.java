package com.qiaopi.service.impl;

import com.qiaopi.result.OcrResultDTO;
import com.qiaopi.service.OcrService;
import com.qiaopi.utils.ConvertUtils;
import com.qiaopi.utils.OcrUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Service
public class OcrServiceImpl implements OcrService {

    private static final Logger log = LoggerFactory.getLogger(OcrServiceImpl.class);

    private final OcrUtils ocrUtils;
    private final ConvertUtils convertUtils;

    @Autowired
    public OcrServiceImpl(OcrUtils ocrUtils, ConvertUtils convertUtils) {
        this.ocrUtils = ocrUtils;
        this.convertUtils = convertUtils;
    }

    @Override
    public OcrResultDTO recognizeAndConvert(MultipartFile file) {
        File tempFile = null;
        try {
            tempFile = File.createTempFile("ocr_", ".jpg");
            file.transferTo(tempFile);

            log.debug("临时文件已创建: {}", tempFile.getAbsolutePath());

            // 1. OCR 识别
            String ocrJson = ocrUtils.recognize(tempFile.getAbsolutePath());
            String originalText = OcrUtils.parseOcrResult(ocrJson);
            log.debug("OCR 识别完成，文字长度: {}", originalText.length());

            // 2. 繁体转简体
            String convertJson = convertUtils.convertText(originalText, "0");
            String convertedRaw = extractOutStr(convertJson);

            // 3. 按原文换行结构还原
            String convertedText = restoreLineBreaks(originalText, convertedRaw);

            return new OcrResultDTO(originalText, convertedText);

        } catch (Exception e) {
            log.error("OCR 处理失败", e);
            throw new RuntimeException("OCR 识别处理失败: " + e.getMessage(), e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                boolean deleted = tempFile.delete();
                if (!deleted) {
                    log.warn("临时文件删除失败: {}", tempFile.getAbsolutePath());
                }
            }
        }
    }

    /**
     * 按照原始OCR结果的换行结构重新断行
     */
    private String restoreLineBreaks(String originalText, String convertedText) {
        String[] originalLines = originalText.split("\\r?\\n");
        StringBuilder result = new StringBuilder();
        int index = 0;

        for (int i = 0; i < originalLines.length; i++) {
            int lineLength = originalLines[i].length();
            if (index + lineLength <= convertedText.length()) {
                result.append(convertedText, index, index + lineLength);
                index += lineLength;
            } else {
                result.append(convertedText.substring(index));
                index = convertedText.length();
            }
            if (i < originalLines.length - 1) {
                result.append("\n");
            }
        }
        return result.toString();
    }

    /**
     * 从聚合API返回的JSON字符串中提取 outstr 字段
     */
    private String extractOutStr(String json) {
        int start = json.indexOf("\"outstr\":\"");
        if (start == -1) return json;
        start += "\"outstr\":\"".length();
        int end = json.indexOf("\"", start);
        if (end == -1) return json;
        return json.substring(start, end);
    }
}
