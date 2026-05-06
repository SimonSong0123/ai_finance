package com.simon.finance;

import com.yinshan.finance.utils.MiniMaxUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * MiniMax API集成测试
 */
@SpringBootTest
public class MiniMaxTest {

    @Value("${minimax.api.key:}")
    private String apiKey;

    @Test
    public void testChat() {
        // 测试对话功能
        String response = MiniMaxUtils.chat(
            apiKey,
            "你好，请介绍一下你自己",
            "你是一个专业的财务报表分析助手。"
        );

        System.out.println("AI回复: " + response);
    }

    @Test
    public void testFinancialAnalysis() {
        // 测试财务分析功能
        String prompt = "请分析以下财务数据并给出建议：\n" +
                       "收入: 1500万\n" +
                       "成本: 900万\n" +
                       "费用: 150万\n" +
                       "净利润: 350万";

        String response = MiniMaxUtils.chat(
            apiKey,
            prompt,
            MiniMaxUtils.getFinancialSystemPrompt()
        );

        System.out.println("财务分析结果: " + response);
    }

    @Test
    public void testBuildPrompt() {
        // 测试提示词构建
        String prompt = MiniMaxUtils.buildFinancialQueryPrompt(
            "月度报表",
            "2024-01",
            "本月收入情况如何？"
        );

        System.out.println("构建的提示词: " + prompt);
    }
}
