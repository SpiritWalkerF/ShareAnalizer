package com.stockanalyzer.network;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 东方财富 HTTP API 客户端
 */
public class StockApiClient {

    private static final String EASTMONEY_QUOTE_URL = "https://push2.eastmoney.com/api/qt/stock/get";
    private static final String EASTMONEY_KLINE_URL = "https://push2his.eastmoney.com/api/qt/stock/kline/get";
    private static final String EASTMONEY_SEARCH_URL = "https://searchapi.eastmoney.com/api/suggest/get";
    private static final String REFERER = "https://quote.eastmoney.com/";

    private final OkHttpClient client;
    private static StockApiClient instance;

    public static synchronized StockApiClient getInstance() {
        if (instance == null) {
            instance = new StockApiClient();
        }
        return instance;
    }

    private StockApiClient() {
        client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 获取单只股票实时行情
     * @param code 股票代码，如 "sh600000"
     */
    public void getStockQuote(String code, StockApiCallback<StockQuote> callback) {
        String url = EASTMONEY_QUOTE_URL +
                "?secid=" + code +
                "&fields=f43,f44,f45,f46,f47,f48,f57,f58,f60,f116,f117,f162,f168,f169,f170";

        Request request = new Request.Builder()
                .url(url)
                .header("Referer", REFERER)
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("网络请求失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    callback.onError("HTTP错误: " + response.code());
                    return;
                }
                String body = response.body().string();
                StockQuote quote = StockApiParser.parseQuote(body, code);
                if (quote != null) {
                    callback.onSuccess(quote);
                } else {
                    callback.onError("数据解析失败或股票停牌");
                }
            }
        });
    }

    /**
     * 获取历史K线数据
     * @param code 股票代码
     * @param days 天数
     */
    public void getHistory(String code, int days, StockApiCallback<List<StockQuote.KLinePoint>> callback) {
        String url = EASTMONEY_KLINE_URL +
                "?secid=" + code +
                "&fields1=f1,f2,f3,f4,f5,f6" +
                "&fields2=f51,f52,f53,f54,f55,f56,f57" +
                "&klt=101" +
                "&fqt=1" +
                "&lmt=" + days +
                "&end=20500101" +
                "&ut=fa5fd1943c7b386f172d6893dbbd1";

        Request request = new Request.Builder()
                .url(url)
                .header("Referer", REFERER)
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("网络请求失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    callback.onError("HTTP错误: " + response.code());
                    return;
                }
                String body = response.body().string();
                List<StockQuote.KLinePoint> points = StockApiParser.parseKLineHistory(body);
                callback.onSuccess(points);
            }
        });
    }

    /**
     * 搜索股票
     * @param keyword 搜索关键词
     */
    public void searchStock(String keyword, StockApiCallback<List<StockQuote>> callback) {
        String url = EASTMONEY_SEARCH_URL +
                "?input=" + keyword +
                "&type=14" +
                "&token=6771A096956F6E842DBBFB0F989A6F6E" +
                "&count=10";

        Request request = new Request.Builder()
                .url(url)
                .header("Referer", REFERER)
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("搜索失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    callback.onError("HTTP错误: " + response.code());
                    return;
                }
                String body = response.body().string();
                List<StockQuote> results = StockApiParser.parseSearchResults(body);
                callback.onSuccess(results);
            }
        });
    }
}
