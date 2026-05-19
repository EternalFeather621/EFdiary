# EFDiary

EFDiary 是一个适用于 Minecraft Bukkit / Spigot / Paper 服务端的全服日记插件。

玩家可以在服务器中写入全服日记，所有玩家都可以按时间顺序查看服务器中的日记内容。  
每条日记都会记录编号、日期、时间、玩家名和留言内容，适合用于生存服记录服务器事件、玩家留言、日常趣事和服务器回忆。

## 功能介绍

- 支持普通玩家写入全服日记
- 支持普通玩家查看全服日记
- 每条日记包含编号、日期、时间、玩家名、留言内容
- 日记按照真实日记顺序从旧到新显示
- 支持分页查看日记
- 支持聊天框点击上一页 / 下一页翻页
- 支持配置写日记冷却时间
- 支持配置单条日记最大字数
- 支持管理员删除指定编号的日记
- 支持管理员重载配置文件
- 支持管理员将全服日记导出为署名书
- 日记数据自动保存到 `diary.yml`

## 指令列表

| 指令 | 说明 | 权限 |
|---|---|---|
| `/efdiary` | 查看全服日记第一页 | 无 |
| `/efdiary help` | 查看插件帮助 | 无 |
| `/efdiary read` | 查看全服日记第一页 | 无 |
| `/efdiary page <页数>` | 查看指定页日记 | 无 |
| `/efdiary write` | 进入写日记模式 | 无 |
| `/efdiary write <内容>` | 直接写入一条日记 | 无 |
| `/efdiary cancel` | 取消正在输入的日记 | 无 |
| `/efdiary delete <编号>` | 删除指定编号的日记 | `efdiary.admin` |
| `/efdiary export` | 导出全服日记为署名书 | `efdiary.admin` |
| `/efdiary export <书名>` | 使用指定书名导出全服日记 | `efdiary.admin` |
| `/efdiary reload` | 重载配置文件和日记数据 | `efdiary.admin` |

## 权限节点

| 权限 | 说明 | 默认 |
|---|---|---|
| `efdiary.admin` | 允许管理全服日记 | OP |

## 使用示例

写入一条日记：

```text
/efdiary write 今天和大家一起建好了出生点，很开心。
```

进入写日记模式：

```text
/efdiary write
```

然后在聊天框输入日记内容。  
输入 `cancel` 可以取消写入。

查看全服日记：

```text
/efdiary
```

查看指定页：

```text
/efdiary page 2
```

管理员删除指定日记：

```text
/efdiary delete 5
```

管理员导出全服日记为署名书：

```text
/efdiary export
```

管理员使用指定书名导出：

```text
/efdiary export 服务器回忆录
```

## 配置文件

插件首次运行后会生成：

```text
plugins/EFDiary/config.yml
```

默认配置示例：

```yml
settings:
  prefix: "&6[全服日记]&r "
  write-cooldown-seconds: 120
  max-message-length: 50
  entries-per-page: 8
  clickable-page-buttons: true

book:
  title: "全服日记"
  max-pages-per-book: 45
```

### 配置说明

| 配置项 | 说明 |
|---|---|
| `settings.prefix` | 插件消息前缀 |
| `settings.write-cooldown-seconds` | 玩家写日记冷却时间，单位秒 |
| `settings.max-message-length` | 每条日记最大字数 |
| `settings.entries-per-page` | 聊天框每页显示多少条日记 |
| `settings.clickable-page-buttons` | 是否启用点击翻页 |
| `book.title` | 导出书的默认标题 |
| `book.max-pages-per-book` | 每本书最大页数，建议不超过 50 |

## 日记数据文件

日记内容会保存到：

```text
plugins/EFDiary/diary.yml
```

示例：

```yml
next-id: 3
entries:
- id: 1
  uuid: 00000000-0000-0000-0000-000000000000
  name: Steve
  date: 2026年5月19日 10:20:33
  content: 今天挖到了钻石。
- id: 2
  uuid: 00000000-0000-0000-0000-000000000000
  name: Alex
  date: 2026年5月19日 10:25:10
  content: 出生点终于建好了。
```

## 兼容说明

当前主要开发和测试环境：

```text
Paper / Spigot / Bukkit 1.8.8
```

低版本兼容情况：

```text
CraftBukkit 1.7.2：实验性兼容
CraftBukkit 1.6.4：不保证完全兼容
```

如果在 1.7.2 中点击翻页无法显示或无法点击，可以在配置文件中关闭点击翻页：

```yml
settings:
  clickable-page-buttons: false
```

关闭后，插件会显示普通翻页指令：

```text
上一页：/efdiary page 1
下一页：/efdiary page 3
```

## 安装方法

1. 下载 `EFDiary.jar`
2. 将 jar 文件放入服务器的 `plugins` 文件夹
3. 重启服务器
4. 修改 `plugins/EFDiary/config.yml`
5. 执行 `/efdiary reload` 或重启服务器

## 编译方法

本项目使用 Maven 构建。

在项目根目录执行：

```bash
mvn package
```

编译完成后，插件 jar 位于：

```text
target/EFDiary.jar
```

## 版本记录

### v1.0.0

- 新增全服日记写入功能
- 新增全服日记查看功能
- 新增日记编号、日期、时间、玩家名、内容记录
- 新增分页查看功能
- 新增点击上一页 / 下一页翻页功能
- 新增写日记冷却限制
- 新增单条日记字数限制
- 新增管理员删除日记功能
- 新增管理员重载配置功能
- 新增管理员导出全服日记为署名书功能
- 新增 `diary.yml` 数据保存