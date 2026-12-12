#!/bin/sh
# Maven Wrapper - 无需本地安装 Maven，首次运行会自动下载发行版
BASE_DIR=$(cd "$(dirname "$0")" && pwd)
exec java -Dmaven.multiModuleProjectDirectory="$BASE_DIR" -cp "$BASE_DIR/.mvn/wrapper/maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain "$@"
