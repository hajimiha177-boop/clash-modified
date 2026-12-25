# Clash 修改版 Android 项目源码

此源码包包含本次修改后的 CMFA 2.11.38 项目源文件、Gradle 工程配置、Android 资源和 Clash 内核子模块快照。已排除本地 SDK 配置、构建缓存、生成的 APK 和签名私钥。

## 构建

1. 安装与工程匹配的 JDK、Android SDK、Android NDK、CMake 和 Go。
2. 在项目根目录创建 `local.properties`，填写本机 Android SDK 路径，例如：

   ```properties
   sdk.dir=/你的/Android/Sdk
   ```

3. 在项目根目录执行：

   ```bash
   ./gradlew :app:assembleMetaRelease
   ```

   ARM64 APK 默认输出在 `app/build/outputs/apk/meta/release/`。

## 签名

为避免泄露签名私钥，本源码包不包含 `release.keystore` 或 `signing.properties`。未提供个人签名配置时，Release 构建会使用 Android 默认的 debug 签名，仅适合测试分发；如需与已有安装包覆盖升级或正式分发，请使用你自己的签名密钥，并妥善保存。

本项目的应用包名为 `com.github.metacubex.clash.dashboard`，版本为 `2.11.38`。
