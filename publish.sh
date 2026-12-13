#!/usr/bin/zsh

# Environment variables
export $(xargs < .env)

./gradlew modrinth
