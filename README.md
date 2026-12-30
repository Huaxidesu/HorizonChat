# HorizonChat

面向 Minecraft 1.7.10（GTNH / Thermos）服务端的聊天格式化、跨服转发与服务端管理工具模组。单 jar 即可运行；客户端可选安装同一 jar 获得成就检测、聊天头像兼容与客户端图标导出指令。

## 特性

- 按权限和 OP 等级匹配聊天样式规则，支持颜色、多行悬停、点击命令、补全与链接。
- 同代理网络内跨服转发聊天，各服按自身样式渲染。
- 任务书分享与 NEI 物品链接转发。
- 成就公告、@提醒、客户端聊天头像界面与宽版本能力协商。聊天头像由可选的 HorizonSkin 提供本地皮肤数据，本模组只负责界面呈现。
- 世界名与家园名可通过指令维护。

## 指令

- 根指令主入口：`/horizonchat ...`；长期兼容别名：`/gtchat ...`。
- 子命令包括 `reload`、`version`、`status`、`world`、`home`、`test`、`tpx` 等。

## 服务端管理工具

配置中的 `server-tools` 控制以下功能，默认开启。模板颜色码只在模板中生效，用户输入的理由和公告正文按纯文字处理。

| 原生入口 | 用途 | 权限 |
|---|---|---|
| `/horizonchat:kickall [理由...]` | 停服全体踢出并上报本次维护理由 | 仅控制台 / RCON |
| `/horizonchat:kick <在线玩家> [理由...]` | 单玩家带理由踢出 | OP |
| `/horizonchat:broadcast <正文...>` | 当前子服全服公告 | OP |

同时保留 `/gtchat:kickall`、`/gtchat:kick`、`/gtchat:broadcast`，并兼容常见 Essentials 命令名与别名。检测到 Essentials / EssentialsX 已加载且启用时，三套功能全部自动停用，不支持强制覆盖。

停服踢出可通过在线玩家连接向 HorizonBridge 上报本次理由；仅维护已开启时更新代理维护提示并持久化。旧版 AutoSaveRestart 的 `essentials:kickall <理由>` 调用方式保持兼容。

## 聊天头像

- 客户端安装兼容的 HorizonSkin 0.2.0 及以上版本时，聊天与 Tab 头像自动开启；未安装 HorizonSkin、仅安装旧版或接口未就绪时不开启，不预留头像位置、不请求皮肤，也不显示替代头像。HorizonSkin 是皮肤查询、缓存、校验、缩放与头像像素投影的唯一实现者。
- `config/gtnchat/config.yml` 的 `avatars.enabled`（默认 `true`）控制聊天头像界面；`avatars.overrideNecroTempus`（默认 `true`）控制系统 `overridden` 与 NecroTempus 同时绘制头像时的接管，关闭则让出。
- 从旧版升级且新配置尚无 `avatars` 键时，首次读取会导入旧 `SkinCache/config.json` 的 `chatAvatars.enabled` 与 `chatAvatars.overrideNecroTempus`，不改写皮肤缓存文件。新配置显式写入 `avatars` 后以新值为准。
- 仅安装 HorizonChat 仍可使用聊天格式化、跨服转发与管理功能；没有 HorizonSkin 时不会显示聊天头像。

## 客户端图标指令

- 主入口：`/horizonicons ...`；旧别名：`/aemobileicons ...`。
- 子命令包括 `dump`、`dumpicons`、`dumpcolors`。

## 构建

需要 Java 8，执行 `./gradlew build --offline`，产物位于 `build/libs/`。Forge mod id、配置目录与聊天通道保持兼容。

## 许可
MIT。