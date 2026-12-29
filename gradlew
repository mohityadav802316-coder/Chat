#!/bin/sh
# Gradle wrapper bootstrap script. Requires gradle-wrapper.jar in gradle/wrapper.
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$JAR" ]; then
  echo "ERROR: gradle/wrapper/gradle-wrapper.jar is missing. See BUILD_ENVIRONMENT_NOTE.md." >&2
  exit 1
fi
exec java ${JAVA_OPTS:-} ${GRADLE_OPTS:-} -classpath "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"
