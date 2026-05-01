package com.stockanalyzer.network;

/**
 * 网络请求回调接口
 */
public interface StockApiCallback<T> {
    void onSuccess(T result);
    void onError(String error);
}
