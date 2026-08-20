# Config API模块

![Maven Central Version](https://img.shields.io/maven-central/v/cn.srclink/config-api)

Config API模块提供了统一的配置管理API实现。

用户可通过定义并注册 `ConfigProvider` 实现对配置源的统一管理。


## 引入依赖

本项目已发布到 maven 中央仓库。包名：`cn.srclink:config-api`

### Gradle 引入

```kotlin
implementation("cn.srclink:config-api:0.0.1")
```

### Maven 引入

```xml
<dependency>
    <groupId>cn.srclink</groupId>
    <artifactId>config-api</artifactId>
    <version>0.0.1</version>
</dependency>
```

## 更新日志

### 2026.08.20

- 从UMS项目中提取的首个版本，支持从外部数据源加载配置
- 提供配置源优先级机制和默认值处理
- 支持注册自定义 `ConfigProvider`