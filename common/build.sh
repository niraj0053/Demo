VERSION="1.0.0"
mvn dependency:resolve
mvn versions:set -DnewVersion=${VERSION}
mvn clean install
