# Cloudflare DNS 自动委派工具

本项目是一个基于 **Spring Boot** 的轻量级 API 服务，用于通过 **Cloudflare 官方 API** 自动化管理 DNS 记录，解决在 Cloudflare + 华为云 DNS/CDN 场景下，**频繁手动新增、替换 DNS 记录流程繁琐的问题**。

核心目标是：

> **一键完成 DNS 委派：查询 → 新增 NS → 校验 → 清理旧记录**

---

## 一、项目背景

在实际使用中，常见流程如下：

1. 域名托管在 Cloudflare
2. CDN / DNS 使用华为云
3. 每新增一个子域名时，需要：

  * 先在华为云新增域名 / CDN
  * 再将华为云返回的 NS / CNAME 信息
  * 手动同步到 Cloudflare
  * 删除旧记录，避免冲突

该流程 **重复、易错、不可自动化**。

本项目将上述流程 **完全 API 化**，并可直接对接 Jenkins / CI 系统。

---

## 二、功能概述

### 已实现功能

* 查询指定名称的 DNS 记录（list by name）
* 判断是否存在目标 CNAME / 记录
* 批量创建 NS 记录（仅 DNS，不走代理）
* 校验 NS 是否创建成功
* 删除原有冲突记录（如 CNAME）
* 完整 Cloudflare API 响应实体映射

### 核心使用场景

* 子域名从 Cloudflare 委派给华为云 DNS
* CDN 切换 / 自动化部署
* Jenkins 自动化 DNS 操作

---

## 三、整体架构说明

```text
Controller  →  Service  →  Client  →  Cloudflare API
   ↑              ↑
 外部调用        业务编排
```

### 1️⃣ Controller（接口层）

* 对外暴露 HTTP 接口
* 负责参数接收、返回结果
* **不写业务逻辑**

### 2️⃣ Service（业务层）

* 编排完整业务流程
* 决定：查什么、什么时候创建、什么时候删除

### 3️⃣ Client（外部服务层）

* 专职调用 Cloudflare API
* 一方法 = 一个 API
* 不包含任何业务判断

---

## 四、核心业务流程

以子域名 `test.com` 为例：

```text
1. 查询 test.com 是否存在 DNS 记录
2. 若存在：
   - 记录其 ID（通常为 CNAME）
3. 创建 4 条 NS 记录：
   - ns1.huaweicloud-dns.net
   - ns1.huaweicloud-dns.com
   - ns1.huaweicloud-dns.cn
   - ns1.huaweicloud-dns.org
   （proxied=false，仅 DNS）
4. 再次查询确认 NS 已创建成功
5. 删除原有 CNAME / 冲突记录
```

---

## 五、API 接口说明

### 查询 DNS 记录

```http
GET /dns/list?name=test.com
```

返回 Cloudflare 原始 DNS 实体列表。

---

### 自动委派接口（示例）

```http
POST /dns/delegate
```

参数示例：

```json
{
  "name": "test.com"
}
```

---

## 六、配置说明

### application.yml / application.properties

```yaml
spring:
  application:
    name: api-boot

cloudflare:
  api-token: xxxxxxxx
  zone-id: xxxxxxxxxxxxxxxxxxxx
  api: https://api.cloudflare.com/client/v4
```

---

## 七、Cloudflare 认证信息获取方法

### 1️⃣ API Token 获取方法（推荐）

1. 登录 Cloudflare 控制台
2. 右上角头像 → 我的个人资料
3. API 令牌 → 创建令牌 → 自定义令牌

#### 权限设置

| 资源   | 权限  |      |
| ---- | --- | ---- |
| Zone | DNS | Read |
| Zone | DNS | Edit |

#### 资源范围

```text
Include → Specific zone → 选择目标域名
```

⚠️ Token 创建后 **只显示一次**，请妥善保存。

---

### 2️⃣ Zone ID 获取方法

* Cloudflare 控制台 → 域名概览页右侧
* 或调用 API：`GET /zones`

---

## 八、常见问题

### 1. HTTP 400 / 403

* DNS 记录冲突（CNAME 与 NS 同名）
* API Token 权限不足（缺少 DNS Edit）

---

### 2. Jackson 反序列化异常

* Cloudflare 返回字段较多
* VO 建议：

```java
@JsonIgnoreProperties(ignoreUnknown = true)
```

---

## 九、安全建议

* ❌ 不要提交 API Token 到 Git
* ✅ 使用环境变量
* 🔁 定期轮换 Token

---

## 十、适合 & 不适合

### ✅ 适合

* Cloudflare + 华为云 DNS/CDN
* 自动化 / CI 场景
* 有统一 DNS 委派需求

### ❌ 不适合

* 手动偶发修改 DNS
* 不允许 API 操作 DNS 的环境

---

## 十一、后续可扩展方向

* Jenkins 参数化构建
* 多 Zone 支持
* 回滚机制
* Dry-Run 模式
* 操作审计日志

---

## 十二、License

MIT
