@echo off
echo ========================================================
echo  Starting NexusRigs PC Build Price Predictor ML API
echo ========================================================
cd /d "%~dp0"
python -m uvicorn api:app --host 0.0.0.0 --port 8000 --reload
pause
