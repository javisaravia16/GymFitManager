; Script de Inno Setup para GymFit Manager
; Se abre con Inno Setup Compiler y se compila con Build > Compile (Ctrl+F9; F9 tambien ejecuta el instalador).
; Las rutas son relativas a la carpeta de este fichero (installer\inno).
; Antes hay que tener hechos: el JAR firmado y el .exe de Launch4j.

#define MyAppName "GymFit Manager"
#define MyAppVersion "1.0"
#define MyAppPublisher "GymFit"
#define MyAppExeName "GymFitManager.exe"
#define MyAppJar "gymfit-manager-1.0-signed.jar"

[Setup]
; GUID que identifica la aplicacion (no repetir en otros instaladores)
AppId={{936A9C7D-5B16-40E8-BC1B-490E1883CE91}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
; Instalar en Program Files (64 bits si el equipo lo es)
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
; Que el asistente SIEMPRE deje elegir la ruta de instalacion
DisableDirPage=no
DisableProgramGroupPage=yes
; Pagina con la licencia
LicenseFile=..\..\LICENCIA.txt
; Instalador resultante
OutputDir=..\..\dist\instalador
OutputBaseFilename=GymFitManager-{#MyAppVersion}-setup
SetupIconFile=..\..\assets\gymfit.ico
UninstallDisplayIcon={app}\{#MyAppExeName}
UninstallDisplayName={#MyAppName}
Compression=lzma
SolidCompression=yes
WizardStyle=modern
; Program Files necesita permisos de administrador
PrivilegesRequired=admin
ArchitecturesInstallIn64BitMode=x64
; La pagina de progreso ("Instalando...") la muestra Inno Setup automaticamente

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
; El ejecutable de Launch4j, el JAR firmado (con las librerias de JavaFX dentro) y la licencia
Source: "..\..\dist\launch4j\{#MyAppExeName}"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\..\dist\jar-firmado\{#MyAppJar}"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\..\LICENCIA.txt"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"
Name: "{group}\Desinstalar {#MyAppName}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "{cm:LaunchProgram,{#StringChange(MyAppName, '&', '&&')}}"; Flags: nowait postinstall skipifsilent
