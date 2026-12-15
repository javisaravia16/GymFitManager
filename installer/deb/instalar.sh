#!/bin/bash
# Script de instalación para usar con checkinstall (alternativa a crear-deb.sh).
# checkinstall ejecuta este script, vigila qué ficheros se copian al sistema
# y con ellos construye el .deb:
#
#   sudo checkinstall --pkgname=gymfit-manager --pkgversion=1.0 --pkgarch=all \
#        --pkgrelease=1 --maintainer="Francisco Javier Saravia Ogazón <javisaravia05@gmail.com>" \
#        --requires="openjdk-21-jre" --nodoc --default ./installer/deb/instalar.sh
#
# Ejecutar desde la raíz del proyecto.

set -e

JAR="${1:-dist/jar-firmado/gymfit-manager-1.0-signed.jar}"

install -d /opt/gymfit-manager
install -m 644 "$JAR" /opt/gymfit-manager/gymfit-manager.jar
install -m 644 LICENCIA.txt /opt/gymfit-manager/LICENCIA.txt
install -D -m 644 assets/gymfit.png /usr/share/icons/hicolor/256x256/apps/gymfit-manager.png

cat > /usr/bin/gymfit-manager <<'EOF'
#!/bin/sh
exec java -jar /opt/gymfit-manager/gymfit-manager.jar "$@"
EOF
chmod 755 /usr/bin/gymfit-manager

cat > /usr/share/applications/gymfit-manager.desktop <<'EOF'
[Desktop Entry]
Name=GymFit Manager
Comment=Alta de socios de GymFit
Exec=gymfit-manager
Icon=gymfit-manager
Terminal=false
Type=Application
Categories=Office;
EOF
