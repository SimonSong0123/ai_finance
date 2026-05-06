package com.simon.finance.service.impl;

import com.simon.finance.service.AiReportService;
import com.simon.finance.utils.MiniMaxUtils;
import com.simon.finance.vo.AiReportRequest;
import com.simon.finance.vo.AiReportResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI财务报表服务实现类
 */
@Service
public class AiReportServiceImpl implements AiReportService {

    private static final Logger logger = LoggerFactory.getLogger(AiReportServiceImpl.class);

    // MiniMax API密钥（从配置读取）
    @Value("${minimax.api.key:}")
    private String miniMaxApiKey;

    // 会话历史存储（生产环境建议使用Redis）
    private final Map<String, List<Map<String, String>>> chatHistories = new ConcurrentHashMap<>();

    // 对话历史最大条数
    private static final int MAX_HISTORY_SIZE = 50;

    @Override
    public AiReportResponse chat(AiReportRequest request) {
        AiReportResponse response = new AiReportResponse();

        try {
            String sessionId = request.getSessionId();
            if (sessionId == null || sessionId.isEmpty()) {
                sessionId = UUID.randomUUID().toString();
                response.setSessionId(sessionId);
            }

            // 保存用户消息到历史
            saveToHistory(sessionId, "user", request.getMessage());

            // 构建提示词
            String systemPrompt = buildSystemPrompt(request);
            String userMessage = request.getMessage();

            // 如果有报表数据上下文，添加到消息中
            if (request.getReportType() != null && request.getStartDate() != null) {
                Map<String, Object> reportData = getReportData(
                    request.getReportType(),
                    request.getStartDate(),
                    request.getEndDate()
                );
                if (reportData != null && !reportData.isEmpty()) {
                    userMessage = String.format("%s\n\n参考财务数据：\n%s",
                        request.getMessage(),
                        formatReportDataForAI(reportData));
                }
            }

            // 调用MiniMax API
            String aiResponse = MiniMaxUtils.chat(miniMaxApiKey, userMessage, systemPrompt);

            // 保存AI回复到历史
            saveToHistory(sessionId, "assistant", aiResponse);

            response.setMessage(aiResponse);
            response.setSuccess(true);

        } catch (Exception e) {
            logger.error("AI对话服务异常", e);
            response.setSuccess(false);
            response.setMessage("服务异常: " + e.getMessage());
        }

        return response;
    }

    @Override
    public Map<String, Object> getReportData(String reportType, String startDate, String endDate) {
        Map<String, Object> data = new HashMap<>();

        try {
            // 这里应该从数据库查询真实的财务数据
            // 暂时使用模拟数据演示
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            data.put("reportType", reportType);
            data.put("startDate", startDate);
            data.put("endDate", endDate);
            data.put("generateTime", sdf.format(new Date()));

            // 模拟财务报表数据
            Map<String, Object> balanceSheet = new HashMap<>();
            balanceSheet.put("totalAssets", 50000000.00);
            balanceSheet.put("totalLiabilities", 20000000.00);
            balanceSheet.put("totalEquity", 30000000.00);
            balanceSheet.put("currentAssets", 25000000.00);
            balanceSheet.put("fixedAssets", 25000000.00);

            Map<String, Object> incomeStatement = new HashMap<>();
            incomeStatement.put("revenue", 15000000.00);
            incomeStatement.put("costOfSales", 9000000.00);
            incomeStatement.put("grossProfit", 6000000.00);
            incomeStatement.put("operatingExpenses", 2000000.00);
            incomeStatement.put("netProfit", 3500000.00);

            Map<String, Object> cashFlow = new HashMap<>();
            cashFlow.put("operatingCashFlow", 4000000.00);
            cashFlow.put("investingCashFlow", -1500000.00);
            cashFlow.put("financingCashFlow", -500000.00);
            cashFlow.put("netCashFlow", 2000000.00);

            data.put("balanceSheet", balanceSheet);
            data.put("incomeStatement", incomeStatement);
            data.put("cashFlow", cashFlow);

            // 计算财务指标
            Map<String, Object> indicators = new HashMap<>();
            indicators.put("grossProfitMargin", 40.0);  // 毛利率
            indicators.put("netProfitMargin", 23.33);  // 净利润率
            indicators.put("debtRatio", 40.0);          // 资产负债率
            indicators.put("currentRatio", 2.0);        // 流动比率
            indicators.put("quickRatio", 1.5);          // 速动比率
            indicators.put("roe", 11.67);               // 净资产收益率

            data.put("indicators", indicators);

        } catch (Exception e) {
            logger.error("获取报表数据异常", e);
        }

        return data;
    }

