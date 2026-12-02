#!/usr/bin/env sh
# Compila o código e os testes e roda tudo. Sai com erro se algum teste falhar.
set -e
rm -rf out && javac -encoding UTF-8 -d out $(find src -name '*.java')
java -Dstdout.encoding=UTF-8 -cp out biblioteca.TestesBiblioteca
