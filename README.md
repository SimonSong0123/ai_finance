# MiniMax智能财务报表系统

基于MiniMax大模型驱动的智能财务报表分析系统，提供AI对话式财务报表查询和分析功能。

## 功能特性

- 🤖 **AI智能对话**: 基于MiniMax大模型，支持自然语言财务咨询
- 📊 **财务报表分析**: 支持资产负债表、利润表、现金流量表分析
- 📈 **财务指标计算**: 自动计算毛利率、净利率、资产负债率等
- 💬 **会话管理**: 支持多轮对话，保持上下文连贯
- 📤 **报表导出**: 支持Excel/PDF格式导出
- 📱 **响应式界面**: 适配PC和移动端

## 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                    前端 (HTML/CSS/JS)                    │
│               智能财务AI助手聊天界面                      │
└─────────────────────┬───────────────────────────────────┘
                      │ HTTP/REST API
                      ▼
┌─────────────────────────────────────────────────────────┐
│              Controller层 (Spring MVC)                   │
│           AiReportController.java                       │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────┐
│                Service层 (业务逻辑)                       │
│           AiReportService.java                           │
└─────────────────────┬───────────────────────────────────┘
                      │
        ┌─────────────┴─────────────┐
        ▼                           ▼
┌───────────────────┐     ┌───────────────────────┐
│   MiniMax API      │     │   数据库 (MySQL)       │
│   大模型调用        │     │   财务报表存储         │
└───────────────────┘     └───────────────────────┘
```

## 快速开始

### 1. 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+ / 8.0+
- MiniMax API密钥

### 2. 获取MiniMax API密钥

1. 访问 [MiniMax开放平台](https://www.minimax.chat/)
2. 注册并登录账号
3. 在控制台创建应用获取API Key

### 3. 配置API密钥

编辑 `ai_finance_biz/src/main/resources/application.yml` 文件：

```yaml
minimax:
  api:
    key: 你的MiniMax_API_KEY  # 替换为你的API密钥
```

### 4. 初始化数据库

```bash
# 登录MySQL
mysql -u root -p

# 执行数据库初始化脚本
source ai_finance_biz/sql/ai_finance_tables.sql
```

### 5. 编译运行

```bash
# 编译项目
mvn clean package -DskipTests

# 运行项目
java -jar ai_finance_biz/target/ai_finance_biz-1.0.0.jar
```

或者使用Maven运行：

```bash
mvn spring-boot:run -pl ai_finance_biz
```

### 6. 访问系统

启动后访问以下地址：

- **前端页面**: http://localhost:8080/templates/ai-chat.html
- **API文档**: http://localhost:8080/swagger-ui/index.html

## 使用说明

### 前端界面使用

1. **选择报表类型**: 在顶部筛选栏选择月度/季度/年度报表
2. **设置日期范围**: 设置开始和结束日期
3. **输入问题**: 在底部输入框输入财务问题
4. **发送消息**: 点击发送按钮或按Enter键提交
5. **查看回复**: AI助手会在下方显示分析结果

### 快捷问题示例

- "本月总收入是多少？"
- "分析资产负债情况"
- "现金流状况如何？"
- "给出财务建议"
- "对比本季度与上季度的数据变化"

### API接口调用

#### 1. AI智能问答

```bash
POST /api/ai/report/chat
Content-Type: application/json

{
    "message": "分析本月财务状况",
    "sessionId": "session_123",
    "reportType": "monthly",
    "startDate": "2024-01-01",
    "endDate": "2024-01-31"
}
```

#### 2. 获取报表数据

```bash
GET /api/ai/report/data?reportType=monthly&startDate=2024-01-01&endDate=2024-01-31
```

#### 3. 获取财务指标

```bash
GET /api/ai/report/indicators?reportType=monthly&startDate=2024-01-01&endDate=2024-01-31
```

#### 4. 导出报表

```bash
GET /api/ai/report/export?reportType=monthly&startDate=2024-01-01&endDate=2024-01-31&format=excel
```

## 项目结构

```
ai_finance/
├── ai_finance_common/                    # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/yinshan/finance/
│       └── utils/
│           └── MiniMaxUtils.java         # MiniMax API工具类
│
├── ai_finance_biz/                       # 业务模块
│   ├── pom.xml
│   ├── sql/
│   │   └── ai_finance_tables.sql         # 数据库初始化脚本
│   └── src/main/
│       ├── java/com/yinshan/finance/
│       │   ├── FinanceApplication.java    # 启动类
│       │   ├── config/
│       │   │   ├── SwaggerConfig.java     # Swagger配置
│       │   │   └── WebMvcConfig.java      # Web配置
│       │   ├── controller/
│       │   │   └── AiReportController.java # 控制器
│       │   ├── service/
│       │   │   ├── AiReportService.java    # 服务接口
│       │   │   └── impl/
│       │   │       └── AiReportServiceImpl.java # 服务实现
│       │   └── vo/
│       │       ├── AiReportRequest.java    # 请求对象
│       │       └── AiReportResponse.java   # 响应对象
│       └── resources/
│           ├── application.yml            # 应用配置
│           └── templates/
│               └── ai-chat.html          # 前端页面
│
└── pom.xml                               # 父POM
```

## 配置说明

### MiniMax配置 (application.yml)

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| minimax.api.key | API密钥 | - |
| minimax.api.url | API地址 | https://api.minimax.chat/v1/text/chatcompletion_pro |
| minimax.api.model | 模型名称 | abab5.5-chat |
| minimax.api.timeout | 超时时间(毫秒) | 120000 |

### 数据库配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| spring.datasource.url | 数据库URL | jdbc:mysql://localhost:3306/ai_finance |
| spring.datasource.username | 用户名 | root |
| spring.datasource.password | 密码 | root |

## 常见问题

### Q: API调用失败？

1. 检查API密钥是否正确配置
2. 检查网络是否能访问MiniMax API
3. 查看日志中的错误信息

### Q: 报表数据为空？

1. 确保已执行数据库初始化脚本
2. 检查数据库连接配置是否正确

### Q: 前端页面无法加载？

1. 确保Spring Boot已启动
2. 检查端口是否被占用（默认8080）
3. 清除浏览器缓存后重试

## 扩展开发

### 添加新的财务指标

1. 在数据库 `t_financial_indicator` 表添加指标记录
2. 修改 `AiReportServiceImpl.getFinancialIndicators()` 方法

### 自定义AI提示词

修改 `MiniMaxUtils.getFinancialSystemPrompt()` 方法来自定义AI角色行为。

## 许可证

本项目仅供学习和参考使用。

## 联系方式

如有问题，请联系技术支持。
