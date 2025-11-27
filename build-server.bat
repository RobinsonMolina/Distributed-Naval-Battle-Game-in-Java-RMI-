@echo off
echo Compilando con Java 21...
javac -source 21 -target 21 -d bin src\server\*.java src\common\*.java src\utils\*.java

echo Creando manifest...
echo Main-Class: server.ServerMain> manifest.txt
echo.>> manifest.txt

echo Creando JAR...
cd bin
jar cvfm GameServer.jar ..\manifest.txt server common utils
move GameServer.jar ..
cd ..

echo JAR creado con Java 21
pause