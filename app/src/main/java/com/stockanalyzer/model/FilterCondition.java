package com.stockanalyzer.model;

/**
 * 自定义筛选条件
 */
public class FilterCondition {
    private long id;
    private String name;
    private String conditionsJson; // JSON 存储条件
    private long createTime;

    public FilterCondition() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getConditionsJson() { return conditionsJson; }
    public void setConditionsJson(String conditionsJson) { this.conditionsJson = conditionsJson; }
    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
}
