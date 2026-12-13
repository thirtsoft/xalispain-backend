#!/bin/sh
# Maven Wrapper bootstrap script for Xalispain.
set -e

BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
PROPERTIES="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"
MAVEN_VERSION="3.10.2"
MAVEN_DIR="$BASE_DIR/.mvn/wrapper/apache-maven-$MAVEN_VERSION"
MAVEN_ZIP="$BASE_DIR/.mvn/wrapper/apache-maven-$MAVEN_VERSION-bin.zip"

if [ -f "$PROPERTIES" ]; then
  MAVEN_VERSION=$(sed -n 's/^distributionUrl=.*apache-maven-\([0-9.]*\)-bin.zip$/\1/p' "$PROPERTIES" | head -1)
  [ -n "$MAVEN_VERSION" ] || MAVEN_VERSION="3.10.2"
  MAVEN_DIR="$BASE_DIR/.mvn/wrapper/apache-maven-$MAVEN_VERSION"
  MAVEN_ZIP="$BASE_DIR/.mvn/wrapper/apache-maven-$MAVEN_VERSION-bin.zip"
fi

if [ ! -x "$MAVEN_DIR/bin/mvn" ]; then
  URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$URL" -o "$MAVEN_ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$URL" -O "$MAVEN_ZIP"
  else
    echo "curl ou wget est requis pour initialiser Maven Wrapper." >&2
    exit 1
  fi
  rm -rf "$MAVEN_DIR" "$BASE_DIR/.mvn/wrapper/apache-maven-$MAVEN_VERSION"
  if command -v unzip >/dev/null 2>&1; then
    unzip -q "$MAVEN_ZIP" -d "$BASE_DIR/.mvn/wrapper"
  else
    echo "unzip est requis pour initialiser Maven Wrapper." >&2
    exit 1
  fi
fi

exec "$MAVEN_DIR/bin/mvn" "$@"
