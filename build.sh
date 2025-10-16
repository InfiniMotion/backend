#!/bin/bash

mvn package
podman build -f src/main/docker/Dockerfile.jvm -t git.chequeo.de/infinimotion/backend:latest .
podman push git.chequeo.de/infinimotion/backend:latest
