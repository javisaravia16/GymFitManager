# GymFit Manager · Distribución e instalación

**Alumno:** Francisco Javier Saravia Ogazón
**Ciclo:** Desarrollo de Aplicaciones Multiplataforma (DAM) · MEDAC

Tarea de distribución de **GymFit Manager**, la aplicación de alta de socios que rediseñé en las tareas 6 y 7 (interfaz en Scene Builder dentro de IntelliJ). La idea es que cualquier recepcionista pueda instalarla y desinstalarla sin saber nada de Java.

## Descarga

| Qué | Enlace |
|-----|--------|
| Instalador para Windows (`GymFitManager-1.0-setup.exe`) | **⚠ PENDIENTE: pegar aquí el enlace de GitHub Releases** |
| Paquete Linux (`gymfit-manager_1.0_all.deb`) | **⚠ PENDIENTE: pegar aquí el enlace de GitHub Releases** |
| JAR firmado | [`dist/jar-firmado/gymfit-manager-1.0-signed.jar`](dist/jar-firmado/) |

> ⚠ **PENDIENTE (borrar este bloque al terminar):** el JAR firmado, las capturas, el enlace de descarga y la prueba en el equipo limpio hay que hacerlos en Windows. Marco lo que ya está hecho:
>
> - [x] Proyecto, `Launcher` y `pom.xml` con `maven-shade-plugin`
> - [x] Scripts de firma con `jarsigner`
> - [x] Configuración de Launch4j y script de Inno Setup
> - [x] Script del paquete DEB y alternativa con `checkinstall`
> - [ ] Generar el JAR (`mvn clean package`) y firmarlo
> - [ ] Generar el `.exe` con Launch4j
> - [ ] Compilar el instalador con Inno Setup
> - [ ] Subir el instalador a GitHub Releases y pegar el enlace arriba
> - [ ] Instalarlo en un equipo limpio o máquina virtual y hacer las capturas

## 1. JAR ejecutable

El JAR lleva dentro nuestras clases, los ficheros FXML y CSS y las librerías de JavaFX, y en el manifiesto indica la clase con el método `main`: `com.gymfit.manager.Launcher`.

Uso una clase `Launcher` aparte que no hereda de `Application`. Si la clase principal del JAR hereda de `Application`, Java se queja de que faltan los componentes de JavaFX, porque en un JAR normal JavaFX no está como módulo.

Se genera con Maven (en IntelliJ: pestaña *Maven* → *Lifecycle* → *clean* y *package*) o por terminal:

```
mvn clean package
```

El resultado queda en `target/gymfit-manager-1.0.jar` y se prueba con:

```
java -jar target/gymfit-manager-1.0.jar
```

Las librerías nativas de JavaFX dependen del sistema operativo. Por eso el JAR para el `.exe` se compila en Windows y el del `.deb` en Linux.

## 2. Firma digital con jarsigner

Se firma con un keystore propio (`gymfit.jks`) y el alias `gymfit`. Los scripts están en `scripts/firma/` (`.bat` para Windows y `.sh` para Linux):

| Paso | Windows | Linux |
|------|---------|-------|
| Crear el keystore | `scripts\firma\crear-keystore.bat` | `scripts/firma/crear-keystore.sh` |
| Firmar y comprobar el JAR | `scripts\firma\firmar-jar.bat` | `scripts/firma/firmar-jar.sh` |

Los comandos de dentro son:

```
keytool -genkeypair -alias gymfit -keyalg DSA -keysize 2048 -validity 365 -keystore gymfit.jks
jarsigner -keystore gymfit.jks -signedjar gymfit-manager-1.0-signed.jar gymfit-manager-1.0.jar gymfit
jarsigner -verify -verbose -certs gymfit-manager-1.0-signed.jar
```

**Contraseñas y keystore:** las contraseñas las escribo a mano cuando `keytool` y `jarsigner` las piden, así que no aparecen en ningún fichero. El keystore se guarda fuera del repositorio (en la carpeta `.gymfit` de mi usuario) y el `.gitignore` bloquea `*.jks`, `*.keystore`, `*.p12` y `*.pfx`.

### Qué es cada cosa

- **Keystore:** es un fichero (aquí `gymfit.jks`) que guarda las claves privadas y los certificados, protegido con una contraseña. Es como una caja fuerte: la clave privada con la que firmo no sale de ahí.
- **Alias:** es el nombre que le doy a cada entrada del keystore (aquí `gymfit`). Un mismo keystore puede tener varias claves, y con el alias le digo a `jarsigner` cuál usar.
- **Fichero `.SF` (Signature File):** va dentro del JAR en `META-INF/` y se llama como el alias (`GYMFIT.SF`). Contiene un resumen (hash) de cada fichero del JAR, tomado del `MANIFEST.MF`. Si alguien cambia un fichero del JAR, su resumen ya no coincide.
- **Fichero `.DSA`:** está también en `META-INF/` (`GYMFIT.DSA`). Es el bloque de firma: lleva la firma digital del fichero `.SF`, hecha con mi clave privada, y el certificado con mi clave pública para poder comprobarla. Se llama `.DSA` porque la clave es de tipo DSA; con una clave RSA se llamaría `.RSA`.

