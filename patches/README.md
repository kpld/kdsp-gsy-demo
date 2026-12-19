# Patch points in the upstream trees

Baseline: GSYVideoPlayer v14.1.0, CarGuo/ijkplayer branch `ffmpeg-5.0`
(FFmpeg n5.1.10), NDK r22b.

1. Copy `ffmpeg-patch/libavformat/kdsp.c` and `kdsp.h` into
   `extra/ffmpeg5/libavformat/` of the ijkplayer tree.
2. `extra/ffmpeg5/libavformat/protocols.c`: add
   `extern const URLProtocol ff_kdsp_protocol;`
3. `extra/ffmpeg5/libavformat/Makefile`: add
   `OBJS-$(CONFIG_KDSP_PROTOCOL) += kdsp.o`
4. `config/module-lite-more.sh`: append
   `--enable-protocol=kdsp --enable-demuxer=h264`
   (the raw H.264 demuxer is not in the stock profile; without it
   probing the kdsp stream fails).
5. `IjkMediaPlayer.java`: add `kdsp` to the default
   `protocol_whitelist`.
6. Build FFmpeg + ijkplayer (`init-android-ffmpeg5.sh`,
   `compile-ffmpeg5.sh arm64`, `compile-ijk.sh arm64`), build the
   ijk Java AAR locally (the whitelist patch must be in the Java
   layer), and point GSY's `gsyVideoPlayer-ex_so` jniLibs at the
   locally built `.so` set.
7. Add the `app/kdspdemo` module to the GSY build; it forces
   `IjkPlayerManager` and plays `kdsp://<host>:19350`.
