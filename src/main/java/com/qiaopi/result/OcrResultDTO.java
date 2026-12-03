package com.qiaopi.result;

import java.io.Serializable;

/**
 * OCR 识别结果 DTO
 */
public class OcrResultDTO implements Serializable {

    /** 原始 OCR 识别文本 */
    private String originalText;

    /** 繁简转换后的文本 */
    private String convertedText;

    public OcrResultDTO() {}

    public OcrResultDTO(String originalText, String convertedText) {
        this.originalText = originalText;
        this.convertedText = convertedText;
    }

    public String getOriginalText() { return originalText; }
    public void setOriginalText(String originalText) { this.originalText = originalText; }

    public String getConvertedText() { return convertedText; }
    public void setConvertedText(String convertedText) { this.convertedText = convertedText; }
}
