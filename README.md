# 侨批阅笺 · Qiaopi Reader

把一张侨批手稿照片变成可对照阅读的识别原文、简体转写、现代白话译文和历史解读。

侨批是海外华侨寄给家乡亲人的书信与汇款凭证。手写字迹、繁体字和旧式表达给阅读带来了门槛。「侨批阅笺」把图像识别、繁简转换和文本解读串在同一页面，也提供按年代浏览侨批图片的入口。

## 主要功能

| 功能 | 操作与结果 |
| --- | --- |
| 手稿识别 | 上传侨批照片，后端调用百度 OCR 和聚合数据繁简转换，页面并排显示识别原文与简体文本。 |
| 白话翻译与历史解读 | 在 OCR 完成后选择翻译或解读。后端调用 DeepSeek，页面显示白话译文、逐句解释及模型推测的历史背景。 |
| 按年代浏览图片 | 点击年代区间，后端从 MySQL 查询该区间对应的图片链接，前端以图片列表展示。 |

阅读时可用手稿核对 OCR 和译文。历史解读中的年代、人物背景与写作意图属于模型推测，引用时应查证原始材料。首页的统计和社区内容用于页面展示。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 前端 | HTML、原生 JavaScript、Tailwind CSS CDN、Chart.js |
| 后端 | Java 17、Spring Boot 2.6、Maven、OkHttp |
| 图片索引 | MySQL、MyBatis-Plus |
| 外部服务 | 百度 OCR、聚合数据繁简转换、DeepSeek |

## 本地运行

准备 JDK 17、Maven、MySQL 和 Python 3。Python 用于启动静态前端，也可以使用 IDE 的静态服务。

### 1. 配置后端

在仓库根目录将 `.env.example` 复制为 `.env`，填入相关配置。Spring Boot 从仓库根目录读取 `.env`，也接受同名环境变量。

| 配置项 | 用途 |
| --- | --- |
| `OCR_BAIDU_API_KEY`、`OCR_BAIDU_SECRET_KEY` | 启用手稿识别 |
| `CONVERT_JUHE_API_KEY` | 启用繁简转换 |
| `DEEPSEEK_API_KEY` | 启用白话翻译和历史解读 |
| `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` | 连接 MySQL 图片索引 |
| `CORS_ALLOWED_ORIGINS` | 允许访问 API 的前端来源，使用逗号分隔。按下文启动时可保留默认配置。 |

### 2. 初始化图片索引

年代检索读取 `qiaopi.qiaopi_image`。在 MySQL 中执行以下最小建表语句，并写入有权使用的图片 URL。年代键由区间起止年份的后两位拼接，例如 `1920–1929` 对应 `2029`。

```sql
CREATE DATABASE IF NOT EXISTS qiaopi CHARACTER SET utf8mb4;
CREATE TABLE IF NOT EXISTS qiaopi.qiaopi_image (
    year CHAR(4) NOT NULL,
    oss_url VARCHAR(2048) NOT NULL,
    INDEX idx_qiaopi_image_year (year)
);
```

### 3. 启动前后端

从仓库根目录启动后端。

```sh
mvn spring-boot:run
```

另开终端，从同一目录启动静态前端。

```sh
python -m http.server 5500 --bind 127.0.0.1 --directory front
```

在浏览器打开 [本地页面](http://127.0.0.1:5500/)，后端地址为 `http://localhost:8080/api`。上传图像时使用已获授权的素材。识别和解读会把图像或转写文本提交给相应的第三方服务。

## 接口速查

| 方法 | 路径 | 输入 |
| --- | --- | --- |
| `POST` | `/api/ocr/upload` | `multipart/form-data` 的 `file` 字段，上传上限 10 MB |
| `POST` | `/api/analysis/analyze` | JSON 的 `text` 字段，最多 5,000 个字符 |
| `GET` | `/api/qiaopi/search?keyword=2029` | 年代键，返回图片 URL 列表 |
| `GET` | `/api/actuator/health` | 查看后端与已配置依赖的健康状态 |

## 目录

| 路径 | 内容 |
| --- | --- |
| [`front/`](front/) | 前端页面、样式与交互脚本 |
| [`src/main/java/com/qiaopi/`](src/main/java/com/qiaopi/) | Web 接口、业务逻辑和第三方服务调用 |
| [`src/main/resources/`](src/main/resources/) | Spring Boot 配置 |
| [`docs/`](docs/) | 项目详细设计和测试报告 |
