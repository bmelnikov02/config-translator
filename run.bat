@echo off
rem Build (with tests) and run the translator.
rem Example: run.bat -i examples\game.txt -o game.toml
call mvn -q package
if errorlevel 1 exit /b 1
java -jar target\config-translator.jar %*
