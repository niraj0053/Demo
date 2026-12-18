set -e # exit on error
# || true to suppress error

ELASTIC_APM_AGENT=elastic-apm-agent.jar

if [[ ! -f ${ELASTIC_APM_AGENT} ]]
then
    echo "${ELASTIC_APM_AGENT} does not exist on your filesystem."
    wget -O ${ELASTIC_APM_AGENT} "https://oss.sonatype.org/service/local/artifact/maven/redirect?r=releases&g=co.elastic.apm&a=elastic-apm-agent&v=LATEST"
fi

DOCKER_REPOSITORY=$1
if [[ -z "$DOCKER_REPOSITORY" ]]; then
    DOCKER_REPOSITORY="ewallet"
fi

IMAGE_NAME="customermgmt"
CONTAINER_NAME="customermgmt"
VERSION=$(mvn -f ../pom.xml help:evaluate -Dexpression=project.version -q -DforceStdout)

mvn dependency:resolve
mvn versions:set -DnewVersion=${VERSION}
mvn clean package -DskipTests

docker container stop ${CONTAINER_NAME} || true
docker container rm ${CONTAINER_NAME} || true
docker build -t ${DOCKER_REPOSITORY}/${IMAGE_NAME}:${VERSION} .
docker rmi $(docker images -f "dangling=true" -q)  || true # remove dangling images(untagged images)
