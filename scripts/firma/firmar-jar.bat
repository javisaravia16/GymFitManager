@echo off
rem Firma el JAR con jarsigner y comprueba la firma.
rem Antes hay que generar el JAR (mvn clean package) y crear el keystore (crear-keystore.bat).
rem Ejecutar desde la carpeta raiz del proyecto: scripts\firma\firmar-jar.bat
rem jarsigner pedira la contrasena: no se escribe en el script.

set KEYSTORE=%USERPROFILE%\.gymfit\gymfit.jks
set ALIAS=gymfit
set JAR_ENTRADA=target\gymfit-manager-1.0.jar
set JAR_FIRMADO=dist\jar-firmado\gymfit-manager-1.0-signed.jar

if not exist "dist\jar-firmado" mkdir "dist\jar-firmado"

jarsigner ^
  -keystore "%KEYSTORE%" ^
  -signedjar "%JAR_FIRMADO%" ^
  "%JAR_ENTRADA%" ^
  %ALIAS%

echo.
echo Comprobando la firma...
jarsigner -verify -verbose -certs "%JAR_FIRMADO%"

pause
