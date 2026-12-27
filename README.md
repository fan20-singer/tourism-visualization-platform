# 全国旅游景点大数据可视化平台

全国旅游景点大数据可视化平台——基于 Vue 3 + ECharts 5 与 Spring Boot 3.2 + MySQL 的前后端分离 Web 应用。对 2,443 条全国景点数据完成清洗入库后，前端提供全国概览大屏（中国地图、价格与星级分布、各省排行、销量 TOP10）、数据分析页与管理员后台；后端采用 Controller → Service → Repository 三层架构，提供 18 个 RESTful 接口与 10 个 JPQL 自定义聚合查询，基于 JWT + BCrypt 实现管理员认证与接口鉴权。

> 课程项目（Web 技术高级应用 / 大数据应用创新 期末大作业）

## 功能

### 1. 全国概览（`/overview`）
- KPI 指标卡：景点总数、覆盖省份
- 全国景点分布地图（`ChinaMap`）
- 价格区间分布（`ColumnChart`）
- 星级分布（`PieChart`）
- 各省景点数量 TOP10（`ProvinceBar`）
- 各省平均票价
- 热门景点销量 TOP10（`TopSalesBar`）

### 2. 数据分析（`/analysis`）
- 价格 vs 评分散点图（`ScorePriceScatter`）
- 免费 / 收费景点占比
- 景点明细表 + 图表弹窗（`ChartModal`）

### 3. 数据管理（`/admin`，需登录）
- 关键词搜索、分页
- 新增 / 编辑 / 删除景点
- 顶部显示当前管理员、退出登录

### 4. 管理员认证
- 注册：需要输入“流动密钥”（每次后端启动随机生成，注册页会自动获取）
- 登录：JWT（有效期 24 小时）
- 路由守卫：未登录访问 `/admin` 自动跳转 `/login`；新增 / 修改 / 删除接口校验 `Authorization: Bearer <token>`

## 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue 3、Vue Router 4、ECharts 5、axios、Vite 5 |
| 后端 | Java 17、Spring Boot 3.2、Spring Web、Spring Data JPA、jjwt 0.11.5、jBCrypt |
| 数据库 | MySQL 8（`tourism_visual`） |
| 数据处理 | Python（pandas、pymysql、openpyxl） |
| 构建 | Maven、npm |

## 架构

```
data/旅游景点.xlsx（2,443 条）
        │  import_data.py（列名修复 + 清洗 + 入库）
        ▼
   MySQL: tourism_visual（attractions / admin_user）
        │  Spring Boot 3（:8088，REST + JWT）
        ▼
   Vue 3 + ECharts（:5173，/api 代理到 :8088）
        ├─ /overview  全国概览
        ├─ /analysis  数据分析
        ├─ /admin     数据管理（需登录）
        └─ /login /register  管理员认证
```

## 目录结构

```
.
├── data/                         # 数据集与字段说明
├── import_data.py                # 可选：从 Excel 重新导入数据（pandas + pymysql）
├── tourism_visual.sql            # 建表 + 2,443 条景点数据
├── 需求分析文档.md                # 需求、清洗规则、表结构
├── java/                         # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/tourism/
│       ├── config/               # CorsConfig、JwtUtil
│       ├── controller/           # AttractionController、AuthController
│       ├── entity/               # Attraction、AdminUser
│       ├── repository/           # Spring Data JPA
│       └── service/
└── web/                          # Vue 3 前端
    ├── src/
    │   ├── api/                  # axios 实例 + 请求/响应拦截器
    │   ├── components/           # ECharts 图表组件
    │   ├── views/                # Overview / Analysis / Admin / Login / Register
    │   └── router/
    ├── vite.config.js            # /api → http://localhost:8088
    └── package.json
```

## 快速开始

### 环境要求
- JDK 17、Maven 3.9+
- Node.js 18+、npm
- MySQL 8.x（默认端口 3306）

### 1. 导入数据库
```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS tourism_visual DEFAULT CHARACTER SET utf8mb4;"
mysql -u root -p tourism_visual < tourism_visual.sql
```
> SQL 中只保留 `admin_user` 表结构、没有预置账号；启动后到前端 `/register` 注册管理员。

