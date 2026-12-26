// Applied by the CI only (--init-script): locks the classpaths that ship in the APK, so that `--write-locks`
// lists their exact versions for Trivy. The lock files are not committed, so that dependency updates do not
// have to regenerate them.
val shippedClasspaths = setOf("releaseRuntimeClasspath", "runtimeClasspath")

allprojects {
    configurations.configureEach {
        if (name in shippedClasspaths) resolutionStrategy.activateDependencyLocking()
    }
}
