#!/bin/bash

mvn package
podman build -f src/main/docker/Dockerfile.jvm -t git.infinimotion.de/infinimotion/backend:latest .
#podman push git.infinimotion.de/infinimotion/backend:latest
