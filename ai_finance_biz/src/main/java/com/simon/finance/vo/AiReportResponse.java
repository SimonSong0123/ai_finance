package com.simon.finance.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * AI报表响应结果
 */
@Data
public class AiReportResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 响应消息/AI回复内容
     */
    private String message;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 错误码（失败时返回）
     */
    private String errorCode;

    /**
     * 响应时间戳
     */
    private Long timestamp;

    /**
     * 额外数据
     */
    private Object data;

    public AiReportResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public static AiReportResponse success(String message) {
        AiReportResponse response = new AiReportResponse();
        response.setSuccess(true);
        response.setMessage(message);
        return response;
    }

    public static AiReportResponse success(String message, String sessionId) {
        AiReportResponse response = success(message);
        response.setSessionId(sessionId);
        return response;
    }

    public static AiReportResponse fail(String message) {
        AiReportResponse response = new AiReportResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    public static AiReportResponse fail(String errorCode, String message) {
        AiReportResponse response = fail(message);
        response.setErrorCode(errorCode);
        return response;
    }
}
