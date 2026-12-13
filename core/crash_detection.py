"""Detects app crashes from the device log (logcat).

Android has two kinds of crash, and each leaves its own trace in logcat:

- Java/Kotlin uncaught exception, logged by AndroidRuntime:
      E AndroidRuntime: FATAL EXCEPTION: main
      E AndroidRuntime: Process: com.example.app, PID: 1234
- Native (C/C++) crash, e.g. SIGSEGV, logged by the crash dumper (tag DEBUG):
      F DEBUG   : Cmdline: com.example.app
      F DEBUG   : pid: 1234, tid: 1234, name: example.app  >>> com.example.app <<<
  (The "Fatal signal" line from libc truncates the process name, so it is not used.)
"""


def read_new_log_lines(driver):
    """Returns the logcat lines written since the previous call (Appium keeps track)."""
    return [entry["message"] for entry in driver.get_log("logcat")]


def java_crash_lines(lines, package):
    return [line for line in lines if "AndroidRuntime" in line and f"Process: {package}," in line]


def native_crash_lines(lines, package):
    return [line for line in lines
            if f">>> {package} <<<" in line or line.rstrip().endswith(f"Cmdline: {package}")]


CRASH_FINDERS = {
    "Java": java_crash_lines,
    "native": native_crash_lines,
}
