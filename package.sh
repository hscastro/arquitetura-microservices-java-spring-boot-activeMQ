#!/bin/bash

# Script para empacotar os projetos separados em ZIP

OUTPUT_DIR="./dist"
mkdir -p "$OUTPUT_DIR"

echo "Empacotando projetos separados em ZIP..."
echo ""

# Empacotar order-service
echo "Criando order-service-0.0.1-SNAPSHOT.zip..."
cd order-service
zip -r "../$OUTPUT_DIR/order-service-0.0.1-SNAPSHOT.zip" . -x "target/*" ".git/*" "*.log"
cd ..

# Empacotar payment-service
echo "Criando payment-service-0.0.1-SNAPSHOT.zip..."
cd payment-service
zip -r "../$OUTPUT_DIR/payment-service-0.0.1-SNAPSHOT.zip" . -x "target/*" ".git/*" "*.log"
cd ..

# Empacotar o projeto completo
echo "Criando microservices-ibmmq-example-complete.zip..."
zip -r "$OUTPUT_DIR/microservices-ibmmq-example-complete.zip" . \
  -x "target/*" ".git/*" "*.log" "dist/*" ".idea/*" ".vscode/*"

echo ""
echo "✓ Projetos empacotados em $OUTPUT_DIR/"
echo ""
ls -lh $OUTPUT_DIR/
