# Jenkins for the iWallet demo: JDK 17, Maven, Git and the Docker CLI.
# kubectl and the Docker socket are mounted from the host by run.sh.
FROM jenkins/jenkins:lts-jdk17
USER root
RUN apt-get update \
 && apt-get install -y --no-install-recommends maven git curl \
 && rm -rf /var/lib/apt/lists/*
COPY --from=docker:cli /usr/local/bin/docker /usr/local/bin/docker
USER jenkins
RUN jenkins-plugin-cli --plugins git workflow-aggregator credentials-binding timestamper
