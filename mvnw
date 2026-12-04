#!/bin/sh
# Maven Wrapper POSIX launch script (delegates to system mvn if wrapper jar is absent)
if command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
fi
echo "Error: Maven (mvn) not found in PATH." >&2
exit 1
