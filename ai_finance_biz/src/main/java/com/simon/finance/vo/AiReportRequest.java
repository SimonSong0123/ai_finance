package com.simon.finance.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * AI报表请求参数
 */
@Data
public class AiReportRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户消息/问题
     */
    private String message;

    /**
     * 会话ID（用于保持上下文）
     */
    private String sessionId;

    /**
     * 报表类型：monthly-月报, quarterly-季报, yearly-年报
     */
    private String reportType;

    /**
     * 开始日期（格式：yyyy-MM-dd）
     */
    private String startDate;

    /**
     * 结束日期（格式：yyyy-MM-dd）
     */
    private String endDate;

    /**
     * 是否需要结合报表数据回答
     */
    private Boolean withReportData;

    /**
     * 对话模型温度参数（0-1）
     */
    private Double temperature;

    /**
     * 最大生成Token数
     */
    private Integer maxTokens;

    public AiReportRequest() {
        this.withReportData = false;
        this.temperature = 0.7;
        this.maxTokens = 1024;
    }
}
