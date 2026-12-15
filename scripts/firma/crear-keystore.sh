#!/bin/bash
# Crea el keystore (almacén de claves) con un par de claves y un certificado autofirmado.
# El keystore se guarda FUERA del repositorio, en ~/.gymfit/, para no subirlo nunca a Git.
# keytool te pedirá la contraseña del keystore: se escribe a mano, no se guarda en ningún fichero.

KEYSTORE="$HOME/.gymfit/gymfit.jks"
ALIAS="gymfit"

mkdir -p "$HOME/.gymfit"

keytool -genkeypair \
  -alias "$ALIAS" \
  -keyalg DSA -keysize 2048 \
  -validity 365 \
  -keystore "$KEYSTORE" \
  -dname "CN=Francisco Javier Saravia Ogazon, OU=DAM, O=GymFit, L=Sevilla, C=ES"

echo
echo "Keystore creado en: $KEYSTORE (alias: $ALIAS)"
