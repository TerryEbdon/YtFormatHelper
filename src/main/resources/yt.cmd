@echo off
setlocal
echo Checking available formats...
call %~dp0\bin\yt-dlp -F -q %* | groovy yt.groovy
