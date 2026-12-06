@echo off
rem ============================================================
rem  BiblioTec - Respaldo de la base de datos (RNF-06)
rem  Genera un archivo .sql con mysqldump y borra los respaldos
rem  de mas de 7 dias. Pensado para ejecutarse una vez al dia
rem  (ver scripts\LEEME-respaldo.md).
rem
rem  Antes de usarlo:
rem   1. Copie scripts\respaldo.cnf.ejemplo como scripts\respaldo.cnf
rem      y escriba ahi su usuario y contrasena de MySQL.
rem   2. Si MySQL esta en otra carpeta, cambie MYSQLDUMP.
rem ============================================================
setlocal

set "MYSQLDUMP=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe"
set "BASE=bd_bibliotec"
set "DIAS_A_CONSERVAR=7"

rem Carpetas relativas a la ubicacion de este script
set "RAIZ=%~dp0.."
set "CONFIG=%~dp0respaldo.cnf"
set "DESTINO=%RAIZ%\respaldos"

if not exist "%MYSQLDUMP%" (
  echo [ERROR] No se encontro mysqldump en: %MYSQLDUMP%
  exit /b 1
)
if not exist "%CONFIG%" (
  echo [ERROR] Falta %CONFIG%. Copie respaldo.cnf.ejemplo como respaldo.cnf y complete sus datos.
  exit /b 1
)
if not exist "%DESTINO%" mkdir "%DESTINO%"

rem Fecha y hora con formato AAAA-MM-DD_HHMM, sin depender del idioma de Windows
for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyy-MM-dd_HHmm"') do set "SELLO=%%i"
set "ARCHIVO=%DESTINO%\%BASE%_%SELLO%.sql"

"%MYSQLDUMP%" --defaults-extra-file="%CONFIG%" --single-transaction --routines --triggers --default-character-set=utf8mb4 --result-file="%ARCHIVO%" %BASE%
if errorlevel 1 (
  echo [ERROR] El respaldo fallo. Revise usuario, contrasena y que MySQL este encendido.
  if exist "%ARCHIVO%" del "%ARCHIVO%"
  exit /b 1
)

echo [OK] Respaldo creado: %ARCHIVO%

rem Borra los respaldos con mas de %DIAS_A_CONSERVAR% dias
forfiles /P "%DESTINO%" /M "%BASE%_*.sql" /D -%DIAS_A_CONSERVAR% /C "cmd /c del @path" >nul 2>&1

endlocal
exit /b 0
