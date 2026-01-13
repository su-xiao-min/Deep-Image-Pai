# 文缘智汇 - 文物图像管理与检索系统

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](http://projects.spring.io/spring-boot/)
[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**项目简介**：文缘智汇（Deep-Image-Pai）是一个基于 Spring Boot 的文物图像管理与检索系统，集成了阿里云 OSS、DeepSeek-OCR、阿里云 DashScope Embedding 和 Elasticsearch，实现了从图像上传到智能检索的完整闭环。

---

## 核心功能

### Phase 1：图片流程（当前阶段）

✅ **图像上传**
- 使用阿里云 OSS 预签名 URL 实现
- 支持 jpg、png 格式
- 前端直传 OSS，减轻服务器压力

✅ **元数据管理**
- 支持朝代、作者、主题等元数据录入
- MySQL 持久化存储
- 完善的状态管理机制

✅ **OCR 解析**
- 集成 DeepSeek-OCR 服务
- 异步回调模式
- 自动提取图像中的文本信息

✅ **向量检索**
- 使用阿里云 DashScope text-embedding-v4 模型
- 生成 2048 维向量
- Elasticsearch 混合检索（向量相似度 + BM25）

✅ **智能检索**
- 字段检索：按朝代、作者、主题等结构化字段检索
- 自然语言检索：支持自然语言描述检索图像
- 混合排序：向量相似度与文本相关性综合排序

---

## 技术栈

### 后端
- **框架**：Spring Boot 3.2.0
- **语言**：Java 17
- **ORM**：MyBatis
- **数据库**：MySQL 8.0
- **缓存**：Redis 7.0
- **搜索引擎**：Elasticsearch 8.x
- **对象存储**：阿里云 OSS

### AI 能力
- **OCR 服务**：DeepSeek-OCR
- **Embedding 模型**：阿里云 DashScope text-embedding-v4（2048维）
- **分词器**：IK 分词器（ik_max_word）

### 前端
- **框架**：Vue 3
- **包管理**：pnpm

---

## 快速开始

### 前置要求

- Java 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 7.0+
- Elasticsearch 8.x
- Node.js 16+ (前端)

### 1. 克隆项目

```bash
git clone <repository-url>
cd Deep-Image-Pai
```

### 2. 创建数据库

```sql
CREATE DATABASE deep_image_pai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

执行 SQL 初始化脚本：
```bash
mysql -u root -p deep_image_pai < src/main/resources/sql/init.sql
```

### 3. 配置应用

编辑 `src/main/resources/application.yml`，配置以下信息：

```yaml
# 阿里云 OSS（必填）
aliyun:
  oss:
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket: your-bucket-name
    endpoint: oss-cn-wuhan-lr.aliyuncs.com

# MySQL 数据库
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/deep_image_pai
    username: root
    password: your-password

# Redis
  data:
    redis:
      host: localhost
      port: 6379
      password: your-redis-password

# Elasticsearch
elasticsearch:
  host: localhost
  port: 9200
  username: elastic
  password: your-es-password

# Embedding API
embedding:
  api:
    key: your-dashscope-api-key

# OCR 服务
ocr:
  service:
    url: http://your-ocr-service-url
    callback-url: http://your-domain/api/ocr/callback
```

### 4. 安装依赖

```bash
mvn clean install
```

### 5. 启动后端服务

**方式 1：使用 Maven**
```bash
mvn spring-boot:run
```

**方式 2：使用启动脚本**
```bash
# Linux/Mac
./scripts/start-backend.sh

# Windows
.\scripts\start-backend.ps1
```

### 6. 验证服务

访问健康检查接口：
```bash
curl http://localhost:8081/actuator/health
```

预期返回：
```json
{
  "status": "UP"
}
```

### 7. 测试接口

使用测试脚本快速验证功能：

```bash
# 测试预签名 URL 接口
./scripts/test-presign-api.sh

# 测试完整上传流程
./scripts/test-image-upload.sh /path/to/image.jpg

# 测试 Embedding API
./scripts/测试-embedding-api.sh

# 测试 OCR 服务
./scripts/测试-ocr服务-无回调.sh
```

---

## 项目结构

```
Deep-Image-Pai/
├── docs/                           # 文档目录
│   └── 测试方法对比.md              # 测试方法对比文档
├── scripts/                        # 测试和维护脚本
│   ├── README.md                   # 脚本使用说明
│   ├── start-backend.sh/ps1        # 启动后端服务
│   ├── test-image-upload.sh/ps1    # 测试完整上传流程
│   ├── 测试-embedding-api.sh/ps1    # 测试 Embedding API
│   ├── 测试-ocr服务-带回调.sh/ps1    # 测试 OCR（带回调）
│   ├── 测试-ocr服务-无回调.sh/ps1    # 测试 OCR（无回调）
│   └── 设置-环境变量.sh/ps1         # 设置环境变量
├── specs/                          # 规格文档
│   ├── 说明文档.md
│   ├── 接口文档.md
│   ├── 计划文档.md
│   ├── 后端开发文档.md
│   └── 前端开发文档.md
├── src/
│   ├── main/
│   │   ├── java/com/suxiaomin/deepimagepai/
│   │   │   ├── controller/          # 控制器层
│   │   │   ├── service/             # 服务层
│   │   │   ├── mapper/              # MyBatis Mapper
│   │   │   ├── entity/              # 实体类
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   ├── config/              # 配置类
│   │   │   ├── enums/               # 枚举类
│   │   │   ├── exception/           # 异常处理
│   │   │   └── util/                # 工具类
│   │   └── resources/
│   │       ├── application.yml      # 应用配置
│   │       ├── mapper/              # MyBatis XML
│   │       ├── sql/                 # SQL 脚本
│   │       └── elasticsearch/       # ES 索引配置
│   └── test/                        # 测试代码
├── front-end/                       # 前端项目（Vue 3）
├── CLAUDE.md                        # Claude Code 开发指南
└── pom.xml                          # Maven 配置
```

---

## 核心接口

### 图像管理
- `POST /api/image/presign` - 获取 OSS 预签名 URL
- `POST /api/image/upload-confirm` - 确认上传
- `POST /api/image/metadata` - 提交元数据
- `GET /api/image/list` - 获取图像列表
- `GET /api/image/{image_id}` - 获取图像详情

### 检索
- `GET /api/search` - 字段检索
- `POST /api/search/nl` - 自然语言检索

### OCR 处理
- `POST /api/ocr/callback` - OCR 回调接口（内部）

---

## 开发文档

- **[开发指南](CLAUDE.md)** - Claude Code 开发指南
- **[后端开发文档](specs/后端开发文档.md)** - 后端开发详细说明
- **[前端开发文档](specs/前端开发文档.md)** - 前端开发详细说明
- **[接口文档](specs/接口文档.md)** - API 接口完整说明
- **[测试方法对比](docs/测试方法对比.md)** - 测试方法详细对比

---

## 测试

### 使用脚本测试

项目提供了丰富的测试脚本，位于 `scripts/` 目录：

```bash
# 测试预签名 URL 接口
./scripts/test-presign-api.sh

# 测试完整上传流程
./scripts/test-image-upload.sh /path/to/image.jpg

# 测试 Embedding API
./scripts/测试-embedding-api.sh

# 测试 OCR 服务
./scripts/测试-ocr服务-无回调.sh

# 查看后端日志
./scripts/check-backend-logs.sh

# 快速诊断
./scripts/quick-diagnose.sh
```

详细脚本使用说明请参考：[测试脚本使用说明](scripts/README.md)

### 使用 Java 测试类

```bash
# 运行所有测试
mvn test

# 运行指定测试类
mvn test -Dtest=ImageServiceTest

# 运行手动测试类
mvn test -Dtest=EmbeddingManualTest
```

### 使用 Postman 测试

导入 `specs/` 目录下的 Postman Collection（如有），或手动创建请求。

详细对比请参考：[测试方法对比文档](docs/测试方法对比.md)

---

## 故障排查

### 常见问题

**1. OSS 配置错误**
```
Caused by: com.aliyun.oss.common.auth.ServiceCredentialsFormatException: The endpoint is invalid.
```
**解决方案**：检查 `aliyun.oss.endpoint` 配置，正确格式为 `oss-cn-wuhan-lr.aliyuncs.com`

**2. 端口被占用**
```
Port 8081 was already in use.
```
**解决方案**：
```bash
# Linux/Mac
lsof -ti:8081 | xargs kill -9

# Windows (PowerShell)
Get-NetTCPConnection -LocalPort 8081 | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
```

**3. Elasticsearch 连接失败**
```
None of the configured nodes are available
```
**解决方案**：检查 Elasticsearch 是否启动，密码是否正确

**4. OCR 服务超时**
```
Read timed out
```
**解决方案**：检查 OCR 服务是否可访问，网络是否通畅

更多故障排查请参考：[测试脚本使用说明 - 故障排查](scripts/README.md#故障排查)

---

## 贡献指南

欢迎提交 Issue 和 Pull Request！

在提交代码前，请确保：
1. 代码通过所有单元测试
2. 遵循项目代码规范
3. 添加必要的注释和文档
4. 更新相关测试用例

---

## 许可证

[MIT License](LICENSE)

---

## 联系方式

如有问题或建议，请提交 Issue 或联系项目维护者。

---

## 致谢

- [Spring Boot](https://spring.io/projects/spring-boot)
- [阿里云 OSS](https://www.aliyun.com/product/oss)
- [阿里云 DashScope](https://dashscope.aliyun.com/)
- [DeepSeek-OCR](https://www.deepseek.com/)
- [Elasticsearch](https://www.elastic.co/)
- [MyBatis](https://mybatis.org/)
