# KDSP on GSYVideoPlayer

[English](README.md) | 中文

把私有流媒体协议（`kdsp://`——TCP + 自定义帧头 + 裸 H.264）加进
[GSYVideoPlayer](https://github.com/CarGuo/GSYVideoPlayer)：
移植到它所用 ijkplayer 分叉的 FFmpeg 里。

这是同一协议的第三个实现，另外两个是
[ijkplayer/FFmpeg](https://github.com/kpld/private-protocol-player-demo)
和 [AndroidX Media3](https://github.com/kpld/kdsp-media3-demo)：
一个协议，三套播放器栈。

## 仓库内容

- `ffmpeg-patch/libavformat/kdsp.c` / `kdsp.h`——协议实现为 FFmpeg
  `URLProtocol`，从 FFmpeg 3.4 版移植到 5.1（唯一功能性改动：
  `ffurl_open` → `ffurl_open_whitelist`）。
- `patches/README.md`——上游源码树里的确切补丁点。
- `app/kdspdemo/`——最小 GSY demo 模块，强制使用 ijk 播放器管理器，
  播放 `kdsp://` URL。
- `server/kdsp_server.py`——测试流服务器（含弱网模拟）。

上游 GSY/ijkplayer 源码树不在本仓库内；按下面的基线打补丁即可。

## 基线版本

| 组件 | 版本 |
|---|---|
| GSYVideoPlayer | v14.1.0 |
| ijkplayer 分叉 | CarGuo/ijkplayer `ffmpeg-5.0` |
| FFmpeg | n5.1.10 |
| NDK | r22b |

## 验证

完整构建（FFmpeg + ijkplayer arm64、本地 ijk Java AAR、demo APK）
并真机验证：一加 Ace 2 Pro 播放测试服务器的
`kdsp://<局域网主机>:19350`，持续直播播放正常（测试图案渲染、
流时间戳推进），协议打开、H.264 解封装、解码、渲染全链路经
GSY 栈跑通。

## 试用

1. 按 `patches/README.md` 给基线源码树打补丁并构建。
2. 在局域网机器上运行 `python3 server/kdsp_server.py`。
3. 安装 demo APK，输入 `kdsp://<那台机器>:19350`，播放。

## 为什么做这个

工业设备常用私有 TCP/UDP 协议推裸 H.264，标准播放器打不开。
与其改设备端，不如教播放器认识这个协议。思路记录：
https://kpld.github.io/2026/12/18/adding-a-private-protocol-to-ijkplayer/