Al verificar el JAR, Java comprueba que la firma del `.DSA` corresponde al `.SF` y que los resúmenes del `.SF` corresponden a los ficheros. Mi certificado es autofirmado, así que `jarsigner` avisa de que no hay una entidad de confianza que lo avale, lo cual es normal en un trabajo de clase.

## 3. Ejecutable `.exe` con Launch4j

1. Abrir Launch4j y rellenar la pestaña **Basic**:
   - **Output file:** `dist\launch4j\GymFitManager.exe` (la carpeta de salida)
   - **Jar:** `dist\jar-firmado\gymfit-manager-1.0-signed.jar`
   - **Icon:** `assets\gymfit.ico`
   - **Wrapper manifest** y **Change dir:** se dejan como vienen.
2. En **Header**, marcar **GUI** (así no se abre una ventana negra de consola).
3. En **JRE**, poner **Min JRE version: 21**. Es la versión de Java con la que compilo.
4. Pulsar el engranaje **Build wrapper**.

En `installer/launch4j/gymfit-launch4j.xml` está la misma configuración para abrirla directamente con *File → Open*.

## 4. Asistente de instalación con Inno Setup

El script es `installer/inno/gymfit.iss`. Se abre con Inno Setup Compiler y se compila con *Build → Compile* (Ctrl+F9; ojo, F9 compila y además ejecuta el instalador). El instalador sale en `dist\instalador\GymFitManager-1.0-setup.exe`.

Qué hace el script:

- **Copia** el `GymFitManager.exe`, el JAR firmado y la licencia. Las librerías de JavaFX van dentro del JAR, por eso no hay una carpeta `lib` aparte.
- **Instala** por defecto en `Program Files\GymFit Manager`.
- **Datos de la aplicación:** nombre, versión, editor e icono.
- **El asistente** deja elegir la ruta de instalación (`DisableDirPage=no`), muestra la licencia (`LICENCIA.txt`) y enseña la barra de progreso mientras instala.
- Crea el acceso en el menú Inicio, uno opcional en el escritorio y la entrada para **desinstalar** desde *Configuración → Aplicaciones*.
- El asistente está en español.

## 5. Paquete Linux (DEB)

Como tengo Linux, genero el `.deb` con `dpkg-deb` (script `installer/deb/crear-deb.sh`):

```
./installer/deb/crear-deb.sh
```

También dejo la alternativa con **checkinstall**, que ejecuta `installer/deb/instalar.sh`, vigila los ficheros que se copian y construye el paquete con ellos:

```
sudo checkinstall --pkgname=gymfit-manager --pkgversion=1.0 --pkgarch=all --requires="openjdk-21-jre" --nodoc --default ./installer/deb/instalar.sh
```

La aplicación se instala en `/opt/gymfit-manager`, con el comando `gymfit-manager` y una entrada en el menú de aplicaciones.

### Comandos

| Acción | Comando | Qué hace |
|--------|---------|----------|
| Instalar | `sudo dpkg -i gymfit-manager_1.0_all.deb` | Instala el paquete en el sistema. |
| Desinstalar | `sudo apt-get remove gymfit-manager` | Quita el programa pero deja los ficheros de configuración. |
| Limpiar | `sudo apt-get clean` | Borra de la caché (`/var/cache/apt/archives`) los paquetes `.deb` descargados. No desinstala nada. |
| Purgar | `sudo apt-get purge gymfit-manager` | Desinstala el programa y borra también sus ficheros de configuración. |

## 6. Distribución y prueba

El instalador se publica en **GitHub Releases** (*Releases → Draft a new release*, etiqueta `v1.0`, adjuntando `GymFitManager-1.0-setup.exe` y el `.deb`), y el enlace está arriba, en *Descarga*.

Pruebas en un equipo limpio (máquina virtual):

| Captura | Qué se ve |
|---------|-----------|
| `capturas/01-licencia.png` | Asistente: página de la licencia |
| `capturas/02-ruta.png` | Asistente: elección de la ruta de instalación |
| `capturas/03-progreso.png` | Asistente: barra de progreso |
| `capturas/04-arranca.png` | La aplicación arrancando tras instalar |
| `capturas/05-desinstalar.png` | Desinstalación desde *Configuración → Aplicaciones* |

**1. Licencia**

![Página de la licencia](capturas/01-licencia.png)

**2. Ruta de instalación (`C:\Program Files\GymFit Manager`)**

![Elección de la ruta](capturas/02-ruta.png)

**3. Progreso de la instalación**

![Barra de progreso](capturas/03-progreso.png)

**4. La aplicación arrancando tras instalar**

![GymFit Manager en marcha](capturas/04-arranca.png)

**5. Desinstalación desde Configuración → Aplicaciones**

![Desinstalar GymFit Manager](capturas/05-desinstalar.png)

## Estructura del repositorio

```
GymFitManager/
├── pom.xml                       Maven: dependencias de JavaFX y JAR ejecutable
├── src/                          Código y FXML de la aplicación
├── assets/                       Icono (.ico y .png)
├── LICENCIA.txt                  Licencia que muestra el instalador
├── scripts/firma/                Crear keystore y firmar el JAR
├── installer/launch4j/           Configuración de Launch4j
├── installer/inno/               Script de Inno Setup
├── installer/deb/                Paquete DEB (dpkg-deb y checkinstall)
└── dist/jar-firmado/             JAR firmado
```
