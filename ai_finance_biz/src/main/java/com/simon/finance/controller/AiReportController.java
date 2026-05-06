package com.simon.finance.controller;

import com.simon.finance.service.AiReportService;
import com.simon.finance.vo.AiReportRequest;
import com.simon.finance.vo.AiReportResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI财务报表控制器
 */
@Api(tags = "AI财务报表接口")
@RestController
@RequestMapping("/api/ai/report")
@CrossOrigin(origins = "*")
public class AiReportController {

    private static final Logger logger = LoggerFactory.getLogger(AiReportController.class);

    @Autowired
    private AiReportService aiReportService;

    /**
     * 智能问答接口
     */
    @ApiOperation("智能问答")
    @PostMapping("/chat")
    public AiReportResponse chat(@RequestBody AiReportRequest request) {
        logger.info("收到AI问答请求: {}", request);
        return aiReportService.chat(request);
    }

    /**
     * 获取报表数据
     */
    @ApiOperation("获取报表数据")
    @GetMapping("/data")
    public AiReportResponse getReportData(
            @RequestParam String reportType,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            Map<String, Object> data = aiReportService.getReportData(reportType, startDate, endDate);
            return AiReportResponse.success("获取成功", data.toString());
        } catch (Exception e) {
            logger.error("获取报表数据异常", e);
            return AiReportResponse.fail("获取报表数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取对话历史
     */
    @ApiOperation("获取对话历史")
    @GetMapping("/history")
    public AiReportResponse getChatHistory(@RequestParam String sessionId) {
        try {
            List<Map<String, String>> history = aiReportService.getChatHistory(sessionId);
            return AiReportResponse.success("获取成功", history.toString());
        } catch (Exception e) {
            logger.error("获取对话历史异常", e);
            return AiReportResponse.fail("获取对话历史失败: " + e.getMessage());
        }
    }

    /**
     * 清空对话历史
     */
    @ApiOperation("清空对话历史")
    @PostMapping("/clear-history")
    public AiReportResponse clearChatHistory(@RequestBody Map<String, String> params) {
        try {
            String sessionId = params.get("sessionId");
            aiReportService.clearChatHistory(sessionId);
            return AiReportResponse.success("清空成功");
        } catch (Exception e) {
            logger.error("清空对话历史异常", e);
            return AiReportResponse.fail("清空对话历史失败: " + e.getMessage());
        }
    }

    /**
     * 导出财务报表
     */
    @ApiOperation("导出财务报表")
    @GetMapping("/export")
    public AiReportResponse exportReport(
            @RequestParam String reportType,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "excel") String format) {
        try {
            String filePath = aiReportService.exportReport(reportType, startDate, endDate, format);
            return AiReportResponse.success("导出成功", filePath);
        } catch (Exception e) {
            logger.error("导出报表异常", e);
            return AiReportResponse.fail("导出报表失败: " + e.getMessage());
        }
    }

    /**
     * 获取财务指标
     */
    @ApiOperation("获取财务指标")
    @GetMapping("/indicators")
    public AiReportResponse getFinancialIndicators(
            @RequestParam String reportType,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            Map<String, Object> indicators = aiReportService.getFinancialIndicators(reportType, startDate, endDate);
            return AiReportResponse.success("获取成功", indicators.toString());
        } catch (Exception e) {
            logger.error("获取财务指标异常", e);
            return AiReportResponse.fail("获取财务指标失败: " + e.getMessage());
        }
    }

    /**
     * 生成报告摘要
     */
    @ApiOperation("生成报告摘要")
    @GetMapping("/summary")
    public AiReportResponse generateReportSummary(
            @RequestParam String reportType,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            String summary = aiReportService.generateReportSummary(reportType, startDate, endDate);
            return AiReportResponse.success(summary);
        } catch (Exception e) {
            logger.error("生成报告摘要异常", e);
            return AiReportResponse.fail("生成报告摘要失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查
     */
    @ApiOperation("健康检查")
    @GetMapping("/health")
    public AiReportResponse health() {
        return AiReportResponse.success("服务正常运行");
    }
}
