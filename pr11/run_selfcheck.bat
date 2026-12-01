@echo off
setlocal
pushd "%~dp0" || exit /b 1
chcp 65001 >nul
if not exist "out" mkdir "out"
javac --release 17 -encoding UTF-8 -d out src\ru\edu\pr08\*.java
if errorlevel 1 (
    popd
    exit /b 1
)
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out ru.edu.pr08.SelfCheck %*
set "PR11_EXIT=%errorlevel%"
popd
exit /b %PR11_EXIT%
