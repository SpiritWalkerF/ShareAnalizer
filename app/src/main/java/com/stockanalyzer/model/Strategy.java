package com.stockanalyzer.model;

/**
 * 分析策略/参数配置
 */
public class Strategy {
    private long id;
    private String name;
    private String paramsJson; // JSON 存储参数
    private long createTime;

    public Strategy() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getParamsJson() { return paramsJson; }
    public void setParamsJson(String paramsJson) { this.paramsJson = paramsJson; }
    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
}
