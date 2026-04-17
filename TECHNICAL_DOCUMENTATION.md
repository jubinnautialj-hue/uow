# UOW 项目技术文档

## 1. 项目概述

UOW（User Operation Workflow）是一个基于Grails框架的企业级应用系统，包含多个子模块，主要用于用户操作流程管理、消息推送、资源位管理等功能。

### 1.1 项目结构

项目采用多模块架构，主要包含以下子模块：

| 模块名称 | 描述 |
|---------|------|
| extbanner | Banner管理模块 |
| extbannerrt | Banner运行时模块 |
| extbmwmms | BMW MMS模块 |
| uow-adapter | 适配器模块 |
| uow-bannerrt | Banner运行时模块 |
| uow-bocc-push | 中行推送模块 |
| uow-cdp-iframe | CDP iframe模块 |
| uow-cmc | CMC模块 |
| uow-common | 公共模块 |
| uow-dashboard | 仪表盘模块 |
| uow-email-adapter | 邮件适配器模块 |
| uow-job | 任务调度模块 |
| uow-m2-adapter | M2适配器模块 |
| uow-m2-coupon | M2优惠券模块 |
| uow-mini-program | 小程序模块 |
| uow-mini-push | 小程序推送模块 |
| uow-mock | Mock模块 |
| uow-modal | Modal模块 |
| uow-mybmw-push | 我的BMW推送模块 |
| uow-screenad | 屏幕广告模块 |
| uow-sms | 短信模块 |
| uow-smscenter | 短信中心模块 |
| uow-voc | VOC（Voice of Customer）模块 |
| uow-xcc-push | XCC推送模块 |

### 1.2 技术架构概览

- **后端框架**: Grails (基于Spring Boot)
- **前端框架**: React 16.x
- **构建工具**: Gradle (后端), Webpack (前端)
- **数据库**: MySQL
- **消息队列**: Kafka, RabbitMQ
- **缓存**: Redis

---

## 2. 前端技术栈分析

### 2.1 核心框架

#### 2.1.1 React

- **版本**: 16.11.0
- **用途**: 构建用户界面的核心库
- **特点**:
  - 组件化开发
  - 虚拟DOM
  - 单向数据流

#### 2.1.2 React Router

- **版本**: 3.0.0
- **用途**: 前端路由管理
- **特点**:
  - 声明式路由配置
  - 支持嵌套路由
  - 支持路由守卫（onEnter钩子）

