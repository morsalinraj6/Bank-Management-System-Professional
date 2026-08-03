#!/usr/bin/env bash
set -e
mvn clean package
java -jar target/bank-management-system-2.0.0.jar
