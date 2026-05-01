# 股票分析 APK

A股股票技术分析 Android 应用。

## 功能

- **自选股管理**: 搜索、添加、删除自选股，实时行情查看
- **技术分析**: MA (5/10/20/60)、MACD、RSI (14)
- **文字分析建议**: 基于技术指标自动生成买卖建议文字
- **选股器**: 按涨跌幅、PE、RSI 等条件筛选股票
- **策略管理**: 保存和管理分析策略参数

## 技术栈

- **语言**: Java
- **架构**: MVP (Model-View-Presenter)
- **网络**: OkHttp 4.12 (东方财富公开 API)
- **JSON**: Gson 2.10
- **数据库**: SQLite (SQLiteOpenHelper)
- **UI**: XML + AndroidX

## 项目结构

```
StockAnalyzer/app/src/main/java/com/stockanalyzer/
├── model/          # 数据模型 + SQLite 数据库
├── network/        # 东方财富 API 客户端
├── presenter/      # 技术分析 + 选股 + 自选管理
└── view/           # Activity + Fragment + Adapter
```

## 构建

1. 用 Android Studio 打开项目
2. 等待 Gradle 同步完成
3. Run → 选择模拟器或真机

## 数据源

- 实时行情: 东方财富 push2 API
- K 线历史: 东方财富 K 线 API
- 搜索: 东方财富搜索 API
- 备用: 新浪财经接口

所有数据源均为免费公开接口，无需注册 API Key。
