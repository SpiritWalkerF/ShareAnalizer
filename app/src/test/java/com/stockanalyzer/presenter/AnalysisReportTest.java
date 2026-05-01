package com.stockanalyzer.presenter;

import org.junit.Test;
import static org.junit.Assert.*;

public class AnalysisReportTest {

    private TechnicalAnalyzer.Signal createTestSignal(TechnicalAnalyzer.SignalType type) {
        TechnicalAnalyzer.Signal signal = new TechnicalAnalyzer.Signal();
        signal.type = type;
        signal.ma5 = 8.48;
        signal.ma10 = 8.55;
        signal.ma20 = 8.61;
        signal.ma60 = 9.10;
        signal.macdDif = -0.012;
        signal.macdDea = -0.008;
        signal.macdHist = -0.008;
        signal.rsi = 45.3;
        signal.reasons.add("测试原因");
        return signal;
    }

    @Test
    public void testReport_ContainsStockInfo() {
        String report = AnalysisReport.generateReport(
                "浦发银行", "sh600000", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));

        assertTrue("Report should contain stock code", report.contains("600000"));
        assertTrue("Report should contain stock name", report.contains("浦发银行"));
    }

    @Test
    public void testReport_ContainsSignalText() {
        String buyReport = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.BUY));
        assertTrue("BUY report should contain 买入", buyReport.contains("买入"));

        String sellReport = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.SELL));
        assertTrue("SELL report should contain 卖出", sellReport.contains("卖出"));

        String holdReport = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));
        assertTrue("HOLD report should contain 持有", holdReport.contains("持有"));
    }

    @Test
    public void testReport_ContainsMAAnalysis() {
        String report = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));

        assertTrue("Report should contain MA analysis", report.contains("MA5"));
        assertTrue("Report should contain MA20", report.contains("MA20"));
        assertTrue("Report should contain trend direction", report.contains("趋势"));
    }

    @Test
    public void testReport_ContainsMACDAnalysis() {
        String report = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));

        assertTrue("Report should contain DIF", report.contains("DIF"));
        assertTrue("Report should contain DEA", report.contains("DEA"));
    }

    @Test
    public void testReport_ContainsRSIAnalysis() {
        String report = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));

        assertTrue("Report should contain RSI", report.contains("RSI"));
    }

    @Test
    public void testReport_ContainsAdvice() {
        String report = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));

        assertTrue("Report should contain advice section", report.contains("操作建议"));
    }

    @Test
    public void testReport_NotEmpty() {
        String report = AnalysisReport.generateReport(
                "测试", "sh000001", null, createTestSignal(TechnicalAnalyzer.SignalType.HOLD));

        assertNotNull(report);
        assertTrue("Report should not be empty", report.length() > 50);
    }
}
