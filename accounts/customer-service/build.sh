#!/bin/bash
cd /Users/danielrocha/Documents/DRSOLUTION/karol/accounts/customer-service
mvn clean package -DskipTests
java -jar target/customer-service-0.0.1-SNAPSHOT.jar

