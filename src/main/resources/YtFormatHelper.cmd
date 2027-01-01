@echo off
@rem author      Terry Ebdon
@rem date        December 2026
@rem copyright   Terry Ebdon, 2026
@rem
@rem Find required YouTube audio and video formats for given YouTube urls.

setlocal
set ytdlp="yt-dlp.exe"
if not exist "%~dp0bin"\%ytdlp% (
  echo ERROR: yt-dlp installer is not yet implemented
  goto :EOF
)
echo Checking available formats...
set bat="%~dp0\bin\YtFormatHelper.bat"
call "%~dp0bin\%ytdlp%" -F -q %* | %bat%
