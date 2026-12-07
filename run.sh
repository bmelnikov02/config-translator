#!/bin/sh
# Сборка (с тестами) и запуск транслятора.
# Пример: ./run.sh -i examples/game.txt -o game.toml
set -e
mvn -q package
java -jar target/config-translator.jar "$@"
