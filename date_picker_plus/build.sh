#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
VERSION="1.0.7"
JAR_NAME="fr-plugin-ant-date-range-picker-${VERSION}.jar"
ZIP_NAME="AntDateRangePicker-${VERSION}.zip"

FR_HOME="${FR_HOME:-/Applications/FineReport}"
JDK8_HOME="${JDK8_HOME:-/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home}"
JAVAC="${JDK8_HOME}/bin/javac"
JAVA="${JDK8_HOME}/bin/java"
JAR="${JDK8_HOME}/bin/jar"

if [ ! -x "$JAVAC" ]; then
  JAVAC="$(which javac)"
  JAVA="$(which java)"
  JAR="$(which jar)"
fi

echo "==> [1/5] Building FineReport classpath..."
CP=""
if [ -d "${ROOT_DIR}/lib" ] && ls "${ROOT_DIR}/lib/"*.jar >/dev/null 2>&1; then
  for f in "${ROOT_DIR}/lib/"*.jar; do
    CP="${CP}:${f}"
  done
else
  for f in "${FR_HOME}/lib/"fine-*.jar "${FR_HOME}/webapps/webroot/WEB-INF/lib/"fine-*.jar; do
    if [ -f "$f" ]; then
      CP="${CP}:${f}"
    fi
  done
fi
CP="${CP#:}"
SERVLET_API="${FR_HOME}/server/lib/servlet-api.jar"
if [ -f "$SERVLET_API" ]; then
  CP="${CP}:${SERVLET_API}"
fi

if [ -z "$CP" ]; then
  echo "ERROR: Could not locate FineReport 10.0 JARs under lib/ or ${FR_HOME}" >&2
  exit 1
fi

if [ "${SKIP_FRONTEND:-0}" != "1" ]; then
  echo "==> [2/5] Building frontend bundle..."
  (cd "${ROOT_DIR}/frontend" && npm run build)
else
  echo "==> [2/5] Skipping frontend build (SKIP_FRONTEND=1)"
fi

echo "==> [3/5] Compiling Java 8 plugin sources..."
BUILD_CLASSES="${ROOT_DIR}/build/classes/main"
rm -rf "${BUILD_CLASSES}"
mkdir -p "${BUILD_CLASSES}"

JAVA_FILES=$(find "${ROOT_DIR}/src/main/java" -name "*.java" | sort)
"$JAVAC" -implicit:none -proc:none -source 1.8 -target 1.8 -encoding UTF-8 -cp "$CP" -d "${BUILD_CLASSES}" $JAVA_FILES

if [ -d "${ROOT_DIR}/src/main/resources" ]; then
  cp -R "${ROOT_DIR}/src/main/resources/." "${BUILD_CLASSES}/"
fi

echo "==> [4/5] Compiling and running Java verification suite..."
if [ "${SKIP_JAVA_TESTS:-0}" != "1" ] && [ -d "${ROOT_DIR}/src/test/java" ]; then
  BUILD_TEST_CLASSES="${ROOT_DIR}/build/classes/test"
  rm -rf "${BUILD_TEST_CLASSES}"
  mkdir -p "${BUILD_TEST_CLASSES}"
  TEST_JAVA_FILES=$(find "${ROOT_DIR}/src/test/java" -name "*.java" | sort)
  if [ -n "${TEST_JAVA_FILES}" ]; then
    "$JAVAC" -implicit:none -proc:none -source 1.8 -target 1.8 -encoding UTF-8 \
      -cp "${BUILD_CLASSES}:${CP}" -d "${BUILD_TEST_CLASSES}" $TEST_JAVA_FILES
    "$JAVA" -cp "${BUILD_TEST_CLASSES}:${BUILD_CLASSES}:${CP}" \
      com.fr.plugin.daterange.AntDateRangeWidgetTest
  fi
else
  echo "Skipping Java verification suite (SKIP_JAVA_TESTS=1 or no tests)"
fi

echo "==> [5/5] Packaging JAR and FineReport plugin ZIP..."
mkdir -p "${ROOT_DIR}/build/libs" "${ROOT_DIR}/dist"
"$JAR" cf "${ROOT_DIR}/build/libs/${JAR_NAME}" -C "${BUILD_CLASSES}" .

STAGE_DIR="${ROOT_DIR}/build/plugin_stage"
rm -rf "${STAGE_DIR}"
mkdir -p "${STAGE_DIR}"
cp "${ROOT_DIR}/plugin.xml" "${STAGE_DIR}/plugin.xml"
cp "${ROOT_DIR}/build/libs/${JAR_NAME}" "${STAGE_DIR}/${JAR_NAME}"

rm -f "${ROOT_DIR}/dist/${ZIP_NAME}"
(cd "${STAGE_DIR}" && zip -rq "${ROOT_DIR}/dist/${ZIP_NAME}" plugin.xml "${JAR_NAME}")

echo "==> Build succeeded: ${ROOT_DIR}/dist/${ZIP_NAME}"
ls -lh "${ROOT_DIR}/dist/${ZIP_NAME}" "${ROOT_DIR}/build/libs/${JAR_NAME}"
