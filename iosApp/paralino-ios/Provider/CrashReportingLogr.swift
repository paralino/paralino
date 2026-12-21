//
//  CrashReportingLogr.swift
//  paralino-ios
//
//  Created by Zelimir on 2024-11-09.
//
import shared
import Sentry

class CrashReportingLogr: ICrashReportingLogr {
    
    let canLogToRemote: Bool
    
    @MainActor private static var currentDsn: String? = nil
    
    init(canLogToRemote: Bool) {
        self.canLogToRemote = canLogToRemote
    }
    
    override func start(configDsn: String?) {
        if Thread.isMainThread {
            MainActor.assumeIsolated { Self.applyDsn(configDsn: configDsn) }
        } else {
            DispatchQueue.main.async { Self.applyDsn(configDsn: configDsn) }
        }
    }
    
    @MainActor private static func applyDsn(configDsn: String?) {
        let dsn = configDsn ?? BackendResourceIDs.shared.glitchTipDsnIOS
        let activeDsn = AppPrefs.Companion.shared.instance.errorReporting ? dsn : ""
        if activeDsn != currentDsn {
            currentDsn = activeDsn
            SentrySDK.close()
            if !activeDsn.isEmpty {
                SentrySDK.start { options in
                    options.dsn = activeDsn
                    options.sendDefaultPii = false
                    options.enableUserInteractionTracing = false
                    options.attachScreenshot = false
                    options.attachViewHierarchy = false
                    options.enableAppHangTracking = false
                    options.debug = false
                }
            }
        }
    }
    
    override func systemLog(priority: LogPriority, tag: String?, message: String, fullOutput: String, t: KotlinThrowable?) {
        guard canLogToRemote else { return }
        guard priority == LogPriority.error else { return }
        guard let error = t?.description() else { return }
        if t is InternalConnectionException
            || t is RemoteConnectionException
            || t is TimeoutException
            || t is MissingGroupKeyException
            || t is KotlinCancellationException {
            return
        }
        // manually checking for HTTPClientError since it gets mapped to a typed exception
        if t?.message?.contains("HTTPClientError") == true { return }
        
        SentrySDK.capture(error: KotlinError.generic(message: message, stackTrace: error))
    }
}
