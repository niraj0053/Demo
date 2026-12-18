#!/bin/bash
# Started by the Jenkins pipeline test: this comment only exists to trigger a customermgmt build.
AGENT_FILE=opentelemetry-javaagent.jar

ELASTIC_APM_AGENT=elastic-apm-agent.jar

java -javaagent:./${ELASTIC_APM_AGENT} \
-Delastic.apm.service_name=customerMgmt \
-Delastic.apm.server_url=$APM_SERVER_URL \
-Delastic.apm.environment=$APM_ENV \
-Delastic.apm.application_packages=com.integra \
-Delastic.apm.transaction_sample_rate=1.0 \
-Delastic.apm.enabled=$APM_ENABLED \
-jar app.jar
