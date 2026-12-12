@echo off
set BASE_DIR=%~dp0
java -Dmaven.multiModuleProjectDirectory="%BASE_DIR%" -cp "%BASE_DIR%.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