    @Override
    public List<Map<String, String>> getChatHistory(String sessionId) {
        return chatHistories.getOrDefault(sessionId, new ArrayList<>());
    }

    @Override
    public void clearChatHistory(String sessionId) {
        chatHistories.remove(sessionId);
    }

    @Override
    public String exportReport(String reportType, String startDate, String endDate, String format) {
        // 导出报表逻辑（可扩展为Excel/PDF生成）
        logger.info("导出报表: type={}, startDate={}, endDate={}, format={}",
            reportType, startDate, endDate, format);

        Map<String, Object> data = getReportData(reportType, startDate, endDate);
        // 这里应该调用具体的导出服务

        return "/exports/report_" + System.currentTimeMillis() + "." + format;
    }

    @Override
    public Map<String, Object> getFinancialIndicators(String reportType, String startDate, String endDate) {
        Map<String, Object> data = getReportData(reportType, startDate, endDate);
        return (Map<String, Object>) data.getOrDefault("indicators", new HashMap<>());
    }

    @Override
    public String generateReportSummary(String reportType, String startDate, String endDate) {
        Map<String, Object> data = getReportData(reportType, startDate, endDate);
        String formattedData = formatReportDataForAI(data);

        String prompt = String.format(
            "请根据以下财务数据，生成一份简洁的财务分析摘要（不超过500字）：\n\n%s",
            formattedData
        );

        return MiniMaxUtils.chat(miniMaxApiKey, prompt, MiniMaxUtils.getFinancialSystemPrompt());
    }

    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(AiReportRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(MiniMaxUtils.getFinancialSystemPrompt());

        if (request.getReportType() != null) {
            prompt.append("\n\n当前分析的报表类型: ").append(request.getReportType());
        }

        return prompt.toString();
    }

    /**
     * 保存消息到历史记录
     */
    private void saveToHistory(String sessionId, String role, String content) {
        List<Map<String, String>> history = chatHistories.computeIfAbsent(sessionId, k -> new ArrayList<>());

        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        message.put("timestamp", String.valueOf(System.currentTimeMillis()));

        history.add(message);

        // 限制历史记录条数
        if (history.size() > MAX_HISTORY_SIZE) {
            history.remove(0);
        }
    }

    /**
     * 格式化财务数据供AI分析
     */
    private String formatReportDataForAI(Map<String, Object> data) {
        StringBuilder sb = new StringBuilder();

        if (data.containsKey("balanceSheet")) {
            sb.append("【资产负债表】\n");
            Map<String, Object> bs = (Map<String, Object>) data.get("balanceSheet");
            bs.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
            sb.append("\n");
        }

        if (data.containsKey("incomeStatement")) {
            sb.append("【利润表】\n");
            Map<String, Object> is = (Map<String, Object>) data.get("incomeStatement");
            is.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
            sb.append("\n");
        }

        if (data.containsKey("cashFlow")) {
            sb.append("【现金流量表】\n");
            Map<String, Object> cf = (Map<String, Object>) data.get("cashFlow");
            cf.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
            sb.append("\n");
        }

        if (data.containsKey("indicators")) {
            sb.append("【财务指标】\n");
            Map<String, Object> ind = (Map<String, Object>) data.get("indicators");
            ind.forEach((k, v) -> sb.append(k).append(": ").append(v).append("%\n"));
        }

        return sb.toString();
    }
}
