#!/bin/bash
echo "Stopping UYS microservices..."
pkill -f "flight-archive-service"
pkill -f "flight-service"
pkill -f "reference-manager"
echo "Services stopped."
