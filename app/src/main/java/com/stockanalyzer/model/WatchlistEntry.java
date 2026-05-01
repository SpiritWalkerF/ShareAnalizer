package com.stockanalyzer.model;

/**
 * 自选股记录
 */
public class WatchlistEntry {
    private long id;
    private String stockCode;
    private String stockName;
    private long addTime;
    private String remark;

    public WatchlistEntry() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }
    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }
    public long getAddTime() { return addTime; }
    public void setAddTime(long addTime) { this.addTime = addTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
