# 🎓 高考志愿填报系统

基于掌上高考数据的位次法智能志愿推荐平台。

## 功能

| 功能 | 说明 |
|------|------|
| 🏫 院校查询 | 2,967 所高校，985/211/双一流筛选，详情页含专业列表 |
| 📊 分数线查询 | 按省份+年份+科类，从高到低排序 |
| 🔬 专业查找 | 按专业名称+省份+年份+分数位次搜索 |
| ✨ 智能填报 | 位次法推荐（冲/稳/保），同省学校优先，每类 50 所 |
| 🔐 用户系统 | 手机号登录/注册，JWT 认证，注销账号 |
| 🔧 管理后台 | 用户 CRUD、批量删除、统计仪表盘 |

## 技术栈

| 层 | 技术 |
|----|------|
| 前端 | Vue 3 + Vite + Pinia + Vue Router |
| 后端 | Spring Boot 3.2 + MyBatis-Plus 3.5 + JWT |
| 数据库 | MySQL 8.0 |
| 爬虫 | Python 3.12 + requests + pymysql（16 线程并发） |
| 容器 | Docker Compose（MySQL + Redis + MinIO） |

## 数据规模

| 数据 | 数量 | 来源 |
|------|------|------|
| 大学 | 2,967 所 | 掌上高考 API |
| 录取数据 | ~13 万条 | 掌上高考 API（清洗后） |
| 专业数据 | ~185 万条 | 掌上高考 API |
| 省份 | 31 省全覆盖 | |

## 快速启动

```bash
# 1. 启动数据库
docker-compose up -d

# 2. 建表
docker exec -i gaokao_mysql mysql -uroot -proot123456 gaokao_db < sql/init.sql

# 3. 采集数据（约 3-4 小时）
cd gaokao-crawler
pip install requests pymysql
python crawl_and_import.py

# 4. 启动后端
cd gaokao-server
mvn spring-boot:run -DskipTests

# 5. 启动前端
cd gaokao-uniapp
npm install
npm run dev
```

访问 http://localhost:5174

管理员登录：手机号输入 `admin`

## 项目结构

```
gaokao-project/
├── sql/init.sql                    # 建表脚本
├── gaokao-crawler/                 # Python 数据采集
│   ├── crawl_and_import.py
│   └── requirements.txt
├── gaokao-server/                  # Spring Boot 后端
│   └── src/main/java/com/gaokao/
│       ├── controller/             # 6 个 Controller
│       ├── service/                # 推荐算法
│       ├── entity/ + mapper/
│       └── config/                 # JWT + 拦截器
├── gaokao-uniapp/                  # Vue 3 前端
│   └── src/
│       ├── pages/                  # 10 个页面
│       ├── components/             # SchoolCard
│       ├── api/                    # 请求封装
│       └── store/                  # Pinia
├── deploy/                         # 部署文档
│   ├── 上线部署指南.md
│   └── 上线流程Prompt.md
├── docker-compose.yml
├── 开发流程Prompt.md
├── 一键采集任务.md
└── README.md
```

## 推荐算法

**位次法 + 分数兜底**：

```
diffRate = (学校位次 - 用户位次) / 用户位次

冲一冲: diff ∈ [-0.60, -0.15)  录取率 25%-50%  ×50 所
稳一稳: diff ∈ [-0.15,  0.50]  录取率 50%-80%  ×50 所
保一保: diff ∈ ( 0.50,   ∞  )  录取率 80%+     ×50 所

排序: 985 > 211 > 同省优先 > 匹配率
```

分数不参与推荐，仅用位次。无位次时用分数估算。

## 文档

| 文档 | 说明 |
|------|------|
| [开发流程Prompt.md](开发流程Prompt.md) | 开发执行指南（4 个 Phase） |
| [一键采集任务.md](一键采集任务.md) | 数据采集规范 + 踩坑记录 |
| [上线部署指南.md](deploy/上线部署指南.md) | GitHub/数据库/后端/前端/小程序部署 |
| [上线流程Prompt.md](deploy/上线流程Prompt.md) | 上线执行清单（6 个 Step） |

## 注意事项

- 数据来源：掌上高考（eol.cn）公开 API，仅供学习研究
- 艺术/体育/提前批的位次是批次内排名，已清洗为 NULL
- 志愿建议仅供参考

## License

学习项目，非商业用途。
