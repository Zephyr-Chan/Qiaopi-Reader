package com.qiaopi.service;

import com.qiaopi.result.AnalysisResultDTO;

public interface AnalysisService {

    /**
     * 对侨批简体文本进行翻译和历史分析
     *
     * @param convertedText 繁简转换后的侨批文本
     * @return 翻译内容 + 历史分析
     */
    AnalysisResultDTO analyzeText2(String convertedText);

}
