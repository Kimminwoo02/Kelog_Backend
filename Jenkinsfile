pipeline {
    agent any

    environment {
        // Docker 설정
        DOCKER_REGISTRY = credentials('docker-registry-url')  // Jenkins credentials에 등록
        DOCKER_CREDENTIALS = credentials('docker-credentials')
        IMAGE_NAME = 'kelog-backend'
        IMAGE_TAG = "${BUILD_NUMBER}"

        // 배포 서버 설정
        DEPLOY_SERVER = credentials('deploy-server-ip')
        DEPLOY_USER = credentials('deploy-server-user')

        // 애플리케이션 설정
        SPRING_PROFILES_ACTIVE = 'prod'
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    env.GIT_COMMIT_SHORT = sh(
                        script: "git rev-parse --short HEAD",
                        returnStdout: true
                    ).trim()
                }
            }
        }

        stage('Build') {
            steps {
                echo '=== Building Application ==='
                sh './mvnw clean package -DskipTests -B'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('Test') {
            steps {
                echo '=== Running Tests ==='
                sh './mvnw test -B'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                    jacoco(
                        execPattern: 'target/jacoco.exec',
                        classPattern: 'target/classes',
                        sourcePattern: 'src/main/java',
                        exclusionPattern: 'src/test*'
                    )
                }
            }
        }

        stage('Code Quality') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                }
            }
            steps {
                echo '=== Running SonarQube Analysis ==='
                // SonarQube 설정이 있는 경우 주석 해제
                // withSonarQubeEnv('SonarQube') {
                //     sh './mvnw sonar:sonar'
                // }
                echo 'SonarQube analysis skipped (not configured)'
            }
        }

        stage('Docker Build') {
            steps {
                echo '=== Building Docker Image ==='
                script {
                    docker.build("${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}")
                    docker.build("${DOCKER_REGISTRY}/${IMAGE_NAME}:latest")
                }
            }
        }

        stage('Docker Push') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                }
            }
            steps {
                echo '=== Pushing Docker Image ==='
                script {
                    docker.withRegistry("https://${DOCKER_REGISTRY}", 'docker-credentials') {
                        docker.image("${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}").push()
                        docker.image("${DOCKER_REGISTRY}/${IMAGE_NAME}:latest").push()
                    }
                }
            }
        }

        stage('Deploy to Staging') {
            when {
                branch 'develop'
            }
            steps {
                echo '=== Deploying to Staging ==='
                script {
                    deployToServer('staging')
                }
            }
        }

        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                echo '=== Deploying to Production ==='
                // 프로덕션 배포는 수동 승인 필요
                input message: 'Deploy to Production?', ok: 'Deploy'
                script {
                    deployToServer('production')
                }
            }
        }
    }

    post {
        always {
            cleanWs()
        }
        success {
            echo '=== Pipeline Succeeded ==='
            // Slack 알림 (설정된 경우)
            // slackSend(color: 'good', message: "Build Succeeded: ${env.JOB_NAME} #${env.BUILD_NUMBER}")
        }
        failure {
            echo '=== Pipeline Failed ==='
            // slackSend(color: 'danger', message: "Build Failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}")
        }
    }
}

def deployToServer(String environment) {
    def envFile = environment == 'production' ? '.env.prod' : '.env.staging'

    sshagent(['deploy-server-ssh-key']) {
        sh """
            ssh -o StrictHostKeyChecking=no ${DEPLOY_USER}@${DEPLOY_SERVER} << 'ENDSSH'
                cd /opt/kelog

                # Pull latest images
                docker pull ${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}

                # Update image tag in docker-compose
                export IMAGE_TAG=${IMAGE_TAG}

                # Deploy with docker-compose
                docker-compose -f docker-compose.prod.yml --env-file ${envFile} pull
                docker-compose -f docker-compose.prod.yml --env-file ${envFile} up -d

                # Health check
                sleep 10
                curl -f http://localhost:8080/api/actuator/health || exit 1

                # Cleanup old images
                docker image prune -f
ENDSSH
        """
    }
}
