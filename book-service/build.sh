#!/bin/bash
set -e
BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
echo "Base: $BASE_DIR"

SERVLET_JAR="$BASE_DIR/jakarta.servlet-api-6.0.0.jar"
if [ ! -f "$SERVLET_JAR" ]; then
    echo "Downloading Jakarta Servlet API..."
    curl -sL "https://repo1.maven.org/maven2/jakarta/servlet/jakarta.servlet-api/6.0.0/jakarta.servlet-api-6.0.0.jar" -o "$SERVLET_JAR"
    echo "Downloaded."
fi

echo ""
echo "Building book-service..."
BS="$BASE_DIR/book-service"
BS_BUILD="$BS/build"
BS_CLASSES="$BS_BUILD/WEB-INF/classes"
BS_LIB="$BS/src/main/webapp/WEB-INF/lib"

rm -rf "$BS_BUILD"
mkdir -p "$BS_CLASSES"
mkdir -p "$BS_BUILD/WEB-INF/lib"

find "$BS/src/main/java" -name "*.java" > /tmp/bs-sources.txt
javac -cp "$SERVLET_JAR:$BS_LIB/mysql-connector-j-9.5.0.jar" \
    -d "$BS_CLASSES" \
    @/tmp/bs-sources.txt
echo "  Compiled $(wc -l < /tmp/bs-sources.txt | tr -d ' ') Java files"

cp "$BS/src/main/resources/db.properties" "$BS_CLASSES/"
cp "$BS/src/main/webapp/WEB-INF/web.xml" "$BS_BUILD/WEB-INF/"
cp "$BS_LIB/mysql-connector-j-9.5.0.jar" "$BS_BUILD/WEB-INF/lib/"

cd "$BS_BUILD"
jar -cf "$BS/book-service.war" .
echo "  book-service.war created!"

echo ""
echo "Building frontend-service..."
FS="$BASE_DIR/frontend-service"
FS_BUILD="$FS/build"
FS_CLASSES="$FS_BUILD/WEB-INF/classes"
FS_LIB="$FS/src/main/webapp/WEB-INF/lib"

rm -rf "$FS_BUILD"
mkdir -p "$FS_CLASSES"
mkdir -p "$FS_BUILD/WEB-INF/lib"
mkdir -p "$FS_BUILD/WEB-INF/views"

find "$FS/src/main/java" -name "*.java" > /tmp/fs-sources.txt
javac -cp "$SERVLET_JAR:$FS_LIB/mysql-connector-j-9.5.0.jar" \
    -d "$FS_CLASSES" \
    @/tmp/fs-sources.txt
echo "  Compiled $(wc -l < /tmp/fs-sources.txt | tr -d ' ') Java files"

cp "$FS/src/main/resources/db.properties" "$FS_CLASSES/"
cp "$FS/src/main/webapp/WEB-INF/web.xml" "$FS_BUILD/WEB-INF/"
cp "$FS_LIB/mysql-connector-j-9.5.0.jar" "$FS_BUILD/WEB-INF/lib/"
cp "$FS/src/main/webapp/WEB-INF/views/"*.jsp "$FS_BUILD/WEB-INF/views/"
cp "$FS/src/main/webapp/WEB-INF/views/"*.jspf "$FS_BUILD/WEB-INF/views/"

cd "$FS_BUILD"
jar -cf "$FS/frontend-service.war" .
echo "  frontend-service.war created!"

echo ""
echo "Build complete!"
echo "Next: docker-compose up -d --build"
