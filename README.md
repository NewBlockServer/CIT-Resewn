这是一个fork，让你可以在更高的Minecraft(26.4)版本中使用cit功能：
https://github.com/SHsuperCM/CITResewn

分支说明：
- `26.2` — 适配 Minecraft 26.2
- `26.3` — 适配 Minecraft 26.3
- `26.4` — 适配 Minecraft 26.4

## 加载器支持

同一份代码同时构建 Fabric 与 NeoForge 版本：

- Fabric：`./gradlew build`，产物为 `build/libs/cit-resewn-<版本>.jar`
- NeoForge：`./gradlew :neoforge:build`，产物为 `neoforge/build/libs/cit-resewn-neoforge-<版本>.jar`

共享代码位于 `src/common`，加载器相关代码位于 `src/fabric` 与 `src/neoforge`。
NeoForge 版本需要 NeoForge `26.4.0.31-beta` 或更高版本（适配 Minecraft 26.4），
配置界面依赖可选模组 Cloth Config（NeoForge 版）。
