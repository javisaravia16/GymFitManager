@echo off
rem Crea el keystore (almacen de claves) con un par de claves y un certificado autofirmado.
rem El keystore se guarda FUERA del repositorio (en %USERPROFILE%\.gymfit) para no subirlo nunca a Git.
rem keytool pedira la contrasena del keystore: se escribe a mano, no se guarda en ningun fichero.
rem Hace falta tener la carpeta bin del JDK en el PATH (keytool y jarsigner).

set KEYSTORE=%USERPROFILE%\.gymfit\gymfit.jks
set ALIAS=gymfit

if not exist "%USERPROFILE%\.gymfit" mkdir "%USERPROFILE%\.gymfit"

keytool -genkeypair ^
  -alias %ALIAS% ^
  -keyalg DSA -keysize 2048 ^
  -validity 365 ^
  -keystore "%KEYSTORE%" ^
  -dname "CN=Francisco Javier Saravia Ogazon, OU=DAM, O=GymFit, L=Sevilla, C=ES"

echo.
echo Keystore creado en: %KEYSTORE% (alias: %ALIAS%)
pause
