#!/usr/bin/env sh
# Compila com o JDK (21 ou mais novo) e roda a demonstração. Não precisa de Maven.
set -e
rm -rf out && javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -Dstdout.encoding=UTF-8 -cp out biblioteca.Main
