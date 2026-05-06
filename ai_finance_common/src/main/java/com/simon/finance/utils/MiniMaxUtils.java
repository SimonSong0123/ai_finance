package com.simon.finance.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * MiniMax大模型工具类
 * 用于调用MiniMax API进行财务报表智能分析
 */
public class MiniMaxUtils {

    private static final Logger logger = LoggerFactory.getLogger(MiniMaxUtils.class);

    // MiniMax API地址
    private static final String API_URL = "https://api.minimax.chat/v1/text/chatcompletion_pro";

    // 超时时间（毫秒）
    private static final int TIMEOUT = 120000;

    /**
     * 调用MiniMax大模型进行对话
     *
     * @param apiKey     MiniMax API密钥
     * @param userMessage 用户消息
     * @param systemPrompt 系统提示词（可选）
     * @return AI回复内容
     */
    public static String chat(String apiKey, String userMessage, String systemPrompt) {
        return chat(apiKey, userMessage, systemPrompt, "abab5.5-chat", 0.7, 512);
    }

    /**
     * 调用MiniMax大模型进行对话（完整参数）
     *
     * @param apiKey      MiniMax API密钥
     * @param userMessage 用户消息
     * @param systemPrompt 系统提示词
     * @param model       模型名称
     * @param temperature 温度参数（0-1，越高越随机）
     * @param maxTokens   最大Token数
     * @return AI回复内容
     */
    public static String chat(String apiKey, String userMessage, String systemPrompt,
                             String model, double temperature, int maxTokens) {
        CloseableHttpClient httpClient = null;
        try {
            httpClient = HttpClientBuilder.create()
                    .setDefaultRequestConfig(RequestConfig.custom()
                            .setConnectTimeout(TIMEOUT)
                            .setSocketTimeout(TIMEOUT)
                            .build())
                    .build();

            HttpPost httpPost = new HttpPost(API_URL);
            httpPost.addHeader("Content-Type", "application/json");
            httpPost.addHeader("Authorization", "Bearer " + apiKey);

            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model);
            requestBody.put("temperature", temperature);
            requestBody.put("max_tokens", maxTokens);

            // 构建消息列表
            JSONArray messages = new JSONArray();

            // 添加系统提示词
            if (systemPrompt != null && !systemPrompt.isEmpty()) {
                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("name", "financial_assistant");
                systemMessage.put("content", systemPrompt);
                messages.add(systemMessage);
            }

            // 添加用户消息
            JSONObject userMessageObj = new JSONObject();
            userMessageObj.put("role", "user");
            userMessageObj.put("name", "user");
            userMessageObj.put("content", userMessage);
            messages.add(userMessageObj);

            requestBody.put("messages", messages);

            httpPost.setEntity(new StringEntity(requestBody.toJSONString(), StandardCharsets.UTF_8));

            logger.info("MiniMax API请求: {}", requestBody.toJSONString());

            HttpResponse response = httpClient.execute(httpPost);
            String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

            logger.info("MiniMax API响应: {}", responseBody);

            // 解析响应
            JSONObject jsonResponse = JSON.parseObject(responseBody);
            if (jsonResponse.containsKey("choices") && jsonResponse.getJSONArray("choices").size() > 0) {
                JSONObject choice = jsonResponse.getJSONArray("choices").getJSONObject(0);
                if (choice.containsKey("messages") && choice.getJSONArray("messages").size() > 0) {
                    return choice.getJSONArray("messages").getJSONObject(0).getString("content");
                }
            }

            // 备用解析方式
            if (jsonResponse.containsKey("choices")) {
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices.size() > 0) {
                    JSONObject firstChoice = choices.getJSONObject(0);
                    if (firstChoice.containsKey("message")) {
                        return firstChoice.getJSONObject("message").getString("content");
                    }
                }
            }

            return null;

        } catch (Exception e) {
            logger.error("调用MiniMax API失败", e);
            return "抱歉，AI服务暂时不可用，请稍后再试。错误信息: " + e.getMessage();
        } finally {
            if (httpClient != null) {
                try {
                    httpClient.close();
                } catch (IOException e) {
                    logger.error("关闭HTTP客户端失败", e);
                }
            }
        }
    }

    /**
     * 财务报表分析的默认系统提示词
     */
    public static String getFinancialSystemPrompt() {
        return "你是一个专业的财务报表分析助手，擅长分析和解读各种财务报表，" +
               "包括资产负债表、利润表、现金流量表等。你能够：\n" +
               "1. 分析财务数据的趋势和变化\n" +
               "2. 计算各种财务指标（如毛利率、净利率、资产负债率等）\n" +
               "3. 提供财务健康状况评估\n" +
               "4. 识别潜在的财务风险和机会\n" +
               "5. 用简洁易懂的语言解释复杂的财务概念\n\n" +
               "请基于提供的数据进行分析，并给出专业的建议。";
    }

    /**
     * 构建财务报表查询的提示词
     *
     * @param reportType 报表类型（月报/季报/年报）
     * @param dateRange  日期范围
     * @param query       查询内容
     * @return 构造好的提示词
     */
    public static String buildFinancialQueryPrompt(String reportType, String dateRange, String query) {
        return String.format("请分析%s（%s）的财务数据：\n\n%s", reportType, dateRange, query);
    }

    /**
     * 解析AI返回的财务分析结果
     *
     * @param aiResponse AI回复内容
     * @return 解析后的结构化数据
     */
    public static Map<String, Object> parseFinancialAnalysis(String aiResponse) {
        Map<String, Object> result = new HashMap<>();
        result.put("rawResponse", aiResponse);
        result.put("timestamp", new Date());

        // 可以添加更多解析逻辑来提取结构化数据
        // 例如：提取关键财务指标、趋势分析等

        return result;
    }

    /**
     * 流式调用MiniMax大模型（模拟实现，实际需要根据API支持情况）
     */
    public static void chatStream(String apiKey, String userMessage, String systemPrompt,
                                  StreamCallback callback) {
        // 这里可以实现流式调用的逻辑
        // MiniMax可能支持SSE流式响应
        String response = chat(apiKey, userMessage, systemPrompt);
        if (callback != null) {
            callback.onMessage(response);
            callback.onComplete();
        }
    }

    /**
     * 流式回调接口
     */
    public interface StreamCallback {
        void onMessage(String message);
        void onComplete();
        void onError(Exception e);
    }
}
