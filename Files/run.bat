@echo off
if not exist bin mkdir bin
for /r src %%f in (*.java) do @echo %%f>>sources.txt
javac -encoding UTF-8 -d bin @sources.txt
if errorlevel 1 goto end
java -cp bin com.pagpagsakyusi.Main
:end
del sources.txt 2>nul
