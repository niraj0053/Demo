// Jenkins pipeline: commit on the branch -> image in the local registry -> deployed to the side with 0% traffic.
// One stage per step; every step is its own script in ci/ (see ci/README.md). Steps hand values to each other
// through .ci-state/<service>.env in the workspace. Traffic is never changed here.
// Jenkins polls the repository every 2 minutes (GitHub cannot call a laptop, so a webhook is not possible).
pipeline {
  agent any

  options {
    disableConcurrentBuilds()          // one deployment at a time
    timeout(time: 40, unit: 'MINUTES')
    timestamps()
  }

  triggers { pollSCM('H/2 * * * *') }

  parameters {
    booleanParam(name: 'BUILD_ALL', defaultValue: false,
      description: 'Build and deploy both services even if their files did not change (use it for the first run)')
  }

  stages {
    stage('Check environment') {
      steps {
        sh '''
          rm -rf .ci-state
          test -n "$DEPLOY_DIR" || { echo "DEPLOY_DIR is not set in the Jenkins container"; exit 1; }
          curl -fs "http://${REGISTRY:-localhost:5000}/v2/" >/dev/null || { echo "local registry is not answering"; exit 1; }
          docker version --format '{{.Server.Version}}' >/dev/null
          kubectl get nodes >/dev/null
        '''
      }
    }

    stage('customermgmt') {
      when {
        anyOf {
          expression { params.BUILD_ALL }
          changeset 'customerMgmt/**'
          changeset 'common/**'
          changeset 'pom.xml'
          changeset 'ci/pipeline/**'
        }
      }
      stages {
        stage('cm: decide target')  { steps { sh 'ci/pipeline/pick-target.sh customermgmt' } }
        stage('cm: build image')    { steps { sh 'ci/pipeline/build-image.sh customermgmt' } }
        stage('cm: push image')     { steps { sh 'ci/pipeline/push-image.sh customermgmt' } }
        stage('cm: set image tag')  { steps { sh 'ci/pipeline/set-image-tag.sh customermgmt' } }
        stage('cm: deploy')         { steps { sh 'ci/pipeline/deploy.sh customermgmt' } }
        stage('cm: wait started')   { steps { sh 'ci/pipeline/wait-started.sh customermgmt' } }
        stage('cm: next steps')     { steps { sh 'ci/pipeline/next-steps.sh customermgmt' } }
      }
    }

    stage('programmngr') {
      when {
        anyOf {
          expression { params.BUILD_ALL }
          changeset 'programMngrMgmt/**'
          changeset 'common/**'
          changeset 'pom.xml'
          changeset 'ci/pipeline/**'
        }
      }
      stages {
        stage('pm: decide target')  { steps { sh 'ci/pipeline/pick-target.sh programmngr' } }
        stage('pm: build image')    { steps { sh 'ci/pipeline/build-image.sh programmngr' } }
        stage('pm: push image')     { steps { sh 'ci/pipeline/push-image.sh programmngr' } }
        stage('pm: set image tag')  { steps { sh 'ci/pipeline/set-image-tag.sh programmngr' } }
        stage('pm: deploy')         { steps { sh 'ci/pipeline/deploy.sh programmngr' } }
        stage('pm: wait started')   { steps { sh 'ci/pipeline/wait-started.sh programmngr' } }
        stage('pm: next steps')     { steps { sh 'ci/pipeline/next-steps.sh programmngr' } }
      }
    }
  }

  post {
    failure { echo 'Pipeline failed (a refusal because a release is in progress also lands here). The side that serves users was not changed.' }
  }
}
