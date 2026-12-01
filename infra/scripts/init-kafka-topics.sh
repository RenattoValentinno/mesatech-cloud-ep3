#!/bin/bash
BROKER="localhost:9092"

TOPICS=(
  "mesatech.solicitudes.creadas"
  "mesatech.solicitudes.creadas.dlt"
  "mesatech.solicitudes.estado"
  "mesatech.solicitudes.estado.dlt"
  "mesatech.prioridades.nombre"
  "mesatech.prioridades.nombre.dlt"
)

for TOPIC in "${TOPICS[@]}"; do
  docker exec mesatech-kafka /opt/kafka/bin/kafka-topics.sh \
    --create --if-not-exists \
    --bootstrap-server $BROKER \
    --topic "$TOPIC" \
    --partitions 3 \
    --replication-factor 1
done

docker exec mesatech-kafka /opt/kafka/bin/kafka-topics.sh --describe --bootstrap-server $BROKER