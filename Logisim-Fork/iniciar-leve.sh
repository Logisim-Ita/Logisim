#!/bin/sh
# Inicia o Logisim com GC serial (metade da memória, mesma velocidade em PCs de 2 núcleos).
# Ajuste o nome do .jar se necessário.
exec java -XX:+UseSerialGC -Xms64m -Xmx512m -jar "$(dirname "$0")/Logisim-BadVision.jar" "$@"
