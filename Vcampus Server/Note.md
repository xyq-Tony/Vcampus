# 项目文档

## 项目任务

1. 系统登录
2. 课程（选课，课表等）
3. 商店
4. 银行
5. 图书馆

## 负责任务

1. 数据库表项及字段设计
2. 实例化对象设计
3. DAO层设计
4. Service层

## 项目架构

```text
StudentManagementSystem/      # 项目根目录
├── src/
│   └── main/
│       ├── java/             # Java源代码目录
│       │   └── com/
│       │       └── yourcompany/
│       │           └── sms/  # 项目基础包（com.公司名.项目名）
│       │               ├── common/          # 公共包
│       │               │   ├── filter/      # 过滤器，如编码过滤器、登录验证过滤器
│       │               │   ├── listener/    # 监听器
│       │               │   ├── util/        # 工具类，如数据库工具类、字符串工具类
│       │               │   └── model/       # 公共模型，如统一响应JSON的Result类
│       │               ├── module/          # 模块包（核心！按功能划分）
│       │               │   ├── auth/        # 认证授权模块（登录、注销）
│       │               │   │   ├── controller/  # Servlet
│       │               │   │   ├── service/     # 服务接口和实现
│       │               │   │   ├── dao/         # 数据访问接口和实现
│       │               │   │   ├── entity/      # 实体类，如User
│       │               │   │   └── vo/          # 值对象，如LoginVO
│       │               │   ├── course/       # 课程管理模块
│       │               │   │   ├── controller/
│       │               │   │   ├── service/
│       │               │   │   ├── dao/
│       │               │   │   ├── entity/     # 如Course, StudentCourse（选课表）
│       │               │   │   └── vo/
│       │               │   ├── library/      # 图书馆管理模块
│       │               │   │   └── ...       # 结构同上
│       │               │   └── store/        # 商店管理模块
│       │               │       └── ...       # 结构同上
│       │               └── MainServlet.java  # 可要可不要，常用于测试
│       ├── resources/        # 资源文件目录
│       │   ├── db/           # 数据库相关
│       │   │   ├── init.sql  # 数据库初始化SQL脚本
│       │   │   └── config.properties # 数据库连接池配置（可选位置）
│       │   └── log4j2.xml    # 日志配置文件
│       └── webapp/           # Web应用根目录，相当于网站的/
│           ├── WEB-INF/
│           │   ├── web.xml   # Web部署描述符，配置Servlet、Filter等
│           │   └── lib/      # Maven会自动管理，无需手动放jar包
│           ├── static/       # 静态资源目录（推荐）
│           │   ├── css/      # 放置Bootstrap等CSS文件
│           │   ├── js/       # 放置jQuery、自定义JS文件
│           │   └── img/      # 图片资源
│           ├── module/       # 按模块存放JSP页面（核心！）
│           │   ├── auth/     # 登录、注册等页面
│           │   ├── course/   # 课程相关页面
│           │   ├── library/  # 图书相关页面
│           │   └── store/    # 商店相关页面
│           ├── index.jsp     # 首页
│           ├── header.jsp    # 公共头部
│           ├── footer.jsp    # 公共底部
│           └── navbar.jsp    # 公共导航栏
└── pom.xml                   # Maven项目核心配置文件
```