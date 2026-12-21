package app.paralino.android.provider

import android.content.Context
import app.paralino.core.db.AppPrefs
import app.paralino.core.models.base.BackendResourceIDs
import app.paralino.core.provider.ICrashReportingLogr
import app.paralino.core.provider.LogPriority
import app.paralino.core.repo.base.AppConfigRepository
import app.paralino.core.utils.exceptions.InternalConnectionException
import app.paralino.core.utils.exceptions.MissingGroupKeyException
import app.paralino.core.utils.exceptions.RemoteConnectionException
import io.sentry.Sentry
import io.sentry.android.core.SentryAndroid
import kotlinx.coroutines.CancellationException
import java.net.ConnectException
import java.net.SocketTimeoutException

class CrashReportingLogr(
    private val context: Context,
    private val appConfig: AppConfigRepository,
    private val appPrefs: AppPrefs
): ICrashReportingLogr() {

    private var currentDsn: String? = null

    @Synchronized
    override fun start(configDsn: String?) {
        val dsn = configDsn ?: BackendResourceIDs.glitchTipDsnAndroid
        val activeDsn = if (appPrefs.errorReporting) dsn else ""
        if (activeDsn != currentDsn) {
            currentDsn = activeDsn
            Sentry.close()
            if (activeDsn.isNotEmpty()) {
                SentryAndroid.init(context) {
                    it.dsn = activeDsn
                    it.dataCollection.userInfo = false
                    it.isCollectAdditionalContext = false
                    it.isEnableUserInteractionTracing = false
                    it.isAttachScreenshot = false
                    it.isAttachViewHierarchy = false
                }
            }
        }
    }

    override fun systemLog(
        priority: LogPriority,
        tag: String?,
        message: String,
        fullOutput: String,
        t: Throwable?
    ) {
        if (!appPrefs.errorReporting) {
            return
        }

        if (priority != LogPriority.ERROR || !appConfig.logErrorsToRemote) {
            return
        }

        val exceptionAllowed = t != null
                && t !is SocketTimeoutException
                && t !is InternalConnectionException
                && t !is ConnectException
                && t !is MissingGroupKeyException
                && t !is CancellationException
                && t !is RemoteConnectionException

        if (exceptionAllowed) {
            Sentry.captureException(t)
        }
    }
}