**使用示例**（来自 [extbanner/ui/src/index.js](file:///d:/_01IdeaProjects/_03_his_project/uow/extbanner/ui/src/index.js)）：

```javascript
import { Router, hashHistory, Route } from 'react-router';

ReactDOM.render((
  <LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
    <Router history={hashHistory}>
      <Route path="/" component={props => <Index {...props} />}>
        <Route path="/channel/:id" component={props => <Channel {...props} />}
          onEnter={async (nextState, replace, callback) => {
            if (window.temporaryModelId)
              await BannerService.deleteModel(window.temporaryModelId);
            delete window.temporaryModelId;
            callback();
          }}
        />
        <Route path="/channel/:id/model/(:model)" component={(props) => <Model {...props} />} />
        <Route path="/channel/:id/custom-property" component={(props) => <CustomerProperty {...props} />} />
      </Route>
    </Router>
  </LocaleProvider>
), document.getElementById('content'));
```

#### 2.1.3 Redux

- **版本**: 3.7.0
- **React Redux**: 5.0.6
- **Redux Thunk**: 2.2.0
- **用途**: 状态管理
- **特点**:
  - 单一数据源
  - 状态只读
  - 使用纯函数修改状态

### 2.2 UI组件库

#### 2.2.1 Ant Design

- **版本**: 3.24.3 / 3.26.18
- **用途**: 企业级UI组件库
- **使用组件**:
  - LocaleProvider: 国际化支持
  - Table, Form, Input, Button等基础组件

**国际化配置示例**：

```javascript
import { LocaleProvider } from 'antd';
import enUS from 'antd/es/locale-provider/en_US';
import zhCN from 'antd/es/locale-provider/zh_CN';

<LocaleProvider locale={localStorage.locale ? enUS : zhCN}>
  {/* 应用内容 */}
</LocaleProvider>
```

#### 2.2.2 内部组件库

项目使用了多个ConvertLab内部组件库：

| 库名 | 版本 | 用途 |
|-----|------|------|
| @convertlab/c-design | 0.0.0 / 0.13 | 设计系统组件 |
| @convertlab/ui-common | 1.80 / 2.2 | 通用UI组件 |
| @convertlab/ui_shell | 1.75 | UI外壳组件 |
| @convertlab/uilib | 1.80 / 2.2 | UI工具库 |

### 2.3 样式解决方案

#### 2.3.1 Less

- **版本**: 2.7.3
- **Less Loader**: 4.0.5
- **用途**: CSS预处理器
- **特点**:
  - 支持变量
  - 支持嵌套
  - 支持混合（Mixin）

**项目中的Less文件示例**：
- [Header.less](file:///d:/_01IdeaProjects/_03_his_project/uow/extbanner/ui/src/Header.less)
- [Model.less](file:///d:/_01IdeaProjects/_03_his_project/uow/extbanner/ui/src/Model.less)
- [ModelList.less](file:///d:/_01IdeaProjects/_03_his_project/uow/extbanner/ui/src/ModelList.less)
- [index.less](file:///d:/_01IdeaProjects/_03_his_project/uow/extbanner/ui/src/index.less)

### 2.4 构建工具

#### 2.4.1 Webpack

- **版本**: 3.9.1 (extbanner) / 4.43.0 (其他模块)
- **Webpack CLI**: 3.3.11
- **Webpack Dev Server**: 2.9.4 / 3.11.0
- **用途**: 模块打包和开发服务器

**配置特点**：
- 使用公共配置文件 `webpack.config.common.js`
- 支持HTML模板注入
- 支持代码压缩（UglifyJS）
- 支持热模块替换（React Hot Loader）

**Webpack配置示例**（来自 [extbanner/ui/webpack.config.js](file:///d:/_01IdeaProjects/_03_his_project/uow/extbanner/ui/webpack.config.js)）：

```javascript
module.exports = require('./webpack.config.common.js')({
    title: 'extbanner',
    css: ['/css/pagev2/editor.css']
});
module.exports.entry.index = "./src/index.js";
var HtmlWebpackPlugin = require('html-webpack-plugin');
module.exports.plugins.find(p => p instanceof HtmlWebpackPlugin).options.filename = "index.html";
```

#### 2.4.2 Babel

- **@babel/core**: 7.10.2
- **@babel/preset-react**: 7.10.1
- **@convertlab/babel-preset-es**: 1.1
- **babel-loader**: 8.0.0
- **用途**: JavaScript代码转译

### 2.5 代码规范工具

#### 2.5.1 ESLint

- **版本**: 6.7.0
- **babel-eslint**: 9.0.0
- **eslint-plugin-babel**: 4.1.2
- **用途**: 代码质量检查

#### 2.5.2 Prettier

- **版本**: 1.11.1
- **用途**: 代码格式化

#### 2.5.3 Git Hooks

- **husky**: 1.0.0-rc.1
- **lint-staged**: 7.0.0
- **用途**: 提交前代码检查

### 2.6 工具库

| 库名 | 版本 | 用途 |
|-----|------|------|
| lodash | 4.17.11 / 4.17.21 | 实用工具库 |
| moment | 2.19.1 | 日期处理 |
| axios | 0.18.0 | HTTP客户端 |
| jquery | 3.5.1 | DOM操作 |
| jquery-ui | 1.12.1 | UI组件 |
| clipboard | 2.0.1 | 剪贴板操作 |
| array-move | 2.2.1 | 数组元素移动 |
| react-sortable-hoc | 1.11.0 | 可排序组件 |
| react-table | 6.8.6 | 表格组件 |
| prop-types | 15.6.0 | 类型检查 |

### 2.7 前端项目结构

典型的前端模块结构（以extbanner为例）：

```
extbanner/ui/
├── src/
│   ├── services/          # API服务层
│   │   └── list.js
│   ├── Channel.js         # 渠道组件
│   ├── CustomProperty.js  # 自定义属性组件
│   ├── GroupSelector.js   # 组选择器组件
│   ├── Header.js          # 头部组件
│   ├── Header.less        # 头部样式
│   ├── Model.js           # 模型组件
│   ├── Model.less         # 模型样式
│   ├── ModelList.js       # 模型列表组件
│   ├── ModelList.less     # 模型列表样式
│   ├── SubMenu.js         # 子菜单组件
│   ├── index.js           # 入口文件
│   └── index.less         # 全局样式
├── .babelrc               # Babel配置
├── .eslintrc.js           # ESLint配置
├── .huskyrc               # Husky配置
├── .lintstagedrc          # Lint-staged配置
├── .npmrc                 # NPM配置
├── dependencies.js        # 依赖配置
├── mount.js               # 挂载脚本
├── package.json           # 项目配置
├── template.html          # HTML模板
└── webpack.config.js      # Webpack配置
```

### 2.8 前端模块对比

| 特性 | extbanner | uow-modal | uow-screenad | uow-voc |
|-----|-----------|-----------|--------------|---------|
| React版本 | 16.11.0 | 16.11.0 | 16.11.0 | 16.11.0 |
| Ant Design版本 | 3.24.3 | 3.24.3 | 3.26.18 | 3.24.3 |
| Webpack版本 | 3.9.1 | 4.43.0 | 4.43.0 | 4.43.0 |
| Redux | ✅ | ❌ | ✅ | ❌ |
| Axios | ✅ | ❌ | ✅ | ❌ |
| React Hot Loader | ✅ | ❌ | ✅ | ❌ |

---

## 3. 后端技术栈分析

### 3.1 核心框架

#### 3.1.1 Grails

- **用途**: 基于Groovy的Web应用框架
- **特点**:
  - 约定优于配置
  - 基于Spring Boot
  - 支持GORM（Grails ORM）

#### 3.1.2 Spring Boot

- **用途**: 应用框架
- **使用组件**:
  - spring-boot-starter-logging
  - spring-boot-autoconfigure
  - spring-boot-starter-actuator
  - spring-boot-starter-jetty / spring-boot-starter-tomcat

### 3.2 构建工具

#### 3.2.1 Gradle

- **用途**: 项目构建和依赖管理
- **特点**:
  - 支持多模块构建
  - 灵活的依赖管理
  - 支持Maven仓库

### 3.3 数据持久化

#### 3.3.1 GORM (Grails ORM)

- **用途**: 对象关系映射
- **特点**:
  - 基于Hibernate
  - 支持多种数据源
  - 动态查询方法

#### 3.3.2 Hibernate

- **版本**: 5.2.0.Final / 5.1.16.Final
- **用途**: ORM框架

#### 3.3.3 数据库

- **MySQL**: 主数据库
- **H2**: 测试数据库
- **Liquibase**: 数据库版本控制

### 3.4 消息队列

#### 3.4.1 Kafka

- **kafka-clients**: 2.3.+
- **用途**: 分布式消息系统
- **集成**: akka-stream-kafka

#### 3.4.2 RabbitMQ

- **amqp-client**: 4.1.1
- **用途**: 消息队列
- **集成**: akka-stream-alpakka-amqp

### 3.5 缓存

#### 3.5.1 Redis

- **jedis**: 2.9.0 / 2.9.3 / 3.5.2
- **用途**: 分布式缓存

### 3.6 任务调度

#### 3.6.1 Quartz

- **grails.plugins:quartz**: 2.0.12
- **用途**: 定时任务调度

### 3.7 响应式编程

#### 3.7.1 Akka

- **akka-actor**: 2.5.19
- **akka-stream**: 2.5.19
- **akka-http**: 10.1.6
- **akka-slf4j**: 2.5.19
- **用途**: 并发和分布式应用框架

### 3.8 监控和指标

#### 3.8.1 Micrometer

- **micrometer-core**: 1.7.1
- **micrometer-registry-prometheus**: 1.7.0
- **用途**: 应用指标监控

#### 3.8.2 Kamon

- **kamon-system-metrics**: 1.0.0
- **kamon-statsd**: 1.0.0
- **用途**: 应用监控

### 3.9 日志

- **logback-classic**: 1.2.3
- **logstash-logback-encoder**: 4.7
- **slf4j-api**: 1.7.25

### 3.10 其他依赖

| 库名 | 版本 | 用途 |
|-----|------|------|
| joda-time | 2.7 / 2.10.5 | 日期处理 |
| commons-io | 2.4 | IO工具 |
| commons-codec | 1.10 | 编码工具 |
| guava | 16.0.1 | 工具库 |
| poi / poi-ooxml | 3.8 | Excel处理 |
| httpclient / httpmime | 4.5.2 / 4.5.3 | HTTP客户端 |
| jackson-databind | - | JSON处理 |
| dom4j | 1.6.1 | XML解析 |
| jaxen | 1.1.6 | XPath处理 |
| axis | 1.4 | Web Service |
| spring-retry | 1.2.1.RELEASE | 重试机制 |
| qrgen | 2.0 | 二维码生成 |
| filters | 2.0.235 | 图像处理 |

---

## 4. 开发和部署

### 4.1 开发环境

- **IDE**: IntelliJ IDEA (推荐)
- **JDK**: Java 8+
- **Node.js**: 前端构建
- **Gradle**: 后端构建

### 4.2 环境变量

部分模块需要配置环境变量（如uow-voc）：

- dmhub_openApi_appId
- dmhub_openApi_appSecret
- ssc_apiKey
- ssc_apiSecret
- ssc_bcCode
- ssc_encryptKey

### 4.3 构建命令

#### 前端构建

```bash
cd extbanner/ui
npm install
npm run build
```

#### 后端构建

```bash
./gradlew build
```

### 4.4 部署

- **Docker**: 每个模块都有Dockerfile
- **Jenkins**: 持续集成配置
- **WAR包**: 生成WAR包部署到Servlet容器

---

## 5. 技术特点总结

### 5.1 前端技术特点

1. **React生态**: 使用React 16.x + React Router 3.x + Redux构建单页应用
2. **组件化**: 采用组件化开发模式，代码复用性高
3. **样式方案**: 使用Less作为CSS预处理器
4. **UI组件库**: 基于Ant Design 3.x，配合内部组件库
5. **构建工具**: 使用Webpack进行模块打包，支持热更新
6. **代码规范**: 使用ESLint + Prettier保证代码质量

### 5.2 后端技术特点

1. **Grails框架**: 基于Groovy的快速开发框架，约定优于配置
2. **Spring Boot集成**: 利用Spring Boot的自动配置和生态系统
3. **GORM**: 强大的ORM框架，支持多种数据源
4. **消息队列**: 集成Kafka和RabbitMQ，支持异步处理
5. **响应式编程**: 使用Akka框架处理并发和流数据
6. **监控**: 集成Micrometer和Kamon，支持应用监控

### 5.3 架构特点

1. **微服务架构**: 多个独立模块，职责分离
2. **前后端分离**: 前端独立开发，通过API与后端交互
3. **容器化部署**: 支持Docker容器化部署
4. **持续集成**: 集成Jenkins进行CI/CD

---

## 6. 技术栈版本汇总

### 6.1 前端核心依赖

| 依赖 | 版本 |
|-----|------|
| react | 16.11.0 |
| react-dom | 16.11.0 |
| react-router | 3.0.0 |
| redux | 3.7.0 |
| react-redux | 5.0.6 |
| redux-thunk | 2.2.0 |
| antd | 3.24.3 / 3.26.18 |
| webpack | 3.9.1 / 4.43.0 |
| @babel/core | 7.10.2 |
| less | 2.7.3 |
| eslint | 6.7.0 |

### 6.2 后端核心依赖

| 依赖 | 版本 |
|-----|------|
| Grails | - (基于Spring Boot) |
| Spring Boot | - |
| Hibernate | 5.2.0.Final / 5.1.16.Final |
| MySQL Connector | - |
| Kafka Clients | 2.3.+ |
| RabbitMQ Client | 4.1.1 |
| Jedis | 2.9.0 / 2.9.3 / 3.5.2 |
| Quartz | 2.0.12 |
| Akka | 2.5.19 |
| Liquibase | 3.5.5 / 3.10.1 |

---

## 7. 参考文档

- [React官方文档](https://reactjs.org/)
- [Ant Design 3.x文档](https://3x.ant.design/)
- [Grails官方文档](https://grails.org/)
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)
