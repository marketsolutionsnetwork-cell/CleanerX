package testhelper

import com.cleanerx.app.common.debug.logging.Logging
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import io.mockk.unmockkAll
import org.junit.AfterClass

abstract class BaseTestInstrumentation {

    init {
        Logging.clearAll()
        Logging.install(testhelper.JUnitLogger())
        testClassName = this.javaClass.simpleName
    }

    companion object {
        private var testClassName: String? = null

        @JvmStatic
        @AfterClass
        fun onTestClassFinished() {
            unmockkAll()
            log(testClassName!!, VERBOSE) { "onTestClassFinished()" }
            Logging.clearAll()
        }
    }
}
