package com.stockanalyzer.presenter;

import org.junit.Test;
import static org.junit.Assert.*;

public class TechnicalAnalyzerTest {

    private double[] generateUptrendData(int days) {
        double[] prices = new double[days];
        prices[0] = 10.0;
        for (int i = 1; i < days; i++) {
            prices[i] = prices[i - 1] + 0.05 + (Math.random() - 0.4) * 0.1;
        }
        return prices;
    }

    private double[] generateDowntrendData(int days) {
        double[] prices = new double[days];
        prices[0] = 20.0;
        for (int i = 1; i < days; i++) {
            prices[i] = prices[i - 1] - 0.05 + (Math.random() - 0.6) * 0.1;
        }
        return prices;
    }

    @Test
    public void testMA_CorrectCalculation() {
        double[] prices = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        double[] ma3 = TechnicalAnalyzer.calculateMA(prices, 3);

        assertEquals(8, ma3.length);
        assertEquals(2.0, ma3[0], 0.001);
        assertEquals(3.0, ma3[1], 0.001);
        assertEquals(9.0, ma3[6], 0.001);
    }

    @Test
    public void testMA_InsufficientData() {
        double[] prices = {1, 2, 3};
        double[] ma5 = TechnicalAnalyzer.calculateMA(prices, 5);
        assertEquals(0, ma5.length);
    }

    @Test
    public void testMACD_ReturnsThreeArrays() {
        double[] prices = generateUptrendData(100);
        double[][] macd = TechnicalAnalyzer.calculateMACD(prices);

        assertEquals(3, macd.length);
        assertEquals(100, macd[0].length);
        assertEquals(100, macd[1].length);
        assertEquals(100, macd[2].length);
    }

    @Test
    public void testRSI_ReturnsCorrectLength() {
        double[] prices = generateUptrendData(50);
        double[] rsi = TechnicalAnalyzer.calculateRSI(prices, 14);

        assertEquals(50 - 14, rsi.length);
    }

    @Test
    public void testRSI_ValueInRange() {
        double[] prices = generateUptrendData(100);
        double[] rsi = TechnicalAnalyzer.calculateRSI(prices, 14);

        for (double val : rsi) {
            assertTrue("RSI should be between 0 and 100, got " + val, val >= 0 && val <= 100);
        }
    }

    @Test
    public void testAnalyze_Uptrend_GivesBuyOrHoldSignal() {
        double[] prices = generateUptrendData(100);
        double[] volumes = new double[100];

        TechnicalAnalyzer.Signal signal = TechnicalAnalyzer.analyze(prices, volumes);

        assertNotNull(signal.type);
        assertNotEquals("Uptrend should not give SELL signal",
                TechnicalAnalyzer.SignalType.SELL, signal.type);
        assertFalse("Should have analysis reasons", signal.reasons.isEmpty());
    }

    @Test
    public void testAnalyze_Downtrend_GivesSellOrHoldSignal() {
        double[] prices = generateDowntrendData(100);
        double[] volumes = new double[100];

        TechnicalAnalyzer.Signal signal = TechnicalAnalyzer.analyze(prices, volumes);

        assertNotNull(signal.type);
        assertNotEquals("Downtrend should not give BUY signal",
                TechnicalAnalyzer.SignalType.BUY, signal.type);
        assertFalse("Should have analysis reasons", signal.reasons.isEmpty());
    }

    @Test
    public void testAnalyze_SignalContainsRequiredFields() {
        double[] prices = generateUptrendData(100);
        double[] volumes = new double[100];

        TechnicalAnalyzer.Signal signal = TechnicalAnalyzer.analyze(prices, volumes);

        assertTrue("MA5 should be positive", signal.ma5 > 0);
        assertTrue("RSI should be between 0-100", signal.rsi >= 0 && signal.rsi <= 100);
        assertTrue("Should have at least 2 reasons", signal.reasons.size() >= 2);
    }
}
