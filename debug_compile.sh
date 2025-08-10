#!/bin/bash
cd "$(dirname "$0")"
javac -cp $(find ~/.gradle -name "spring-boot-*.jar" | tr '\n' ':') \
    web-api/src/main/java/com/gradlemedium200/webapi/WebApiApplication.java 2>&1