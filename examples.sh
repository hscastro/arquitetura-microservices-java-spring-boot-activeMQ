#!/bin/bash

# Exemplos de requisições para testar os microsserviços

BASE_URL="http://localhost:8080"

echo "=== Microsserviços - Exemplos de Requisições ==="
echo ""

# Exemplo 1: Criar um pedido simples
echo "1. Criar um pedido simples:"
echo ""
echo "curl -X POST $BASE_URL/orders \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{'"
echo "    \"customerName\":\"João Silva\","
echo "    \"product\":\"Seguro Residencial\","
echo "    \"amount\":1250.50"
echo "  }'"
echo ""

# Exemplo 2: Criar um pedido com valores maiores
echo "2. Criar um pedido com valor maior:"
echo ""
echo "curl -X POST $BASE_URL/orders \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{'"
echo "    \"customerName\":\"Maria Santos\","
echo "    \"product\":\"Seguro Carro\","
echo "    \"amount\":5000.00"
echo "  }'"
echo ""

# Exemplo 3: Criar um pedido com dados corporativos
echo "3. Criar um pedido corporativo:"
echo ""
echo "curl -X POST $BASE_URL/orders \\"
echo "  -H 'Content-Type: application/json' \\"
echo "  -d '{'"
echo "    \"customerName\":\"Empresa XYZ Ltda\","
echo "    \"product\":\"Seguro Responsabilidade Civil\","
echo "    \"amount\":25000.00"
echo "  }'"
echo ""

# Instruções para testar
echo "=== Como testar ==="
echo ""
echo "1. Inicie os serviços:"
echo "   ./start.sh"
echo ""
echo "2. Em outro terminal, execute um dos exemplos acima:"
echo "   curl -X POST http://localhost:8080/orders \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"customerName\":\"Cliente\",\"product\":\"Produto\",\"amount\":1000.00}'"
echo ""
echo "3. Verifique os logs:"
echo "   ./logs.sh order"
echo "   ./logs.sh payment"
echo ""
echo "4. Acesse a console ActiveMQ:"
echo "   http://localhost:8161"
echo "   Usuário: admin / Senha: admin"
echo ""
