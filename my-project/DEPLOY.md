# 部署说明（快速参考）

下面给出一种把 H5 静态构建并使用 Docker + Nginx 部署的简单流程。具体命令请根据你的构建脚本和目标平台调整。

1) 配置环境变量

- 开发：编辑 `.env.development`，设置 `VUE_APP_API_BASE_URL` 指向你的本地后端。
- 生产：编辑 `.env.production`，设置 `VUE_APP_API_BASE_URL` 为正式后端地址。

2) 本地构建（H5）

在 Windows PowerShell 下（项目根）：

```powershell
# 安装依赖
pnpm install

# 构建 H5（根据 package.json 中的脚本）
pnpm run build:h5
```

构建输出（取决于 uni-app 配置）通常位于 `dist/build/h5` 或 `dist/h5`，请根据实际路径调整 `Dockerfile`。

3) 使用 Docker 部署

```powershell
docker build -t my-app:latest .
docker run -d -p 80:80 --name my-app my-app:latest
```

4) 常见提示

- 如果你的后端在另一个域名，建议使用 Nginx 反向代理或启用 CORS。
- 如果构建输出路径与 `Dockerfile` 中不同，请修改 `Dockerfile` 中的 COPY 段。
- 在 uni-app 中，环境变量读取通常需要在构建前通过 `.env.*` 或在构建命令中指定（例如 `VUE_APP_API_BASE_URL=https://api... pnpm run build:h5`）。

如果你希望我根据你的项目的 `package.json` 中实际的 build 脚本以及 uni-app 的输出路径微调 `Dockerfile` 和说明，请把 `package.json` 发来或让我读取它，我会把文件调整为一键构建可用的版本。
