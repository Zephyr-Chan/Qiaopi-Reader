package com.qiaopi.service.impl;

import com.qiaopi.result.AnalysisResultDTO;
import com.qiaopi.service.AnalysisService;
import com.qiaopi.utils.DeepSeekUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnalysisServiceImpl implements AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisServiceImpl.class);

    private final DeepSeekUtils deepSeekUtils;

    private static final String ANALYSIS_PROMPT =
            "你是一个专业的历史文献翻译助手，精通中国近现代侨批文化和华侨历史。\n\n" +
            "请对以下侨批文本进行全面分析，完成以下任务：\n\n" +
            "1. **翻译为现代中文**：将原文翻译为通俗易懂的现代白话文，保留人名地名，对古旧货币单位加括号注明\n" +
            "2. **解释每一句含义**：逐句解释原文中每句话的意思\n" +
            "3. **推测历史背景**：推断写作年代，分析当时国内外历史背景、经济状况、社会文化\n" +
            "4. **给出可能的真实意思**：结合当时的社会环境，分析作者字里行间可能隐含的真实意图和情感\n" +
            "5. **给出置信度**：对以上分析的准确性给出0-100的置信度评分\n\n" +
            "请严格按照以下JSON格式输出，不要添加任何JSON之外的内容（不要markdown代码块标记）：\n" +
            "{\n" +
            "  \"modern_translation\": \"现代中文翻译全文\",\n" +
            "  \"sentence_explanations\": [\"第一句解释\", \"第二句解释\"],\n" +
            "  \"historical_background\": \"历史背景分析\",\n" +
            "  \"real_meaning\": \"可能的真实意思\",\n" +
            "  \"confidence\": 85\n" +
            "}";

    @Autowired
    public AnalysisServiceImpl(DeepSeekUtils deepSeekUtils) {
        this.deepSeekUtils = deepSeekUtils;
    }
    @Override
    public AnalysisResultDTO analyzeText2(String convertedText) {
        String resp = deepSeekUtils.testSimpleRequest(ANALYSIS_PROMPT + convertedText);
        return new AnalysisResultDTO(resp, "simple request");
    }


}
