package com.qiaopi.result;

import java.io.Serializable;

/**
 * DeepSeek 分析结果 DTO
 */
public class AnalysisResultDTO implements Serializable {

    /** 翻译内容（白话文翻译） */
    private String translation;

    /** 历史分析 */
    private String historicalAnalysis;

    public AnalysisResultDTO() {}

    public AnalysisResultDTO(String translation, String historicalAnalysis) {
        this.translation = translation;
        this.historicalAnalysis = historicalAnalysis;
    }

    public String getTranslation() { return translation; }
    public void setTranslation(String translation) { this.translation = translation; }

    public String getHistoricalAnalysis() { return historicalAnalysis; }
    public void setHistoricalAnalysis(String historicalAnalysis) { this.historicalAnalysis = historicalAnalysis; }
}
