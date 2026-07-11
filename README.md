![title](images/tite.png)

[![Fabric](https://img.shields.io/badge/Fabric-supported-orange.svg)](https://fabricmc.net)
[![MC](https://img.shields.io/badge/MC-1.21.11-brightgreen.svg)](https://minecraft.wiki/w/Java_Edition_1.21.11)
![Static Badge](https://img.shields.io/badge/build-passing-brightgreen)

![Java](https://img.shields.io/badge/Java-21-orange)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-green)
![Version](https://img.shields.io/badge/版本-1.0.4-brightgreen)
![API](https://img.shields.io/badge/API-Fabric_API_1.21.11-lightgrey)


# Items Tweaks

## 简介

Items Tweaks 是一个 Minecraft Fabric 模组,为游戏添加了多种物品调整和新的游戏机制。该模组通过引入新的物品交互、自定义工具和自动化功能来增强原版游戏体验。

---

## 功能特性

### 1. 枯叶自燃系统

当枯叶物品实体在同一方块空间内堆积并超过256个时,会自动在该位置生成火焰将其烧毁。此功能有助于防止过多物品实体导致的卡顿,并添加了真实的燃烧机制。

- 检测频率: 每0.5秒
- 触发阈值: 256个枯叶物品
- 火焰生成位置: 枯叶物品所在位置

### 2. 黑曜石转换

- 用水瓶右键黑曜石可将其转换为哭泣的黑曜石(水瓶变为空瓶)
- 用空瓶右键哭泣的黑曜石可将其转换为普通黑曜石(空瓶变为水瓶)
- 实现两种黑曜石之间的自由转换

### 3. 圆石变黑曜石

使用黑色染料右键圆石可将其转换为黑曜石。在生存模式下会消耗一个黑色染料。

### 4. 甜浆果无冷却食用

右键甜浆果即可立即食用,无冷却时间且无进食动画。在生存和创造模式下均可使用。

### 5. 烈焰弹发射器

右键烈焰弹可以将其作为抛射物发射出去,而不是放置火焰。烈焰弹会沿你的视线方向飞行,击中目标后爆炸,造成伤害并生成火焰。非常适合战斗和破坏!

- 发射方向: 玩家视线方向
- 爆炸效果: 击中后造成伤害并生成火焰
- 使用方式: 对准方块或空中均可发射
- 消耗: 每次发射消耗一个烈焰弹(创造模式除外)

### 6. 旋风棒熔炼

在熔炉中熔炼旋风棒可以获得烈焰棒。这提供了一种无需前往下界就能获得烈焰棒的替代方式。

- 输入: 1 个旋风棒
- 产出: 1 个烈焰棒
- 经验: 0.7 XP
- 熔炼时间: 200 tick (10秒)

### 7. 激流三叉戟无水使用

在任何环境下都能使用带有激流附魔的三叉戟,无需在水中或雨天。模组会自动检测玩家是否手持三叉戟,并允许在任何地方使用激流效果。

- 使用环境: 任意环境(无需水或雨)
- 检测方式: 自动检测是否手持三叉戟
- 兼容性: 完全兼容原版激流机制
- 附魔要求: 三叉戟需要带有激流附魔

### 6. 自定义物品

- **落叶镐**: 用枯叶制作,用于高效收集枯叶
- **落叶剑**: 用枯叶制作的战斗武器,耐久度为10
- **发光火把**: 增强型照明工具(暂时未实现)
- **硬雪球**: 具有特殊属性的压缩雪球(暂时未实现)

### 8. 物品合成配方

- **末影之眼合成**:
  - 配方: 1 个末影珍珠 + 1 个烈焰棒
  - 产出: 2 个末影之眼

![](images/image03.png)

- **黑曜石合成**:
  - 配方: 1 个圆石 + 1 个黑色染料
  - 产出: 1 个黑曜石

![](images/image05.png)

- **钻石合成**:
  - 配方: 1 个青金石 + 1 个淡蓝色染料
  - 产出: 1 个钻石

![](images/image04.png)

- **橡木木板合成**:
  - 配方: 4 个枯叶
  - 产出: 1 个橡木木板

![](images/image08.png)

- **线合成**:
  - 配方: 1 个羊毛(任意颜色)
  - 产出: 4 个线

![](images/image07.png)

- **落叶镐合成**:
  - 配方: 如图所示
  - 产出: 如图所示

![](images/image09.png)

- **物品堆叠**: 优化了多种物品的堆叠上限

![](images/image06.png)

- **旋风棒熔炼**: 在熔炉中熔炼旋风棒获得烈焰棒

![](images/img10.png)

---

## 安装说明

### 前置要求

- Minecraft 1.21.11
- Fabric Loader
- Fabric API

### 安装步骤

1. 安装 Minecraft Fabric Loader
2. 下载 Fabric API 并放入 `mods` 文件夹
3. 下载 Items Tweaks 模组 jar 文件
4. 将模组 jar 放入 `mods` 文件夹
5. 使用 Fabric 配置启动 Minecraft


---

## 开发与构建

```bash
# 构建模组
./gradlew build

# 在开发环境中运行
./gradlew runClient
```

编译后的jar文件位于: `/build/libs/items-tweaks-<version>.jar`


---

## 贡献

欢迎贡献!请随时提交 issue 和 pull request。

---

## 支持

如果你喜欢这个模组,请考虑在 GitHub 上给它一个 ⭐!

