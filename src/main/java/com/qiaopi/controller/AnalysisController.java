package com.qiaopi.controller;

import com.qiaopi.result.AnalysisResultDTO;
import com.qiaopi.result.Result;
import com.qiaopi.service.AnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    @Autowired
    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public Result<AnalysisResultDTO> analyze(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("分析文本不能为空");
        }
        if (text.length() > 5000) {
            throw new IllegalArgumentException("文本长度不能超过5000字");
        }
        AnalysisResultDTO result = analysisService.analyzeText2(text);
        return Result.success(result);
    }
}
