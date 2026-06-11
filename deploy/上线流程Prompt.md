# 上线流程 Prompt

## 执行清单

### Step 1: GitHub

```bash
cd gaokao-project

# 创建 .gitignore（已存在于 deploy/指南中）
# 复制到项目根目录
cp deploy/.gitignore . 2>/dev/null

# 初始化并推送
git init
git add .
git commit -m "init: 高考志愿填报系统"
git remote add origin https://github.com/你的用户名/gaokao-volunteer.git
git branch -M main
git push -u origin main
```

**验收**：GitHub 仓库页面可见完整项目结构，无 target/、node_modules/、crawl_progress.json

---

### Step 2: 数据库上线

```bash
# A. 购买阿里云 RDS MySQL 8.0（1核1G 20GB）
# B. 控制台创建数据库 gaokao_db
# C. 添加白名单：你的公网 IP

# D. 本地导出
docker exec gaokao_mysql mysqldump -uroot -proot123456 --default-character-set=utf8mb4 gaokao_db > /tmp/gaokao_dump.sql

# E. 导入到 RDS
mysql -h xxxx.mysql.rds.aliyuncs.com -uroot -p gaokao_db < /tmp/gaokao_dump.sql

# F. 验证
mysql -h xxxx.mysql.rds.aliyuncs.com -uroot -p gaokao_db -e "
  SELECT COUNT(*) FROM universities;
  SELECT COUNT(*) FROM admission_data;
  SELECT COUNT(*) FROM major_scores;
"
```

**验收**：大学 2967、录取 ~13万、专业 ~185万

---

### Step 3: 后端上线

```bash
# A. 创建生产配置
cat > gaokao-server/src/main/resources/application-prod.yml << 'EOF'
spring:
  datasource:
    url: jdbc:mysql://xxxx.mysql.rds.aliyuncs.com:3306/gaokao_db?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=Asia/Shanghai
    username: root
    password: 你的RDS密码
server:
  port: 8080
EOF

# B. 打包
cd gaokao-server
mvn clean package -DskipTests

# C. 上传到云服务器
scp target/gaokao-server-1.0.0.jar user@服务器IP:/opt/gaokao/

# D. SSH 登录服务器，创建 systemd 服务
ssh user@服务器IP
sudo tee /etc/systemd/system/gaokao.service << 'EOF'
[Unit]
Description=GaoKao Server
After=network.target

[Service]
Type=simple
WorkingDirectory=/opt/gaokao
ExecStart=/usr/bin/java -jar gaokao-server-1.0.0.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable gaokao
sudo systemctl start gaokao

# E. 验证
curl http://服务器IP:8080/api/university/list?size=1
```

**验收**：返回 JSON，code=200，有大学数据

---

### Step 4: 前端上线

```bash
# A. 打包
cd gaokao-uniapp
npm run build

# B. 上传到服务器
scp -r dist/* user@服务器IP:/opt/gaokao/dist/

# C. Nginx 配置
ssh user@服务器IP
sudo tee /etc/nginx/sites-available/gaokao << 'EOF'
server {
    listen 80;
    server_name your-domain.com;  # 或服务器IP

    location / {
        root /opt/gaokao/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
EOF

sudo ln -s /etc/nginx/sites-available/gaokao /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx

# D. 验证
curl http://服务器IP/
```

**验收**：浏览器打开 http://服务器IP 显示首页，能查询院校和推荐

---

### Step 5: 域名 + HTTPS

```bash
# A. 购买域名（阿里云/腾讯云）
# B. 域名备案（国内服务器必须，约 1-2 周）
# C. DNS 解析：A 记录指向服务器 IP

# D. 申请 SSL 证书
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com

# E. 自动续期
sudo certbot renew --dry-run

# F. 验证
curl https://your-domain.com/api/university/list?size=1
```

**验收**：https://your-domain.com 可访问，浏览器显示安全锁

---

### Step 6: 小程序（可选）

```
1. 用 HBuilderX 创建 uni-app 项目
2. 复用现有页面逻辑和 API 调用
3. 将 fetch 改为 uni.request
4. 将 vue-router 改为 uni-app 路由
5. 微信公众平台注册小程序
6. 配置服务器域名（需 HTTPS）
7. 接入微信登录（wx.login → 后端换 openid）
8. 提交审核
```

---

## 关键配置速查

| 配置 | 值 |
|------|-----|
| RDS 地址 | xxxx.mysql.rds.aliyuncs.com |
| RDS 密码 | （控制台设置） |
| 服务器 IP | （云服务器公网 IP） |
| 域名 | your-domain.com |
| 后端端口 | 8080 |
| 前端端口 | Nginx 80/443 |
| JWT Secret | 部署前修改 JwtUtil.java 中的 SECRET |
| 管理员 | phone=admin（DataInitializer 自动创建） |

## 上线前检查

- [ ] 数据库连接测试通过
- [ ] 后端 API 返回正确数据
- [ ] 前端页面可正常访问
- [ ] 985/211 标签正确
- [ ] 推荐算法返回合理结果
- [ ] 管理员可登录后台
- [ ] JWT Secret 已修改（非默认值）
- [ ] 生产环境密码已修改（非 root123456）
