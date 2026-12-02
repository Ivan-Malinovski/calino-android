package calino.malinov.ski

import android.os.Bundle
import androidx.test.runner.AndroidJUnitRunner
import calino.malinov.ski.state.SampleClock

/**
 * The device suite's runner.
 *
 * The sample calendar follows the real date in the app. Every device test names
 * exact dates (Monday, May 18 and the days around it), so the runner pins the
 * sample to that frozen moment before the application, and with it the
 * container's fixture repository, is created. Instrumentation.onCreate runs
 * ahead of Application.onCreate.
 */
class CalinoTestRunner : AndroidJUnitRunner() {
    override fun onCreate(arguments: Bundle?) {
        SampleClock.frozen = true
        super.onCreate(arguments)
    }
}
