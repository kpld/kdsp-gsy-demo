# KDSP on GSYVideoPlayer

English | [中文](README.zh-CN.md)

A private streaming protocol (`kdsp://` — TCP + custom frame header +
raw H.264) added to [GSYVideoPlayer](https://github.com/CarGuo/GSYVideoPlayer)
by porting it into the FFmpeg inside GSY's ijkplayer fork.

This is the third implementation of the same protocol, alongside
[ijkplayer/FFmpeg](https://github.com/kpld/private-protocol-player-demo)
and [AndroidX Media3](https://github.com/kpld/kdsp-media3-demo):
one protocol, three player stacks.

## What is here

- `ffmpeg-patch/libavformat/kdsp.c` / `kdsp.h` — the protocol as an
  FFmpeg `URLProtocol`, ported from the FFmpeg 3.4 version to 5.1
  (the only functional change: `ffurl_open` → `ffurl_open_whitelist`).
- `patches/README.md` — the exact patch points in the upstream trees.
- `app/kdspdemo/` — a minimal GSY demo module that forces the ijk
  player manager and plays a `kdsp://` URL.
- `server/kdsp_server.py` — the test-stream server (weak-network
  simulation included).

The upstream GSY/ijkplayer trees are not vendored; apply the patch
points to the baseline below.

## Baseline

| Component | Version |
|---|---|
| GSYVideoPlayer | v14.1.0 |
| ijkplayer fork | CarGuo/ijkplayer `ffmpeg-5.0` |
| FFmpeg | n5.1.10 |
| NDK | r22b |

## Verification

Built end to end (FFmpeg + ijkplayer arm64, local ijk Java AAR, demo
APK) and verified on a real device: a OnePlus Ace 2 Pro played
`kdsp://<lan-host>:19350` from the test server with sustained live
playback (test pattern rendering, stream timestamp advancing),
confirming protocol open, H.264 de-encapsulation, decode and render
through the GSY stack.

## Try it

1. Apply `patches/README.md` to the baseline trees and build.
2. Run `python3 server/kdsp_server.py` on a LAN machine.
3. Install the demo APK, enter `kdsp://<that machine>:19350`, play.

## Why

Industrial devices often stream raw H.264 over a private TCP/UDP
protocol that stock players cannot open. Instead of changing the
device side, teach the player the protocol. Notes on the approach:
https://kpld.github.io/2026/12/18/adding-a-private-protocol-to-ijkplayer/
