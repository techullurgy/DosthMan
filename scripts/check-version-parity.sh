#!/usr/bin/env bash
# Fails if the Amper settings (base.module-template.yaml) or the Gradle wrapper drift from
# libs.versions.toml, the file the Gradle build reads. Run from the repository root.
set -euo pipefail

catalog=libs.versions.toml
template=base.module-template.yaml
wrapper=gradle/wrapper/gradle-wrapper.properties

catalog_value() { # $1 = key in [versions]
  sed -n 's/^'"$1"' = "\(.*\)"$/\1/p' "$catalog" | head -n1
}
template_value() { # $1 = key under settings (first match)
  sed -n 's/^ *'"$1"': \(.*\)$/\1/p' "$template" | head -n1
}

fail=0
check() { # $1 = name, $2 = catalog value, $3 = other value
  if [ "$2" = "$3" ]; then
    echo "ok   $1 = $2"
  else
    echo "FAIL $1: libs.versions.toml has '$2', other source has '$3'"
    fail=1
  fi
}

check "kotlin"              "$(catalog_value kotlin)"                    "$(template_value version)"
# Amper only takes an integer compileSdk, so compare the major level; Gradle also sets minorApiLevel from the catalog.
check "compileSdk (major)"  "$(catalog_value android-compile-sdk | cut -d. -f1)" "$(template_value compileSdk)"
check "minSdk"              "$(catalog_value android-min-sdk)"           "$(template_value minSdk)"
check "gradle wrapper"      "$(catalog_value gradle)"                    "$(sed -n 's#.*gradle-\(.*\)-bin.zip#\1#p' "$wrapper")"

exit $fail
