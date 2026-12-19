package app.paralino.core.provider

abstract class ICrashReportingLogr: SystemLogr() {
    open fun start(configDsn: String?) {}
}
