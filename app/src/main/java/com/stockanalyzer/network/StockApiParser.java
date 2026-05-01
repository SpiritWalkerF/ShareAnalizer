package com.stockanalyzer.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * 东方财富 API JSON 解析器
 */
public class StockApiParser {

    /**
     * 解析实时行情
     */
    public static StockQuote parseQuote(String json, String code) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject data = root.getAsJsonObject("data");
        if (data == null) return null;

        StockQuote quote = new StockQuote();
        quote.setCode(code);

        quote.setName(getStr(data, "f58"));
        quote.setPrice(getDouble(data, "f43"));
        quote.setChange(getDouble(data, "f169"));
        quote.setChangePercent(getDouble(data, "f170"));
        quote.setOpen(getDouble(data, "f46"));
        quote.setHigh(getDouble(data, "f44"));
        quote.setLow(getDouble(data, "f45"));
        quote.setPreClose(getDouble(data, "f60"));
        quote.setVolume(getDouble(data, "f47"));
        quote.setPe(getDouble(data, "f162"));
        quote.setTurnoverRate(getDouble(data, "f168"));

        if (quote.getPrice() == 0) {
            return null;
        }

        return quote;
    }

    /**
     * 解析搜索建议结果
     */
    public static List<StockQuote> parseSearchResults(String json) {
        List<StockQuote> results = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject data = root.getAsJsonObject("data");
            if (data == null) return results;

            JsonArray diff = data.getAsJsonArray("diff");
            if (diff == null) return results;

            for (int i = 0; i < diff.size(); i++) {
                JsonObject item = diff.get(i).getAsJsonObject();
                StockQuote q = new StockQuote();
                String type = item.has("type") ? item.get("type").getAsString() : "0";
                String code = getStr(item, "code");
                if ("1".equals(type)) {
                    String prefix = code.startsWith("6") ? "sh" : "sz";
                    q.setCode(prefix + code);
                    q.setName(getStr(item, "name"));
                    results.add(q);
                }
            }
        } catch (Exception e) {
            // 解析失败返回空列表
        }
        return results;
    }

    /**
     * 解析历史K线数据
     */
    public static List<StockQuote.KLinePoint> parseKLineHistory(String json) {
        List<StockQuote.KLinePoint> points = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject data = root.getAsJsonObject("data");
            if (data == null) return points;

            JsonArray klines = data.getAsJsonArray("klines");
            if (klines == null) return points;

            for (int i = 0; i < klines.size(); i++) {
                String line = klines.get(i).getAsString();
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                StockQuote.KLinePoint point = new StockQuote.KLinePoint();
                point.date = parts[0];
                point.open = parseDouble(parts[1]);
                point.close = parseDouble(parts[2]);
                point.high = parseDouble(parts[3]);
                point.low = parseDouble(parts[4]);
                point.volume = parseDouble(parts[5]);
                points.add(point);
            }
        } catch (Exception e) {
            // 解析失败返回空列表
        }
        return points;
    }

    private static String getStr(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return "";
    }

    private static double getDouble(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsDouble();
        }
        return 0;
    }

    private static double parseDouble(String str) {
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
