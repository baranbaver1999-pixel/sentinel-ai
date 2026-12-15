@echo off
REM SentinelAI demo baslatici: backend + simulator'u iki ayri pencerede acar.
REM Bu dosyayi ai_model\backend klasorune koy ve cift tikla.
cd /d "%~dp0"

echo Backend baslatiliyor...
start "SentinelAI Backend" cmd /k python -m uvicorn main:app --host 0.0.0.0 --port 8000

echo Backend'in acilmasi icin 6 saniye bekleniyor...
timeout /t 6 /nobreak >nul

echo Simulator baslatiliyor...
start "SentinelAI Simulator" cmd /k python simulator.py --data ..\ml-model\MachineLearningCVE

echo.
echo Iki pencere acildi. Durdurmak icin her pencerede Ctrl+C bas ya da pencereyi kapat.
timeout /t 5 >nul
