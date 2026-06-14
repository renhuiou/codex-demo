# Ecommerce Recommendation Super Agent

一个面向电商推荐业务的多 Agent 超级智能体示例项目。主服务使用 Java 21、Spring Boot 3、Spring AI Alibaba、DashScope 和可选 AgentScope sidecar，默认无需真实大模型 Key 也能本地运行，后续可以直接打包为 Docker 镜像部署到阿里云轻量应用服务器。

## 架构

推荐链路由 7 个 Agent 串联完成：

1. `user-profile-agent`：融合请求信号和内置用户分群，构建用户画像。
2. `candidate-recall-agent`：按频道、价格、库存、类目和兴趣召回候选商品。
3. `agentscope-signal-agent`：可选调用 AgentScope sidecar，为排序提供协作信号。
4. `ranking-agent`：综合画像亲和度、转化率、利润、价格、库存和探索信号排序。
5. `strategy-agent`：生成场景级推荐策略，启用 DashScope 后由大模型增强。
6. `explainability-agent`：生成推荐解释，启用 DashScope 后由大模型增强。
7. `guardrail-agent`：做去重和最终安全校验。

## 本地运行

```bash
mvn spring-boot:run
```

访问健康检查：

```bash
curl http://localhost:8080/actuator/health
```

体验 demo 推荐：

```bash
curl "http://localhost:8080/api/recommendations/demo?userId=vip-001&limit=6"
```

提交自定义推荐请求：

```bash
curl -X POST http://localhost:8080/api/recommendations \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "runner-88",
    "scenario": "homepage",
    "channel": "app",
    "limit": 5,
    "preferredCategories": ["sports", "fashion"],
    "preferredTags": ["fitness", "commute"],
    "recentEvents": {"cart_fitness": 2, "view_commute": 4},
    "maxPrice": 1200
  }'
```

查看 Agent 拓扑：

```bash
curl http://localhost:8080/api/agents/topology
```

## 启用 Spring AI Alibaba / DashScope

默认 `RECOMMENDATION_AI_ENABLED=false`，项目会使用确定性文案生成器，方便无 Key 启动。

启用大模型增强：

```bash
export AI_DASHSCOPE_API_KEY=你的DashScopeKey
export RECOMMENDATION_AI_ENABLED=true
export SPRING_AI_MODEL_CHAT=dashscope
export DASHSCOPE_MODEL=qwen-plus
mvn spring-boot:run
```

Windows PowerShell：

```powershell
$env:AI_DASHSCOPE_API_KEY="你的DashScopeKey"
$env:RECOMMENDATION_AI_ENABLED="true"
$env:SPRING_AI_MODEL_CHAT="dashscope"
$env:DASHSCOPE_MODEL="qwen-plus"
mvn spring-boot:run
```

## Docker 部署

构建并启动主服务：

```bash
docker compose up -d --build recommendation-app
```

启用 AgentScope sidecar：

```bash
RECOMMENDATION_AGENTSCOPE_ENABLED=true docker compose --profile agentscope up -d --build
```

同时启用 DashScope 和 AgentScope：

```bash
AI_DASHSCOPE_API_KEY=你的DashScopeKey \
RECOMMENDATION_AI_ENABLED=true \
SPRING_AI_MODEL_CHAT=dashscope \
RECOMMENDATION_AGENTSCOPE_ENABLED=true \
docker compose --profile agentscope up -d --build
```

## 阿里云轻量应用服务器建议

1. 选择 Docker 或 Ubuntu 镜像，并开放安全组端口 `8080`。
2. 安装 Docker 和 Docker Compose 插件。
3. 上传项目目录到服务器，例如 `/opt/recommendation-super-agent`。
4. 在服务器上创建 `.env`，配置：

```env
SERVER_PORT=8080
AI_DASHSCOPE_API_KEY=你的DashScopeKey
DASHSCOPE_MODEL=qwen-plus
SPRING_AI_MODEL_CHAT=dashscope
SPRING_AI_DASHSCOPE_AGENT_ENABLED=false
RECOMMENDATION_AI_ENABLED=true
RECOMMENDATION_AGENTSCOPE_ENABLED=false
```

5. 启动：

```bash
docker compose up -d --build
```

6. 如果需要 AgentScope sidecar：

```bash
RECOMMENDATION_AGENTSCOPE_ENABLED=true docker compose --profile agentscope up -d --build
```

生产环境建议在轻量服务器前面配置 Nginx，并只暴露 HTTPS 入口。

## 常用接口

- `GET /actuator/health`：健康检查。
- `GET /api/recommendations/demo`：demo 推荐。
- `POST /api/recommendations`：推荐主接口。
- `GET /api/agents/topology`：Agent 编排拓扑。
- `GET /api/catalog`：内置商品目录。

## 测试

```bash
mvn test
```
