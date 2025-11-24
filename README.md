# 抖音好友列表

## 项目简介

这是一个基于 Android 开发的抖音好友列表界面的模拟

## 功能特性

### UI
- **关注/取消关注**：
  - 关注按钮可快速关注或取消关注用户
  - 关注状态实时更新
  - 支持状态持久化

- **特别关注**：
  - 设置特别关注标识
  - 支持切换特别关注状态

- **备注功能**：
  - 为用户设置备注名
  - 备注名优先于昵称显示
  - 同时在详情页显示原昵称

- **排序功能**：
  - **特别关注优先**：特别关注的用户排在列表最前
  - **按关注时间排序**：最近关注的用户排在前面
  - **按关注状态排序**：已关注和未关注分组显示

### UX
- **用户详情弹窗**：
  - 点击列表项弹出底部详情面板
  - 显示用户昵称、抖音号、备注信息
  - 一键复制抖音号到剪贴板

### 数据管理
- **本地存储**：使用 Room 数据库实现数据持久化
- **实时同步**：数据变更后即时刷新界面
- **默认数据**：首次启动自动加载示例数据

## 技术栈

- **开发语言**：Kotlin
- **最低 SDK 版本**：24 (Android 7.0)
- **目标 SDK 版本**：36 (Android 16)
- **架构模式**：MVVM (ViewModel + LiveData)
- **数据库**：Room
- **界面组件**：
  - ViewPager2（页面切换）
  - TabLayout（标签导航）
  - RecyclerView（列表展示）
  - ViewBinding（视图绑定）

## 项目结构

```
app/src/main/java/com/bytedance/douyin_friend/
├── data/                    # 数据层
│   ├── local/              # 本地数据存储
│   │   ├── AppDatabase.kt  # Room 数据库
│   │   └── UserDao.kt      # 用户数据访问对象
│   ├── model/              # 数据模型
│   │   └── User.kt         # 用户实体类
│   └── repository/         # 数据仓库
│       └── UserRepository.kt
└── ui/                      # UI 层
    ├── adapter/            # 适配器
    │   ├── FollowAdapter.kt
    │   ├── FollowHeaderAdapter.kt
    │   └── HomePagerAdapter.kt
    ├── page/               # 页面片段
    │   ├── MutualFragment.kt      # 互相关注页面
    │   ├── FollowingFragment.kt   # 关注页面
    │   ├── FollowersFragment.kt   # 粉丝页面
    │   └── FriendsFragment.kt     # 好友页面
    ├── viewmodel/          # 视图模型
    │   └── FollowViewModel.kt
    └── MainActivity.kt     # 主活动
```

## 构建与运行

### 环境要求

- Android Studio
- JDK 11 或更高版本
- Android SDK 36

