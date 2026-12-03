package com.qiaopi.service;

import com.qiaopi.result.OcrResultDTO;
import org.springframework.web.multipart.MultipartFile;

public interface OcrService {

    /**
     * OCR 识别并转换
     *
     * @param file 上传的图片文件
     * @return OCR 识别结果（原文 + 简体转换）
     */
    OcrResultDTO recognizeAndConvert(MultipartFile file);
}
