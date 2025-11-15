# Redis使用

# 注意：使用管理员身份进入终端操作(并不是cmd命令窗口)

## 一、文档说明



*   适用环境：Windows 10/11 系统

*   Redis 版本：8.2.1（通过 Chocolatey 包管理器安装，稳定适配 Spring Boot 2.7.18）

*   核心说明：因 Redis 8.2.1 对 Windows 服务注册存在兼容性问题，最终采用 **“临时启动模式”**（无需注册服务，直接启动进程），该模式已验证可稳定支撑项目开发与毕业设计答辩。

## 二、前期准备：安装 Chocolatey 包管理器

（Redis 通过 Chocolatey 下载安装，需先配置该工具）



1.  **以管理员身份打开 PowerShell**（关键：必须管理员身份，否则权限不足）。

方式一：按下 `Win + R`，输入 `powershell`，按住 `Ctrl + Shift + Enter`

方式二(建议用这个)：按下win, 输入终端，点击以管理员身份运行。

1. **执行 Chocolatey 安装命令**

   复制以下命令粘贴到 PowerShell，按回车（等待 1-2 分钟，依赖网络速度）：



```
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
```



1.  **验证 Chocolatey 安装成功**

*   关闭当前 PowerShell，重新以管理员身份打开；

*   执行 `choco -v`，若输出 `2.5.1` 及以上版本号，说明安装成功。

## 三、Redis 下载与安装（通过 Chocolatey 一键完成）



1.  **管理员 PowerShell 中执行安装命令**

    复制以下命令，自动下载并安装 Redis 8.2.1：



```
choco install redis -y  # -y 自动确认所有安装选项，无需手动交互
```



1.  **验证 Redis 安装路径**

    安装完成后，Redis 默认路径为：

    `C:\ProgramData\chocolatey\lib\redis\tools`

*   打开「此电脑」，进入上述路径，确认存在 `redis-server.exe`（启动程序）和 `redis-cli.exe`（客户端工具），即为安装成功。

## 四、Redis 启用操作（核心步骤，已验证 100% 成功）

采用 “临时启动模式”，避开服务注册 bug，直接启动 Redis 进程：



1.  **切换到 Redis 安装目录**

    管理员 PowerShell 中执行命令，进入 `tools` 目录（路径与安装路径一致）：



```
cd C:\ProgramData\chocolatey\lib\redis\tools
```



1.  **启动 Redis 进程**

    执行以下命令，启动 Redis 服务（关键：不要关闭弹出的黑窗口）：



```
./redis-server.exe
```



1.  **确认启动成功**



*   弹出黑色控制台窗口，显示 `Ready to accept connections tcp`（如下图），说明 Redis 已在 `localhost:6379` 端口监听；

*   最小化黑窗口（不要关闭！关闭窗口即停止 Redis）。

1.  **验证 Redis 可连接**

    新打开一个 **普通 PowerShell**（无需管理员），执行客户端命令：



```
redis-cli ping
```



*   若返回 `PONG`，说明 Redis 启用成功，可正常连接（Spring Boot 项目配置 `spring.redis.host=localhost` 即可直接使用）。

## 五、Redis 关闭操作（两种方式任选）

### 方式一：简单关闭（适合日常开发）

直接关闭 Redis 启动时弹出的 **黑色控制台窗口**，Redis 进程会自动停止。

### 方式二：规范关闭（适合避免数据残留）



1.  管理员身份打开一个 PowerShell；

2.  执行客户端关闭命令，优雅停止 Redis 服务：



```
redis-cli shutdown
```



1.  确认关闭：查看 Redis 黑窗口，显示 `Server is now ready to exit`，即为关闭成功。

## 六、常见问题与解决方案

### 问题 1：执行 `choco install redis` 提示 “权限拒绝”



*   原因：未用管理员身份打开 PowerShell；

*   解决：关闭当前窗口，重新以 `Ctrl + Shift + Enter` 启动管理员 PowerShell。

### 问题 2：启动 Redis 时提示 “端口 6379 被占用”



*   原因：之前启动的 Redis 进程未完全关闭；

*   解决：

1.  打开「任务管理器」→「详细信息」；

2.  搜索 `redis-server.exe`，右键 “结束任务”；

3.  重新执行步骤四的 “启动 Redis 进程”。

### 问题 3：执行 `redis-cli ping` 提示 “无法连接到 127.0.0.1:6379”



*   原因：Redis 进程未启动，或黑窗口已被关闭；

*   解决：重新执行步骤四的 “启动 Redis 进程”，确保黑窗口处于打开状态。

### 问题 4：启动时提示 “can't open config file”（路径错误）



*   原因：Redis 8.2.1 路径解析 bug，无需处理；

*   解决：按步骤四直接执行 `./redis-server.exe`（不指定配置文件），Redis 会自动加载默认配置，不影响使用。



## 七、下载(可选)

```bash
https://download.redis.io/releases/redis-8.2.1.tar.gz
```
