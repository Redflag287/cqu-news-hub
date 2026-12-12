# 重大新闻汇 · CQU News Hub

**Spring Boot 3 + Vue 3 单进程交付的校内新闻聚合平台**——用 Jsoup 增量爬取重庆大学官网三个栏目，结巴分词生成热词榜，原生 SVG 绘制数据看板，支持全文检索、分类筛选、匿名收藏与浏览足迹、RSS 订阅和 CSV 导出。无需安装数据库、无需申请任何 API Key，一条命令即可运行。

> 面向课程实验与作品展示：后端 Spring Boot 3.3.5 / JPA / H2 文件库，前端 Vue 3 + Vite（构建产物由后端统一托管），采集与索引通过 Spring 事件解耦；正文白名单清洗防 XSS，图片代理域名白名单防 SSRF。

## 一、运行方式

### 方式 A：一条命令启动（推荐）

```bash
./mvnw spring-boot:run
```

Windows 用户执行 `mvnw.cmd spring-boot:run` 或在 Git Bash 中执行上面的命令。
首次运行会自动下载 Maven 发行版与依赖，并立即执行一次增量采集（约 1～3 分钟）。

启动后访问：<http://localhost:8080/>

### 方式 B：运行打包好的 JAR

```bash
java -jar target/cqu-news-hub-1.0.0.jar
```

### 前端热更新开发

```bash
cd frontend
npm install
npm run dev
```

开发服务器运行在 5173 端口，已配置 `/api` 代理到 8080。
前端构建产物默认输出到 `src/main/resources/static`，由 Spring Boot 统一托管：

```bash
npm run build
```

## 二、已实现功能

### 基础功能
- 采集三个栏目：焦点新闻、综合新闻、媒体重大
- 解析标题、日期、摘要、正文、图片、来源、撰稿人
- 新闻列表、分类筛选、全文搜索、分页
- 详情页阅读、相关推荐、原文跳转
- 定时任务（默认每天 07:00）与启动同步

### 特色功能
- **倒序分页适配**：该校列表页最新一页无编号、 `/10.htm` 才是“下页”，已按此规则遍历
- **增量去重**：URL 唯一索引 + 正文哈希，重复运行不产生脏数据
- **中文关键词抽取**：结巴分词 + 停用词过滤，生成热词 Top 榜与关键词推荐
- **数据看板**：30 天发文趋势、栏目分布、热词 Top 榜、采集日志（原生 SVG 绘图，无图表库依赖）
- **匿名收藏与浏览足迹**：按浏览器 `clientId` 隔离，无需注册登录
- **RSS 订阅与 CSV 导出**：CSV 带 UTF-8 BOM，Excel 直接打开不乱码
- **图片代理**：解决校方图片防盗链，同时以域名白名单防止 SSRF

## 三、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.3.5 / Spring MVC / Spring Data JPA / Hibernate |
| 爬虫 | Jsoup 1.18.1 + RestTemplate，策略模式解析器 |
| 数据库 | H2 2.x 文件模式（零配置，数据位于 `data/cqu-news.mv.db`） |
| 前端 | Vue 3 Composition API / Vue Router 4 / Vite 6，原生 CSS + SVG |
| 分词 | jieba-analysis 1.0.2 |

## 四、主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/news` | 列表，参数 `category,keyword,page,size` |
| GET | `/api/news/{id}` | 详情（自动记阅读数与足迹） |
| GET | `/api/news/{id}/recommend` | 基于关键词的相关推荐 |
| GET | `/api/news/hot` | 阅读榜 |
| GET | `/api/news/recent` | 时间线 |
| GET | `/api/news/favorites` | 收藏列表 |
| GET | `/api/news/history` | 浏览历史 |
| POST | `/api/news/{id}/favorite` | 收藏/取消收藏 |
| GET | `/api/news/suggest?q=` | 关键词联想 |
| GET | `/api/stats/overview` | 看板聚合数据 |
| GET | `/api/crawl/status` / `/logs` | 采集状态与日志 |
| POST | `/api/crawl/run` | 手动触发采集 |
| GET | `/api/feed/rss.xml` | RSS 订阅 |
| GET | `/api/export/news.csv` | CSV 导出 |
| GET | `/api/media/image?url=` | 图片代理（仅允许 `*.cqu.edu.cn`） |

所有业务接口统一返回 `{ code, message, data, timestamp }`，`code=0` 表示成功。

## 五、配置说明

编辑 `src/main/resources/application.yml` 中 `cqu.news` 节点：

| 配置项 | 含义 |
| --- | --- |
| `base-url` | 官网站点根地址 |
| `categories` | 待采集栏目（code / name / path） |
| `max-pages` | 每栏目最多抓取页数，默认 6 |
| `request-delay-ms` | 请求间隔，默认 200ms，用于礼貌爬取 |
| `crawl-on-startup` | 启动时是否同步 |
| `schedule-enabled` / `cron` | 定时任务开关与表达式 |

新增栏目只需在 `categories` 下追加一项；若页面结构不同，新增一个 `NewsParser` 实现并注入即可。

## 六、安全设计

- 图片代理仅允许 `www.cqu.edu.cn` 及 `*.cqu.edu.cn`，阻止 SSRF
- 正文只保留 `p / figure / img` 白名单标签，属性转义，防止 XSS
- 列表页大小上限 50、关键词长度限制，防止滥用查询
- 收藏与足迹基于匿名 `clientId`，不采集个人隐私信息
- Actuator 仅暴露 `health / info / metrics`

## 七、目录结构

```
frontend/                     Vue 3 源码
src/main/java/com/cqu/news/
  config/                     配置属性、CORS、异步线程池
  crawler/                    抓取器、解析器策略、词频索引、采集编排
  controller/                 REST 接口与 SPA 路由回退
  dto/                        前后端传输对象
  entity/                     六个 JPA 实体
  event/                      采集完成事件
  repository/                 Spring Data 仓库
  service/                    业务与统计服务
src/main/resources/static/    前端构建产物（由 Vite 生成）
data/                         H2 数据库文件
```
