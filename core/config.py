"""Reads the settings from config.ini.

A value passed on the command line wins over the file:
    behave -D device.name=emulator-5556
"""

from configparser import ConfigParser
from pathlib import Path

CONFIG_FILE = Path(__file__).resolve().parent.parent / "config.ini"
SECTION = "settings"


class Config:

    def __init__(self, overrides=None):
        parser = ConfigParser()
        if not parser.read(CONFIG_FILE, encoding="utf-8"):
            raise FileNotFoundError(f"{CONFIG_FILE} was not found")
        self._values = dict(parser[SECTION])
        # overrides = the -D key=value pairs from the behave command line
        self._overrides = dict(overrides or {})

    def get(self, key):
        # 1. A value given on the command line wins
        if key in self._overrides:
            return self._overrides[key].strip()
        # 2. Otherwise, the value from config.ini
        if key not in self._values:
            raise KeyError(f"Missing key in config.ini: {key}")
        return self._values[key].strip()   # strip() removes accidental spaces at both ends
