@if "%DEBUG%"=="" @echo off
@rem Gradle startup script for Windows
@rem Set local scope for the variables
setlocal

set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar
set JAVACMD=java

%JAVACMD% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
