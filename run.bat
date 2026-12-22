@echo off
setlocal

REM --- Use portable JDK 21 ONLY (do NOT touch system JAVA_HOME/PATH) ---
set "JDK21=C:\Users\MOMA\jdk21\jdk-21.0.13.1+2"
set "JAVA=%JDK21%\bin\java.exe"
set "JAVAC=%JDK21%\bin\javac.exe"
set "JAR_OJDBC=%~dp0lib\ojdbc11.jar"
set "SRC=%~dp0src\Main.java"
set "OUT=%~dp0out"

if not exist "%JAVA%" (
  echo [ERREUR] JDK 21 portable introuvable: %JAVA%
  echo Verifiez le dossier C:\Users\MOMA\jdk21
  pause
  exit /b 1
)

if not exist "%JAR_OJDBC%" (
  echo [ERREUR] Driver Oracle introuvable: %JAR_OJDBC%
  pause
  exit /b 1
)

if not exist "%OUT%" mkdir "%OUT%"

echo ============================================
echo  Gestion des Etudiants - Oracle
echo  Compilation avec JDK 21 portable...
echo ============================================
"%JAVAC%" -encoding UTF-8 -d "%OUT%" "%SRC%"
if errorlevel 1 (
  echo.
  echo [ERREUR] La compilation a echoue.
  pause
  exit /b 1
)

echo.
echo Compilation OK. Lancement de l'application...
echo (Fermez cette fenetre pour arreter le programme)
echo.
"%JAVA%" -cp "%OUT%;%JAR_OJDBC%" Main

if errorlevel 1 (
  echo.
  echo [ERREUR] L'application s'est arretee avec une erreur.
  pause
)
