package com.simon.finance.service;

import com.simon.finance.vo.AiReportRequest;
import com.simon.finance.vo.AiReportResponse;

import java.util.List;
import java.util.Map;

/**
 * AI财务报表服务接口
 */
public interface AiReportService {

    /**
     * 智能问答
     *
     * @param request 问答请求
     * @return 问答响应
     */
    AiReportResponse chat(AiReportRequest request);

    /**
     * 获取财务报表数据
     *
     * @param reportType 报表类型
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 报表数据
     */
    Map<String, Object> getReportData(String reportType, String startDate, String endDate);

    /**
     * 获取对话历史
     *
     * @param sessionId 会话ID
     * @return 对话历史列表
     */
    List<Map<String, String>> getChatHistory(String sessionId);

    /**
     * 清空对话历史
     *
     * @param sessionId 会话ID
     */
    void clearChatHistory(String sessionId);

    /**
     * 导出财务报表
     *
     * @param reportType 报表类型
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param format     导出格式（excel/pdf）
     * @return 文件路径
     */
    String exportReport(String reportType, String startDate, String endDate, String format);

    /**
     * 获取财务指标分析
     *
     * @param reportType 报表类型
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 财务指标分析结果
     */
    Map<String, Object> getFinancialIndicators(String reportType, String startDate, String endDate);

    /**
     * 生成财务报告摘要
     *
     * @param reportType 报表类型
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 报告摘要
     */
    String generateReportSummary(String reportType, String startDate, String endDate);
}
