#!/bin/bash
cd "$(dirname "$0")"

CONTROLLERS_DIR="web-api/src/main/java/com/gradlemedium200/webapi/controller"
for controller in "$CONTROLLERS_DIR"/*.java; do
  echo "Compiling $controller..."
  javac -verbose "$controller" 2>&1 | grep "method does not override"
  if [ $? -eq 0 ]; then
    echo "Error found in $controller"
  fi
done