### 2. 启动后端
```bash
cd java
# 数据库账号默认 root / 空密码；可用环境变量覆盖
# Windows PowerShell: $env:DB_USERNAME="root"; $env:DB_PASSWORD="你的密码"
export DB_USERNAME=root
export DB_PASSWORD=你的密码
mvn spring-boot:run
```
- 服务地址：`http://localhost:8088`
- 配置文件：`java/src/main/resources/application.yml`（数据库账号已改为 `${DB_USERNAME:root}` / `${DB_PASSWORD:}` 占位）

### 3. 启动前端
```bash
cd web
npm install
npm run dev
```
打开 `http://localhost:5173`。开发模式下 Vite 已把 `/api` 代理到 `http://localhost:8088`。

### 4. 注册管理员
- 打开 `http://localhost:5173/register`，注册页会自动获取当前“流动密钥”，填用户名 + 密码即可注册；
- 登录后进入 `/admin`。

> 可选：`python import_data.py` 可从 `data/旅游景点.xlsx` 重新清洗并导入 `tourism_visual.attractions`（需 `pip install pandas pymysql openpyxl`，连接参数同样支持 `DB_HOST/DB_PORT/DB_USERNAME/DB_PASSWORD/DB_NAME` 环境变量）。
> 重置管理员：清空 `admin_user` 表后重新到 `/register` 注册。

## 主要接口

### 景点（`/api/attractions`）

| 方法 | 路径 | 说明 | 鉴权 |
|---|---|---|---|
| GET | `/stats` | 总览统计 | 否 |
| GET | `/map` | 全国地图数据 | 否 |
| GET | `/provinces` | 各省景点数 | 否 |
| GET | `/province-avg-price` | 各省平均票价 | 否 |
| GET | `/price-distribution` | 价格区间分布 | 否 |
| GET | `/star-distribution` | 星级分布 | 否 |
| GET | `/top-sales?limit=10` | 销量排行 | 否 |
| GET | `/score-price?limit=200` | 评分-价格散点 | 否 |
| GET | `/free-stats` | 免费 / 收费占比 | 否 |
| GET | `/list?keyword=&page=1&size=20` | 分页列表（支持关键字） | 否 |
| GET | `/{id}` | 单个景点 | 否 |
| POST | `/api/attractions` | 新增景点 | 是（Bearer Token） |
| PUT | `/{id}` | 修改景点 | 是（Bearer Token） |
| DELETE | `/{id}` | 删除景点 | 是（Bearer Token） |

### 认证（`/api/auth`）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/secret` | 获取当前启动的流动密钥（注册页使用） |
| POST | `/register` | 注册管理员（需流动密钥） |
| POST | `/login` | 登录，返回 JWT |
| GET | `/verify` | 校验 token 是否有效 |

## 数据说明

- 数据来源：公开旅游景点数据集（字段说明见 `data/旅游景点数据_readme.md`），共 **2,443 条**、11 个字段：城市、名称、星级、评分、价格、销量、省/市/区、坐标、简介、是否免费、具体地址。
- 清洗规则见 `需求分析文档.md` 第 3 节：星级仅保留 3A / 4A / 5A，其余记为「未评级」；坐标拆分为经度、纬度；等。

## 说明与已知限制

- 本项目为课程小组项目（原始压缩包名含「3&1」），代码由小组共同完成。
- **个人分工**：本人负责前端（Vue 3 + ECharts）与后端（Spring Boot + MySQL）的编写实现。
- 本仓库版本做过脱敏与清理：移除了 `node_modules`、`dist`、`target`、IDE 配置与开发日志；数据库账号改为环境变量；去掉 SQL 中预置的管理员记录；移除启动时打印注册密钥的调试组件（`StartupSecretKey`）。
- 演示用途的简化设计：流动密钥通过 `GET /api/auth/secret` 对前端公开；JWT 签名密钥每次启动随机生成，重启后旧 token 失效。
- 暂未包含自动化测试与在线演示。
