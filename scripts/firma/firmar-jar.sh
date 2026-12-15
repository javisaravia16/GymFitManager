#!/bin/bash
# Firma el JAR con jarsigner y comprueba la firma.
# Antes hay que generar el JAR (mvn clean package) y crear el keystore (crear-keystore.sh).
# jarsigner te pedirá la contraseña: no se escribe en el script.

KEYSTORE="$HOME/.gymfit/gymfit.jks"
ALIAS="gymfit"
JAR_ENTRADA="target/gymfit-manager-1.0.jar"
JAR_FIRMADO="dist/jar-firmado/gymfit-manager-1.0-signed.jar"

mkdir -p "$(dirname "$JAR_FIRMADO")"

jarsigner \
  -keystore "$KEYSTORE" \
  -signedjar "$JAR_FIRMADO" \
  "$JAR_ENTRADA" \
  "$ALIAS"

echo
echo "Comprobando la firma..."
jarsigner -verify -verbose -certs "$JAR_FIRMADO" | tail -n 15

echo
echo "Ficheros de firma dentro del JAR (META-INF):"
unzip -l "$JAR_FIRMADO" | grep -E "META-INF/.*\.(SF|DSA)"
