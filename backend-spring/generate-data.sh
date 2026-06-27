#!/bin/bash
# Скрипт для генерации тестовых данных (Linux/Mac)
# Использование: ./generate-data.sh [--users N] [--halls N] [--plays N] [--sessions N] [--bookings N] [--clear]

ARGS="--spring.profiles.active=generate-data"

while [[ $# -gt 0 ]]; do
    case $1 in
        --users)
            ARGS="$ARGS --users=$2"
            shift 2
            ;;
        --halls)
            ARGS="$ARGS --halls=$2"
            shift 2
            ;;
        --plays)
            ARGS="$ARGS --plays=$2"
            shift 2
            ;;
        --sessions)
            ARGS="$ARGS --sessions=$2"
            shift 2
            ;;
        --bookings)
            ARGS="$ARGS --bookings=$2"
            shift 2
            ;;
        --clear)
            ARGS="$ARGS --clear"
            shift
            ;;
        *)
            shift
            ;;
    esac
done

echo "Запуск генератора данных..."
echo "Параметры: $ARGS"
echo ""

./mvnw spring-boot:run -Dspring-boot.run.main-class=ru.teatr.core.GenerateDataScript -Dspring-boot.run.arguments="$ARGS"

