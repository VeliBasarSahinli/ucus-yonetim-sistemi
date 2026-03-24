#!/bin/bash

# Renk kodları
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${GREEN}### UYS Test Ortamı Temizleme Scripti ###${NC}"

# 1. Redis Temizliği
echo -e "\n${GREEN}[1/3] Redis Cache Temizleniyor...${NC}"
if docker exec redis redis-cli FLUSHALL; then
    echo "✅ Redis başarıyla temizlendi."
else
    echo -e "${RED}❌ Redis temizlenirken hata oluştu. Konteyner çalışıyor mu?${NC}"
fi

# 2. Kafka Topic Temizliği
echo -e "\n${GREEN}[2/3] Kafka Topic'leri Sıfırlanıyor...${NC}"
TOPICS=("flight.events" "reference.events" "error.logs")
KAFKA_CONTAINER="kafka"

for TOPIC in "${TOPICS[@]}"; do
    echo "Topic sıfırlanıyor: $TOPIC"
    docker exec $KAFKA_CONTAINER kafka-topics --delete --topic $TOPIC --bootstrap-server localhost:9092 2>/dev/null
    docker exec $KAFKA_CONTAINER kafka-topics --create --topic $TOPIC --partitions 1 --replication-factor 1 --bootstrap-server localhost:9092
done

# 3. MySQL Temizliği (Truncate Tables)
echo -e "\n${GREEN}[3/3] MySQL Veritabanları Temizleniyor...${NC}"

# Reference Manager DB (dbrm)
echo "Reference Manager DB (dbrm) temizleniyor..."
docker exec -i mysqlRM mysql -uroot -pdbrm dbrm <<EOF
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE airlines;
TRUNCATE TABLE stations;
TRUNCATE TABLE aircrafts;
TRUNCATE TABLE flight_types;
TRUNCATE TABLE routes;
SET FOREIGN_KEY_CHECKS = 1;
EOF

# Flight Service DB (dbfs)
echo "Flight Service DB (dbfs) temizleniyor..."
docker exec -i mysqlFS mysql -uroot -pdbfs dbfs <<EOF
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE flights;
SET FOREIGN_KEY_CHECKS = 1;
EOF

echo -e "\n${GREEN}✅ Temizlik tamamlandı! Sistem test için hazır.${NC}"
