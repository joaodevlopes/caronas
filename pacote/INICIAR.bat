@echo off
title Plataforma de Caronas
cd /d "%~dp0"
if not exist "java\bin\java.exe" (
  echo Nao achei a pasta java. Descompacte o .zip inteiro antes de abrir este arquivo.
  pause
  exit /b 1
)
echo Subindo a Plataforma de Caronas...
echo O navegador abre sozinho no Swagger quando o sistema estiver pronto.
echo Para desligar, feche esta janela.
echo.
start "" /min powershell -NoProfile -WindowStyle Hidden -Command "for($i=0;$i -lt 120;$i++){try{$null=Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 http://localhost:7070/saude; Start-Process 'http://localhost:7070/swagger-ui.html'; break}catch{Start-Sleep -Seconds 1}}"
"java\bin\java.exe" -jar caronas.jar --server.address=127.0.0.1
echo.
echo O sistema foi desligado.
pause
