#!/bin/bash

set -e

export NDK_HOME=$(pwd)/ndk-binaries
export PATH=$PATH:$(pwd)/ndk-binaries
export LIBPATH=$(pwd)/libs/armeabi-v7a
export NDK_TOOLCHAIN_VERSION=4.9

mkdir -p $LIBPATH

build()
{
	PW=$(pwd)
	cd $1
	make NDK=1 NDK_PATH=$NDK_HOME APP_API_LEVEL=19 CFG=debug NDK_VERBOSE=1 -j$(nproc --all) || exit 1
	cp $2 $LIBPATH && echo $2 Installed || exit 1
	cd $PW
}

RES=app/src/main/res/values/build_info.xml
generate_resources()
{
	echo '<?xml version="1.0" encoding="utf-8"?>' > $RES
	echo '<resources>' >> $RES
	echo '<string name="current_commit" translatable="false">'$COMMIT'</string>' >> $RES
	echo '<string name="update_url" translatable="false"></string>' >> $RES
	echo '<string name="deploy_branch" translatable="false">'$DEPLOY_BRANCH'</string>' >> $RES
	echo '<string name="last_commit" translatable="false">'$COMMIT'</string>' >> $RES
	echo '</resources>' >> $RES
}

if [ -d jni/src/tierhook ]; then
	build jni/src/tierhook libtierhook.so
fi

if [ -d srcsdk ]; then
	cd srcsdk/
	build main libmain.so
	build gl4es libRegal.so
	build vinterface_wrapper/client libclient.so
	build vinterface_wrapper/server libserver.so
	cd ../
fi

generate_resources

# Rebuild extras_dir.vpk from scripts/vpk so the APK always ships the current
# GamepadUI resources, and refresh the checksum used for on-device extraction.
scripts/build-vpk.sh

mkdir -p $HOME/.android
cp debug.keystore $HOME/.android

# Gradle 8.3 / AGP 8.1 need Java 17. Prefer the runner's preinstalled JDK 17
# (JAVA_HOME_17_X64), because some images export a newer JAVA_HOME that
# Gradle 8.3 cannot parse.
if [ -n "${JAVA_HOME_17_X64:-}" ] && [ -d "$JAVA_HOME_17_X64" ]; then
	export JAVA_HOME=$JAVA_HOME_17_X64
elif [ -d /usr/lib/jvm/java-17-openjdk-amd64 ]; then
	export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
fi
export ANDROID_HOME=${ANDROID_HOME:-$(pwd)/android-sdk}
export ANDROID_SDK_ROOT=$ANDROID_HOME

chmod +x gradlew
./gradlew assembleDebug --no-daemon --build-cache --parallel || exit 1

mkdir -p bin
cp app/build/outputs/apk/debug/app-debug.apk bin/srceng-debug.apk

echo -n $COMMIT > version
