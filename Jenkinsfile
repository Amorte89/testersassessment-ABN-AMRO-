pipeline {
    agent { label 'qtest' }

    environment {
        // Name of the AVD that exists on the Jenkins agent.
        // Create one with: avdmanager create avd -n "Pixel_API_29" -k "system-images;android-29;google_apis;x86"
        AVD_NAME = 'Pixel_API_29'
    }

    stages {

        stage('Build app') {
            steps {
                // Fixed: removed incorrect dir("ReferenceAndroid") wrapper —
                // the Gradle wrapper lives in the project root, not a subdirectory.
                sh "./gradlew assembleDebug"
            }
        }

        stage('Build test APK') {
            steps {
                sh "./gradlew assembleDebugAndroidTest"
            }
        }

        stage('Start emulator') {
            steps {
                sh """
                    # Launch emulator in the background (headless, no audio/animations)
                    emulator -avd ${AVD_NAME} \
                        -no-window \
                        -no-audio \
                        -no-boot-anim \
                        -no-snapshot &

                    # Block until the device is visible to adb
                    adb wait-for-device

                    # Poll sys.boot_completed — timeout after 120 s (24 × 5 s)
                    echo "Waiting for emulator to finish booting..."
                    attempts=0
                    boot_completed=""
                    while [ "\$boot_completed" != "1" ] && [ \$attempts -lt 24 ]; do
                        boot_completed=\$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\\r')
                        sleep 5
                        attempts=\$((attempts + 1))
                    done

                    if [ "\$boot_completed" != "1" ]; then
                        echo "ERROR: emulator did not boot within 120 s"
                        exit 1
                    fi

                    # Unlock the screen so Espresso can interact with the UI
                    adb shell input keyevent 82
                    echo "Emulator ready."
                """
            }
        }

        stage('Run instrumented tests') {
            steps {
                // connectedDebugAndroidTest runs all tests in app/src/androidTest/
                sh "./gradlew connectedDebugAndroidTest"
            }
            post {
                always {
                    // Publish JUnit XML results so Jenkins shows pass/fail per test
                    junit allowEmptyResults: true,
                          testResults: 'app/build/outputs/androidTest-results/connected/**/*.xml'
                }
                failure {
                    // Keep raw test output and any screenshots for investigation
                    archiveArtifacts artifacts: 'app/build/outputs/androidTest-results/**',
                                     allowEmptyArchive: true
                }
            }
        }

    }

    post {
        always {
            // Always shut down the emulator, even if a stage failed
            sh "adb emu kill || true"
        }
    }
}
