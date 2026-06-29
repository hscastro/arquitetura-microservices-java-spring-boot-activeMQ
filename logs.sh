#!/bin/bash

# View logs
if [ "$1" == "order" ]; then
    tail -f ./logs/order-service.log
elif [ "$1" == "payment" ]; then
    tail -f ./logs/payment-service.log
else
    echo "Usage: ./logs.sh [order|payment]"
    echo ""
    echo "Examples:"
    echo "  ./logs.sh order     # View order-service logs"
    echo "  ./logs.sh payment   # View payment-service logs"
fi
