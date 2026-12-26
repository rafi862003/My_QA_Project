// Declarative pipeline for the UI regression suite.
//
// Deliberate choices:
//  * The Grid is addressed over the network rather than started per build, so the pipeline
//    is identical whether the Grid is a docker-compose stack or a cloud provider.
//  * Test failures do not abort the pipeline before the report is published: the suite's
//    result is recorded by the junit step, and the build is marked UNSTABLE rather than
//    FAILED so the report stays reachable from the build page.
pipeline {

    agent any

    tools {
        jdk 'jdk-17'
        maven 'maven-3.9'
    }

    parameters {
        choice(name: 'SUITE', choices: ['regression', 'smoke', 'parallel'],
                description: 'Maven profile selecting the TestNG suite')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'],
                description: 'Browser used when the suite does not pin one')
        booleanParam(name: 'HEADLESS', defaultValue: true,
                description: 'Run without a visible browser window')
        string(name: 'GRID_URL', defaultValue: 'http://selenium-hub:4444/wd/hub',
                description: 'Selenium Grid hub; leave blank to run the browser on the agent')
        string(name: 'THREADS', defaultValue: '4', description: 'Parallel thread count')
    }

    options {
        timeout(time: 90, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '30', artifactNumToKeepStr: '10'))
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        // Credentials are injected, never read from the repository.
        APP_PASSWORD = credentials('saucedemo-password')
        MAVEN_OPTS = '-Xmx2g'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B -ntp clean compile -Dskip.tests=true'
            }
        }

        stage('Test') {
            steps {
                script {
                    def runMode = params.GRID_URL?.trim() ? 'remote' : 'local'
                    sh """
                        mvn -B -ntp test -P${params.SUITE} \
                            -Dbrowser=${params.BROWSER} \
                            -Dheadless=${params.HEADLESS} \
                            -Drun.mode=${runMode} \
                            -Dgrid.url=${params.GRID_URL} \
                            -Dthread.count=${params.THREADS} \
                            -Dapp.password=${APP_PASSWORD}
                    """
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/junitreports/*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'reports/**, logs/**', allowEmptyArchive: true, fingerprint: true
            publishHTML(target: [
                    reportDir            : 'reports',
                    reportFiles          : 'ExecutionReport.html',
                    reportName           : 'Extent Execution Report',
                    keepAll              : true,
                    alwaysLinkToLastBuild: true,
                    allowMissing         : true
            ])
        }
        unstable {
            echo 'Suite completed with failures - see the Extent Execution Report.'
        }
        cleanup {
            cleanWs()
        }
    }
}
