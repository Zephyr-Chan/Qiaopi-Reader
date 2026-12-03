package com.qiaopi.controller;

import com.qiaopi.result.OcrResultDTO;
import com.qiaopi.result.Result;
import com.qiaopi.service.OcrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ocr")
public class OcrController {

    private final OcrService ocrService;

    @Autowired
    public OcrController(OcrService ocrService) {
        this.ocrService = ocrService;
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public Result<OcrResultDTO> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件为空，请检查参数");
        }
        OcrResultDTO result = ocrService.recognizeAndConvert(file);
        return Result.success(result);
    }
}
