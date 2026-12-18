// Jenkins pipeline: commit on the branch -> image in the local registry -> canary.
// Jenkins polls the repository every 2 minutes (GitHub cannot call a laptop, so a webhook is not possible).
// Only the CANARY is deployed; traffic is not changed (see ci/README.md).
pipeline {
  agent any

  options {
    disableConcurrentBuilds()          // one canary deployment at a time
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
          changeset 'ci/build-and-push.sh'
        }
      }
      steps { sh 'ci/build-and-push.sh customermgmt' }
    }

    stage('programmngr') {
      when {
        anyOf {
          expression { params.BUILD_ALL }
          changeset 'programMngrMgmt/**'
          changeset 'common/**'
          changeset 'pom.xml'
          changeset 'ci/build-and-push.sh'
        }
      }
      steps { sh 'ci/build-and-push.sh programmngr' }
    }
  }

  post {
    success { echo 'Canary updated. Raise its traffic with: kubectl apply -k iwallet-k3s/routing/primary/canary-10' }
    failure { echo 'Pipeline failed; the canary was not changed after the failing stage.' }
  }
}
