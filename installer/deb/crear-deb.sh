#!/bin/bash
# Crea el paquete gymfit-manager_1.0_all.deb con dpkg-deb.
# Ejecutar desde la raíz del proyecto, después de generar y firmar el JAR:
#   ./installer/deb/crear-deb.sh
#
# El JAR se compila en Linux con JavaFX para Linux (mvn clean package en la propia máquina Linux).

set -e

VERSION="1.0"
PAQUETE="gymfit-manager"
JAR="${1:-dist/jar-firmado/gymfit-manager-1.0-signed.jar}"
ICONO="assets/gymfit.png"
SALIDA="dist/instalador"
RAIZ="$(mktemp -d)/${PAQUETE}_${VERSION}_all"

if [ ! -f "$JAR" ]; then
  echo "No encuentro el JAR: $JAR"
  echo "Genera el JAR (mvn clean package) y fírmalo antes de crear el DEB."
  exit 1
fi

# Estructura de carpetas que se copiará al sistema
mkdir -p "$RAIZ/DEBIAN" \
         "$RAIZ/opt/$PAQUETE" \
         "$RAIZ/usr/bin" \
         "$RAIZ/usr/share/applications" \
         "$RAIZ/usr/share/icons/hicolor/256x256/apps"

cp "$JAR" "$RAIZ/opt/$PAQUETE/gymfit-manager.jar"
cp LICENCIA.txt "$RAIZ/opt/$PAQUETE/"
cp "$ICONO" "$RAIZ/usr/share/icons/hicolor/256x256/apps/gymfit-manager.png"

# Comando para lanzar la aplicación desde el terminal: gymfit-manager
cat > "$RAIZ/usr/bin/gymfit-manager" <<'EOF'
#!/bin/sh
exec java -jar /opt/gymfit-manager/gymfit-manager.jar "$@"
EOF
chmod 755 "$RAIZ/usr/bin/gymfit-manager"

# Entrada en el menú de aplicaciones
cat > "$RAIZ/usr/share/applications/gymfit-manager.desktop" <<'EOF'
[Desktop Entry]
Name=GymFit Manager
Comment=Alta de socios de GymFit
Exec=gymfit-manager
Icon=gymfit-manager
Terminal=false
Type=Application
Categories=Office;
EOF

# Datos del paquete
cat > "$RAIZ/DEBIAN/control" <<EOF
Package: $PAQUETE
Version: $VERSION
Section: misc
Priority: optional
Architecture: all
Depends: openjdk-21-jre, libgtk-3-0
Maintainer: Francisco Javier Saravia Ogazón <javisaravia05@gmail.com>
Description: GymFit Manager - alta de socios
 Aplicación de escritorio para dar de alta a los socios de la cadena
 de gimnasios GymFit desde recepción.
EOF

mkdir -p "$SALIDA"
dpkg-deb --root-owner-group --build "$RAIZ" "$SALIDA/${PAQUETE}_${VERSION}_all.deb"

echo
echo "Paquete creado: $SALIDA/${PAQUETE}_${VERSION}_all.deb"
dpkg-deb --info "$SALIDA/${PAQUETE}_${VERSION}_all.deb"
