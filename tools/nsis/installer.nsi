; Windows installer of the jpackage app-image (runtime inside). Built by scripts\package-win-dist.ps1:
;   makensis /DAPP_NAME=<slug> /DDISPLAY_NAME=<name people see> /DVERSION=<x.y.z> /DSRC_DIR=<app-image folder>
;            /DICON=<.ico> /DOUT_FILE=<installer.exe> installer.nsi
; APP_NAME names the exe and the uninstall registry key; DISPLAY_NAME names the folder, shortcut and Apps entry.
; Per-machine install to Program Files, Start menu shortcut, uninstaller and Add/Remove Programs entry.
; The stub is x86 (runs on Windows x64 and arm64); the payload decides the architecture.
Unicode true
ManifestDPIAware true
RequestExecutionLevel admin
SetCompressor /SOLID lzma
!include "MUI2.nsh"
!include "LogicLib.nsh"

!define UNINSTALL_ROOT "Software\Microsoft\Windows\CurrentVersion\Uninstall"
!define UNINSTALL_KEY "${UNINSTALL_ROOT}\${APP_NAME}"
; Uninstall key of the installs before the rename (7.0.x): removed first, so an upgrade never leaves two copies.
!define OLD_UNINSTALL_KEY "${UNINSTALL_ROOT}\BitByte"
!define MUI_ICON "${ICON}"
!define MUI_UNICON "${ICON}"

Name "${DISPLAY_NAME} ${VERSION}"
OutFile "${OUT_FILE}"
; Version resource of the installer exe (Properties > Details).
VIProductVersion "${VERSION}.0"
VIFileVersion "${VERSION}.0"
VIAddVersionKey "ProductName" "${DISPLAY_NAME}"
VIAddVersionKey "ProductVersion" "${VERSION}"
VIAddVersionKey "FileVersion" "${VERSION}"
VIAddVersionKey "FileDescription" "${DISPLAY_NAME} installer"
VIAddVersionKey "CompanyName" "Mauricio Menon"
VIAddVersionKey "LegalCopyright" "GPL-2.0-or-later"
InstallDir "$PROGRAMFILES64\${DISPLAY_NAME}"

!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "PortugueseBR"

Section "Install"
  SetRegView 64
  SetShellVarContext all
  ; Old install (other key, other folder): run its uninstaller silently and wait. "_?=" keeps it from copying
  ; itself to %TEMP% and returning early; it then cannot delete itself, so the two leftovers go here. The folder
  ; goes only when empty (same rule as the uninstaller below).
  ReadRegStr $R0 HKLM "${OLD_UNINSTALL_KEY}" "UninstallString"
  ReadRegStr $R1 HKLM "${OLD_UNINSTALL_KEY}" "InstallLocation"
  ${If} $R0 != ""
  ${AndIf} $R1 != ""
    DetailPrint "Removendo a instalacao anterior em $R1"
    ExecWait '$R0 /S _?=$R1'
    Delete "$R1\uninstall.exe"
    RMDir "$R1"
    DeleteRegKey HKLM "${OLD_UNINSTALL_KEY}"
  ${EndIf}
  ; Files of a previous version must not survive an upgrade in place.
  RMDir /r "$INSTDIR\app"
  RMDir /r "$INSTDIR\runtime"
  SetOutPath "$INSTDIR"
  File /r "${SRC_DIR}\*"
  WriteUninstaller "$INSTDIR\uninstall.exe"
  CreateShortcut "$SMPROGRAMS\${DISPLAY_NAME}.lnk" "$INSTDIR\${APP_NAME}.exe"
  WriteRegStr HKLM "${UNINSTALL_KEY}" "DisplayName" "${DISPLAY_NAME}"
  WriteRegStr HKLM "${UNINSTALL_KEY}" "DisplayVersion" "${VERSION}"
  WriteRegStr HKLM "${UNINSTALL_KEY}" "Publisher" "Mauricio Menon"
  WriteRegStr HKLM "${UNINSTALL_KEY}" "DisplayIcon" "$INSTDIR\${APP_NAME}.exe"
  WriteRegStr HKLM "${UNINSTALL_KEY}" "InstallLocation" "$INSTDIR"
  WriteRegStr HKLM "${UNINSTALL_KEY}" "UninstallString" '"$INSTDIR\uninstall.exe"'
  WriteRegDWORD HKLM "${UNINSTALL_KEY}" "NoModify" 1
  WriteRegDWORD HKLM "${UNINSTALL_KEY}" "NoRepair" 1
SectionEnd

Section "Uninstall"
  SetRegView 64
  SetShellVarContext all
  Delete "$SMPROGRAMS\${DISPLAY_NAME}.lnk"
  ; Only what the installer wrote (jpackage app-image = <app>.exe, app\, runtime\, plus the licenses): the folder
  ; itself goes only when empty, so a wrong folder picked at install time never loses other files.
  RMDir /r "$INSTDIR\app"
  RMDir /r "$INSTDIR\runtime"
  Delete "$INSTDIR\${APP_NAME}.exe"
  Delete "$INSTDIR\LICENSE"
  Delete "$INSTDIR\LICENSE-GPL-3.0"
  Delete "$INSTDIR\uninstall.exe"
  RMDir "$INSTDIR"
  DeleteRegKey HKLM "${UNINSTALL_KEY}"
SectionEnd
