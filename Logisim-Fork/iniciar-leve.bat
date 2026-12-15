@echo off
rem Inicia o Logisim com GC serial (metade da memoria, mesma velocidade em PCs de 2 nucleos).
rem Ajuste o nome do .jar se necessario.
java -XX:+UseSerialGC -Xms64m -Xmx512m -jar "%~dp0Logisim-BadVision.jar" %*
