#!/usr/bin/env bash
# NOVA MUSIC - portable build toolchain for Termux/PRoot aarch64.
# Everything is installed under .toolchain/ and never touches system packages.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TC="$ROOT/.toolchain"
CACHE="$TC/cache"
mkdir -p "$TC" "$CACHE"

log() { printf '\n[nova-toolchain] %s\n' "$*"; }

download() {
  local url="$1" out="$2"
  if [ -s "$out" ]; then
    log "cached $(basename "$out")"
    return
  fi
  log "downloading $(basename "$out")"
  curl -fL --retry 3 --connect-timeout 20 -o "$out.part" "$url"
  mv "$out.part" "$out"
}

# ---------------------------------------------------------------------------
# JDK 21 (Temurin, aarch64)
# ---------------------------------------------------------------------------
if [ ! -x "$TC/jdk/bin/java" ]; then
  download "https://api.adoptium.net/v3/binary/latest/21/ga/linux/aarch64/jdk/hotspot/normal/eclipse" "$CACHE/jdk21.tar.gz"
  log "extracting JDK"
  rm -rf "$TC/jdk-tmp"
  mkdir -p "$TC/jdk-tmp"
  tar -xzf "$CACHE/jdk21.tar.gz" -C "$TC/jdk-tmp"
  mv "$TC"/jdk-tmp/jdk-* "$TC/jdk"
  rmdir "$TC/jdk-tmp"
fi

# ---------------------------------------------------------------------------
# Gradle 8.10.2
# ---------------------------------------------------------------------------
if [ ! -x "$TC/gradle/bin/gradle" ]; then
  download "https://services.gradle.org/distributions/gradle-8.10.2-bin.zip" "$CACHE/gradle.zip"
  log "extracting Gradle"
  rm -rf "$TC/gradle-tmp"
  unzip -q "$CACHE/gradle.zip" -d "$TC/gradle-tmp"
  mv "$TC/gradle-tmp/gradle-8.10.2" "$TC/gradle"
  rmdir "$TC/gradle-tmp"
fi

# ---------------------------------------------------------------------------
# Android SDK: platform 35 + build-tools 35 (aapt2 replaced with Termux arm64)
# ---------------------------------------------------------------------------
SDK="$TC/android-sdk"
mkdir -p "$SDK/platforms" "$SDK/build-tools" "$SDK/licenses"

if [ ! -f "$SDK/platforms/android-35/android.jar" ]; then
  download "https://dl.google.com/android/repository/platform-35_r02.zip" "$CACHE/platform-35.zip"
  log "extracting Android platform 35"
  rm -rf "$TC/platform-tmp"
  unzip -q "$CACHE/platform-35.zip" -d "$TC/platform-tmp"
  first="$(find "$TC/platform-tmp" -mindepth 1 -maxdepth 1 -type d | head -1)"
  mv "$first" "$SDK/platforms/android-35"
  rmdir "$TC/platform-tmp"
fi

if [ ! -f "$SDK/build-tools/35.0.0/source.properties" ]; then
  download "https://dl.google.com/android/repository/build-tools_r35_linux.zip" "$CACHE/build-tools-35.zip"
  log "extracting build-tools 35"
  rm -rf "$TC/buildtools-tmp"
  unzip -q "$CACHE/build-tools-35.zip" -d "$TC/buildtools-tmp"
  first="$(find "$TC/buildtools-tmp" -mindepth 1 -maxdepth 1 -type d | head -1)"
  mv "$first" "$SDK/build-tools/35.0.0"
  rmdir "$TC/buildtools-tmp"
fi

# ---------------------------------------------------------------------------
# aapt2 for aarch64 via Termux (official AOSP build, GPL-compatible deps)
# ---------------------------------------------------------------------------
if [ ! -x "$TC/aapt2-prefix/data/data/com.termux/files/usr/bin/aapt2" ]; then
  log "installing aarch64 aapt2 from Termux packages"
  mkdir -p "$TC/aapt2-prefix" "$TC/aapt2-debs"
  AAPT2_BASE="https://packages.termux.dev/apt/termux-main"
  # aapt2 and its declared runtime dependencies
  PKGS=(
    "pool/main/a/aapt2/aapt2_16.0.0.4-4_aarch64.deb"
    "pool/main/a/abseil-cpp/abseil-cpp_20260817.0_aarch64.deb"
    "pool/main/f/fmt/fmt_1:12.2.1_aarch64.deb"
    "pool/main/libc/libc++/libc++_30_aarch64.deb"
    "pool/main/libe/libexpat/libexpat_2.11.0_aarch64.deb"
    "pool/main/libp/libpng/libpng_1.6.59_aarch64.deb"
    "pool/main/libp/libprotobuf/libprotobuf_2:36.2-1_aarch64.deb"
    "pool/main/libz/libzopfli/libzopfli_1.0.3-5_aarch64.deb"
    "pool/main/z/zlib/zlib_1.4_aarch64.deb"
  )
  for pkg in "${PKGS[@]}"; do
    name="$(basename "$pkg")"
    download "$AAPT2_BASE/$pkg" "$TC/aapt2-debs/$name"
    dpkg-deb -x "$TC/aapt2-debs/$name" "$TC/aapt2-prefix"
  done
fi
AAPT2_BIN="$TC/aapt2-prefix/data/data/com.termux/files/usr/bin/aapt2"
AAPT2_LIBS="$TC/aapt2-prefix/data/data/com.termux/files/usr/lib"
chmod +x "$AAPT2_BIN" || true
# AGP's aapt2 override path
mkdir -p "$TC/bin"
ln -sf "$AAPT2_BIN" "$TC/bin/aapt2"

# Licenses accepted locally (standard Android SDK license hash).
cat > "$SDK/licenses/android-sdk-license" <<'EOF'
8933bad161af4178b1185d1a37fbf41ea5269c55
d56f5187479451eabf01fb78af6dfcb131a6481e
24333f8a63b6825ea9c5514f83c2829b004d1fee
EOF

# local.properties (generated, never committed)
cat > "$ROOT/local.properties" <<EOF
sdk.dir=$SDK
EOF

# Environment used by scripts/build.sh and this shell.
cat > "$TC/env.sh" <<EOF
export NOVA_ROOT="$ROOT"
export JAVA_HOME="$TC/jdk"
export ANDROID_HOME="$SDK"
export ANDROID_SDK_ROOT="$SDK"
export AAPT2_BIN="$AAPT2_BIN"
export AAPT2_LIBS="$AAPT2_LIBS"
export GRADLE_USER_HOME="$TC/gradle-home"
export PATH="$TC/jdk/bin:$TC/gradle/bin:\$PATH"
export LD_LIBRARY_PATH="$AAPT2_LIBS\${LD_LIBRARY_PATH:+:\$LD_LIBRARY_PATH}"
EOF

log "toolchain ready"
# shellcheck disable=SC1091
source "$TC/env.sh"
"$JAVA_HOME/bin/java" -version 2>&1 | head -1
"$TC/gradle/bin/gradle" --version 2>/dev/null | awk '/Gradle /{print; exit}'
"$AAPT2_BIN" version
