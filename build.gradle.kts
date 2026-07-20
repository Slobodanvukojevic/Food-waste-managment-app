plugins {
    base
}

tasks.register("assembleDebug") {
    doLast {
        logger.lifecycle("Dummy assembleDebug execution for SaveMeal backend project.")
    }
}
