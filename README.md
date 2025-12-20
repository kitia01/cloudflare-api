# Cloudflare DNS 自动化工具

这是一个基于 **Spring Boot** 的小型自动化工具，用来**通过 Cloudflare API 自动创建或更新 DNS 记录**，主要解决：

* 新增子域名时反复手工点 Cloudflare 控制台
* 配合华为云 CDN / 其他第三方时，频繁新增 CNAME / TXT 记录
* Jenkins / 脚本自动化创建 DNS 的需求

项目目标只有一个：

> **把“手工配置 DNS”变成“一次稳定、可重复的程序调用”。**

---

## 一、这个项目能做什么

当前已支持：

* 通过 API **新增或更新（幂等）DNS 记录**
* 支持记录类型：

    * CNAME（主要使用）
    * TXT（可用于域名验证）
* 支持设置：

    * TTL（默认 auto）
    * 是否开启 Cloudflare CDN（proxied）

典型使用场景：

* 新增 `xxx.example.com` 指向华为云 CDN
* Jenkins 构建时自动写 DNS
* 批量创建子域名

---

## 二、整体架构说明

项目采用非常标准的三层结构：

```text
Controller  →  Service  →  Client  →  Cloudflare API
```

### 各层职责

| 层级         | 作用 | 说明                  |
| ---------- | -- | ------------------- |
| Controller | 入口 | 接收 HTTP 请求 / 外部调用   |
| Service    | 决策 | 判断是创建还是更新           |
| Client     | 通信 | 实际调用 Cloudflare API |

这样拆分的目的：

* 业务逻辑清晰
* Cloudflare API 变化时只改一处
* 方便 Jenkins / CLI / 定时任务复用

---

## 三、项目目录结构

```text
src/main/java
└── com.example.cloudflare
    ├── controller   # HTTP 接口入口
    ├── service      # 业务逻辑（创建 / 更新判断）
    ├── client       # Cloudflare API 封装
    ├── config       # 配置相关（可选）
    └── model        # DTO / 通用模型（可选）
```

---

## 四、核心功能说明

### 1. Controller

#### 接口：创建或更新 CNAME

```
POST /dns/cname
```

**作用**：

* 提供一个 HTTP 入口，用来触发 DNS 操作
* 本身不处理任何 Cloudflare 逻辑

**参数说明**：

| 参数      | 说明         | 示例                      |
| ------- | ---------- | ----------------------- |
| name    | 完整域名       | cdn01.example.com       |
| target  | CNAME 指向   | xxx.cdn.huaweicloud.com |
| proxied | 是否走 CF CDN | true / false            |

Controller 只做一件事：

> 把参数交给 Service，然后返回结果。

---

### 2. Service

#### 核心方法：`upsertCname`

**作用**：

> 确保某个 CNAME 最终存在，且内容是正确的。

不管当前状态是：

* 记录不存在
* 记录存在但内容不对
* proxied 状态不一致

调用一次后，结果都会被修正为“期望状态”。

**内部逻辑**：

1. 查询当前 DNS 是否存在
2. 不存在 → 创建
3. 存在 → 更新

这是一个**幂等操作**，可以安全地重复调用。

---

### 3. Client

Client 层的每个方法，都**一一对应 Cloudflare 的官方 API**。

#### `listRecord`

* 查询 DNS 记录是否存在
* 供 Service 判断使用

#### `createRecord`

* 新建 DNS 记录
* 不做任何业务判断

#### `updateRecord`

* 修改已有 DNS 记录
* 通过 record id 定位

Client 层只负责：

> “怎么跟 Cloudflare 说话”。

---

## 五、配置说明

### `application.yml`

```yaml
cloudflare:
  api: https://api.cloudflare.com/client/v4
  zone-id: your_zone_id
  api-token: ${CF_API_TOKEN}
```

### 配置项说明

| 配置项       | 作用                   |
| --------- | -------------------- |
| api       | Cloudflare API 地址    |
| zone-id   | 要操作的域名 Zone          |
| api-token | Cloudflare API Token |

**强烈建议**：

* API Token 使用环境变量注入
* 不要写死在代码或仓库中

---

## 六、运行方式

### 1. 本地运行

```bash
export CF_API_TOKEN=xxxx
./mvnw spring-boot:run
```

### 2. 调用示例

```bash
curl -X POST "http://localhost:8080/dns/cname" \
  -d "name=cdn01.example.com" \
  -d "target=xxx.cdn.huaweicloud.com" \
  -d "proxied=false"
```

---

## 七、适合的使用场景

* Cloudflare + 华为云 CDN
* 子域名频繁新增
* Jenkins / 自动化部署
* 不想再手工点 DNS 控制台

---

## 八、不适合的场景

* 一次性临时 DNS 修改
* 不允许使用 API Token 的环境
* 完全手工管理 DNS 的小项目

---

## 九、后续可扩展方向

* 支持 A / AAAA / MX 记录
* 支持泛域名
* 支持多个 DNS Provider（抽象接口）
* 增加 Jenkinsfile / CLI 模式

---

## 十、设计原则说明（简短版）

* Controller：入口
* Service：决定做什么
* Client：怎么跟 Cloudflare 办事

所有设计都围绕一件事：

> **让 DNS 操作简单、稳定、可自动化。**
