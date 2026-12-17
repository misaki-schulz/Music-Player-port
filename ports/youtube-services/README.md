# YouTube services

[youtube-services.gradle](../youtube-services.gradle) overrides the default cipher versions in youtube-source-services 1.0.4 to fix YouTube player parsing. [services.properties](services.properties) pins these revisions together.

- [yt-cipher 91d55a24](https://github.com/kikkia/yt-cipher/commit/91d55a24fafd83fa85f72dfe6914626b05f799f6)
- [EJS c47fb1b5](https://github.com/yt-dlp/ejs/commit/c47fb1b54215afa4f6a3d557ad65bb724022f6ba),
  matching that cipher revision's Dockerfile.

The service manager starts services in the background. Until they are ready,
or for 30 seconds after a local cipher HTTP failure, it uses the external
cipher with a separate HTTP session. Explicit JVM cipher settings continue to
select the configured service. The fallback is still subject to external
service availability.
