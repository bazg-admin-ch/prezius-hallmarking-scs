FROM 000000000000.dkr.ecr.eu-central-2.amazonaws.com/jeap-runtime-coretto:25.20261213033044@sha256:f5c3bf1f3bd0a59236d0ab1232d522f5684b1eab0f5548a2064863dbf614766c

# Copy application files
COPY target/prezius-hallmarking-service.jar /app/app.jar

# Copy : target/classes*.jks to /truststore
COPY target/classes/*.jks  /truststore/

ENTRYPOINT ["java", "-jar", "app.jar"]
