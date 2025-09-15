# 医废芯片读取模块 Android App

## 项目简介

这是一个基于Android NFC技术的医废芯片读取模块，用于医疗废物芯片的读取和识别。应用通过读取NFC芯片来获取芯片信息，并记录操作日志。

## 功能特性

- **NFC芯片读取**：支持读取MifareUltralight等多种NFC芯片类型
- **用户认证**：安全的用户登录系统，支持HmacMD5签名验证
- **芯片查询**：查询芯片绑定状态和相关信息
- **箱包绑定**：将芯片与医废箱包进行绑定
- **入库管理**：医废箱包的入库操作和记录
- **实时日志**：操作过程的实时反馈和日志记录

## 技术架构

### 开发环境
- **语言**：Kotlin
- **最低SDK版本**：API 21 (Android 5.0)
- **目标SDK版本**：API 34 (Android 14)
- **构建工具**：Gradle 8.0

### 核心技术
- **NFC技术**：Android NFC API + chip.aar库
- **网络请求**：原生HttpURLConnection
- **数据解析**：JSON (org.json)
- **加密算法**：HmacMD5签名
- **UI框架**：Android原生UI + CardView

### 项目结构
```
app/
├── src/main/
│   ├── java/com/medicalwaste/app/
│   │   ├── MainActivity.kt              # 主活动
│   │   ├── nfc/
│   │   │   └── NfcManager.kt           # NFC管理器
│   │   └── api/
│   │       └── ApiService.kt           # API服务
│   ├── res/
│   │   ├── layout/
│   │   │   └── activity_main.xml       # 主界面布局
│   │   ├── values/
│   │   │   ├── colors.xml              # 颜色资源
│   │   │   └── strings.xml             # 字符串资源
│   │   └── xml/
│   │       └── nfc_tech_filter.xml     # NFC技术过滤器
│   ├── AndroidManifest.xml             # 应用清单
│   └── libs/
│       └── chip.aar                    # NFC芯片库
└── build.gradle                        # 模块构建配置
```

## API接口

### 服务器地址
```
http://192.168.1.100:8080
```

### 接口列表

1. **用户登录**
   - 地址：`/api/user/login`
   - 方法：POST
   - 参数：username, password, timestamp, signature

2. **查询芯片信息**
   - 地址：`/api/chip/query`
   - 方法：POST
   - 参数：chipContent, timestamp, signature
   - 认证：Bearer Token

3. **芯片绑定箱包码**
   - 地址：`/api/chip/bind`
   - 方法：POST
   - 参数：chipContent, boxCode, timestamp, signature
   - 认证：Bearer Token

4. **芯片箱包捆绑入库**
   - 地址：`/api/chip/storage`
   - 方法：POST
   - 参数：chipContent, boxCode, wasteType, weight, timestamp, signature
   - 认证：Bearer Token

## 安装和运行

### 前置要求
- Android Studio Arctic Fox 或更高版本
- Android SDK API 21+
- 支持NFC的Android设备

### 构建步骤

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd MedicalWasteApp
   ```

2. **导入Android Studio**
   - 打开Android Studio
   - 选择 "Open an existing project"
   - 选择项目根目录

3. **同步依赖**
   ```bash
   ./gradlew build
   ```

4. **运行应用**
   - 连接Android设备或启动模拟器
   - 点击运行按钮或执行：
   ```bash
   ./gradlew installDebug
   ```

### 权限配置

应用需要以下权限：
- `android.permission.NFC`：NFC功能
- `android.permission.INTERNET`：网络访问
- `android.permission.ACCESS_NETWORK_STATE`：网络状态检查

## 使用说明

### 基本操作流程

1. **启动应用**
   - 确保设备NFC功能已开启
   - 应用会自动检测NFC状态

2. **用户登录**
   - 输入用户名和密码
   - 点击登录按钮
   - 等待服务器验证

3. **读取芯片**
   - 将NFC芯片靠近设备背面
   - 应用会自动读取芯片内容
   - 显示30位芯片标识

4. **查询芯片信息**
   - 读取芯片后点击"查询芯片"
   - 查看芯片绑定状态和相关信息

5. **绑定箱包**
   - 输入箱包码
   - 点击"绑定箱包"按钮
   - 确认绑定结果

6. **入库操作**
   - 确保芯片已绑定箱包
   - 点击"入库操作"按钮
   - 完成入库流程

### 注意事项

- 确保设备支持并已启用NFC功能
- 芯片读取时保持设备稳定，避免移动
- 网络连接异常时会显示相应错误信息
- 所有操作都有实时日志反馈

## 开发说明

### 核心类说明

**MainActivity.kt**
- 应用主界面控制器
- 处理用户交互和界面更新
- 管理NFC生命周期

**NfcManager.kt**
- NFC功能封装类
- 支持多种芯片类型读取
- 提供前台调度管理

**ApiService.kt**
- 网络API服务类
- 实现所有后端接口调用
- 包含HmacMD5签名验证

### 自定义配置

**修改服务器地址**
```kotlin
// 在 ApiService.kt 中修改
private const val BASE_URL = "http://your-server:port"
```

**修改签名密钥**
```kotlin
// 在 ApiService.kt 中修改
val secretKey = "your_secret_key"
```

## 故障排除

### 常见问题

1. **NFC无法读取**
   - 检查设备NFC功能是否开启
   - 确认芯片类型是否支持
   - 尝试调整芯片与设备的距离和角度

2. **网络请求失败**
   - 检查网络连接状态
   - 确认服务器地址和端口
   - 查看防火墙设置

3. **登录失败**
   - 验证用户名和密码
   - 检查服务器状态
   - 确认签名算法配置

### 调试模式

启用详细日志输出：
```kotlin
// 在相关类中添加
private const val DEBUG = true
if (DEBUG) Log.d(TAG, "Debug message")
```

## 版本历史

- **v1.0.0** - 初始版本
  - 基础NFC读取功能
  - 用户登录和API集成
  - 芯片查询、绑定、入库功能

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 联系方式

如有问题或建议，请联系开发团队。