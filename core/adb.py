"""Small adb helpers for things Appium does not expose (process IDs, system dialogs)."""

import subprocess


def shell(device, *args, check=True):
    """Runs `adb -s <device> shell <args>` and returns its output."""
    command = ["adb", "-s", device, "shell", *args]
    return subprocess.run(command, capture_output=True, text=True, check=check).stdout.strip()


def app_pid(device, package):
    """The app's process ID, or "" if it is not running.

    After a crash Android often restarts the app at once, so the app state can be
    "running" again within half a second. A new PID is the reliable sign of a crash.
    """
    return shell(device, "pidof", package, check=False)


def crash_dialog_shown(device, package):
    """True if Android's "<app> keeps stopping" dialog is on screen for this app.

    While this dialog is open, the crashed process waits and keeps its PID.
    """
    windows = shell(device, "dumpsys", "window", "windows", check=False)
    return f"Application Error: {package}" in windows


def close_system_dialogs(device):
    """Closes system dialogs, including crash dialogs, so they cannot block the next test."""
    shell(device, "am", "broadcast", "-a", "android.intent.action.CLOSE_SYSTEM_DIALOGS", check=False)
