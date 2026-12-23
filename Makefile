# Makefile of the Digitale Barrierefreiheit app (Android + iOS).
#
# 'make help' is the default target. Every target carries a '##'
# description, which the help target prints. Options are make variables
# and can be overridden on the command line (make VAR=value target).

.DEFAULT_GOAL := help
MAKEFLAGS += --no-print-directory

ANDROID_DIR := android
GRADLE := cd $(ANDROID_DIR) && ./gradlew
ANDROID_APP_ID := org.digitale_barrierefreiheit.mobile.app
ANDROID_MIN_SDK := 26
ANDROID_AVD ?=
ANDROID_TABLET_AVD ?=

IOS_DIR := ios
IOS_PROJECT := $(IOS_DIR)/DigitaleBarrierefreiheit.xcodeproj
IOS_SCHEME := DigitaleBarrierefreiheit
IOS_MIN_VERSION := 18
IOS_SIMULATOR ?=
IOS_TABLET_SIMULATOR ?=
IOS_FIND_SIMULATOR := sh $(IOS_DIR)/scripts/find-simulator.sh $(IOS_MIN_VERSION)
IOS_PHONE := $$($(IOS_FIND_SIMULATOR) iPhone "iPhone 17" "$(IOS_SIMULATOR)")
IOS_TABLET := $$($(IOS_FIND_SIMULATOR) iPad "iPad Pro 13-inch (M5)" "$(IOS_TABLET_SIMULATOR)")
IOS_RUN_NAME = $$(xcrun simctl list devices | sed -n 's/^ *\(.*\) ($(IOS_RUN_DEVICE)) .*/\1/p')
IOS_DERIVED_DATA ?= build/ios
IOS_APP := $(IOS_DERIVED_DATA)/Build/Products/Debug-iphonesimulator/$(IOS_SCHEME).app
BUNDLE_ID := org.digitale-barrierefreiheit.mobile.app
XCODEBUILD := xcodebuild -project $(IOS_PROJECT) -scheme $(IOS_SCHEME) \
	-destination "platform=iOS Simulator,id=$$device" \
	-derivedDataPath $(IOS_DERIVED_DATA)
XCODEBUILD_NO_DESTINATION := 70
EXPLAIN_NO_DESTINATION := || { status=$$?; \
	if [ $$status -eq $(XCODEBUILD_NO_DESTINATION) ]; then \
		echo "Xcode does not accept this simulator. After an update of Xcode, its own version of iOS is often missing." >&2; \
		echo "Install it with: xcodebuild -downloadPlatform iOS" >&2; \
	fi; \
	exit $$status; }

ANDROID_STUDIO_JDK := /Applications/Android Studio.app/Contents/jbr/Contents/Home
ANDROID_HOME ?= $(HOME)/Library/Android/sdk
export ANDROID_HOME
JAVA_ADEQUATE := $(shell test -x "$(JAVA_HOME)/bin/java" && "$(JAVA_HOME)/bin/java" -version 2>&1 | sed -nE 's/.*"([0-9]+)(\.[0-9]+)*".*/\1/p' | head -n 1 | awk '{ if ($$1 + 0 >= 17) print "yes"; else print "no" }')
JAVA_FALLBACK_OK := $(shell test -d "$(ANDROID_STUDIO_JDK)/bin" && echo yes)
ifneq ($(JAVA_ADEQUATE),yes)
ifneq ($(JAVA_FALLBACK_OK),)
JAVA_HOME := $(ANDROID_STUDIO_JDK)
endif
endif
export JAVA_HOME

ADB := $(ANDROID_HOME)/platform-tools/adb
EMULATOR := $(ANDROID_HOME)/emulator/emulator

.PHONY: help all build test ci run clean ios-open \
	android-library android-build android-test android-coverage \
	android-run android-run-tablet android-run-device android-reset \
	ios-library ios-build ios-test ios-coverage ios-run ios-run-tablet ios-reset \
	ios-run-device ios-ensure-booted

help: ## show this help (default target)
	@echo "Digitale Barrierefreiheit - make targets"
	@echo ""
	@grep -E '^[a-zA-Z0-9_-]+:.*## ' $(MAKEFILE_LIST) \
		| awk 'BEGIN {FS = ":.*## "} {printf "  make %-18s %s\n", $$1, $$2}' \
		| sort
	@echo ""
	@echo "Options: IOS_SIMULATOR=<name>  IOS_TABLET_SIMULATOR=<name>"
	@echo "         IOS_DERIVED_DATA=<path>  JAVA_HOME=<path>"
	@echo "         ANDROID_AVD=<name>  ANDROID_TABLET_AVD=<name>"

all: build ## build both platforms (alias for build)

build: ## build both platforms in parallel
	+@$(MAKE) -j2 android-build ios-build

test: ## run the test suites of both platforms
	+@$(MAKE) -j2 android-test ios-test

ci: ## run the exact CI command set (tests + coverage, both platforms)
	+@$(MAKE) -j2 android-coverage ios-coverage

run: ios-run ## start the iOS app in the simulator (alias for ios-run)

clean: ## remove all build products of both platforms
	@$(GRADLE) clean
	@rm -rf $(IOS_DERIVED_DATA) $(ANDROID_DIR)/libraries

android-library: ## fetch and build the newest InCL library for the Android app
	@sh $(ANDROID_DIR)/scripts/update-library.sh

android-build: android-library ## build the Android app (Debug APK)
	@$(GRADLE) assembleDebug

android-test: android-library ## run the Android unit tests (Debug variant)
	@$(GRADLE) testDebugUnitTest

android-coverage: android-library ## run all Android test variants + JaCoCo report (CI)
	@$(GRADLE) test jacocoTestReport

android-run: ## build and start the app in the Android phone emulator
	@$(MAKE) --no-print-directory android-run-device ANDROID_RUN_MODE=phone ANDROID_RUN_OVERRIDE='$(ANDROID_AVD)'

android-run-tablet: ## build and start the app in the Android tablet emulator
	@$(MAKE) --no-print-directory android-run-device ANDROID_RUN_MODE=tablet ANDROID_RUN_OVERRIDE='$(ANDROID_TABLET_AVD)'

android-run-device: android-library
	@test -x $(EMULATOR) || { echo "Android SDK not found at '$(ANDROID_HOME)'." >&2; exit 1; }
	@avd='$(ANDROID_RUN_OVERRIDE)'; \
	mode='$(ANDROID_RUN_MODE)'; \
	if [ -z "$$avd" ]; then \
		best_api=0; \
		for ini in "$$HOME/.android/avd"/*.ini; do \
			[ -f "$$ini" ] || continue; \
			name=$$(basename "$$ini" .ini); \
			api=$$(grep -m1 '^target=' "$$ini" 2>/dev/null | cut -d= -f2); \
			api=$${api#android-}; \
			case "$$api" in ''|*[!0-9]*) continue;; esac; \
			profile=$$(grep -m1 '^hw.device.name=' "$$HOME/.android/avd/$$name.avd/config.ini" 2>/dev/null | cut -d= -f2); \
			is_tablet=$$(echo "$$profile" | grep -Eqi 'tablet|nexus[ _-]?(7|10)$$' && echo yes || echo no); \
			if [ "$$mode" = tablet ] && [ "$$is_tablet" = no ]; then continue; fi; \
			if [ "$$mode" = phone ] && [ "$$is_tablet" = yes ]; then continue; fi; \
			if [ "$$api" -ge $(ANDROID_MIN_SDK) ] && [ "$$api" -gt "$$best_api" ]; then \
				best_api=$$api; \
				avd=$$name; \
			fi; \
		done; \
		if [ -z "$$avd" ]; then \
			if [ "$$mode" = tablet ]; then \
				echo "No Android tablet AVD found. Create one (arm64 image, tablet profile) or set ANDROID_TABLET_AVD=<name>." >&2; \
			else \
				echo "No usable Android AVD found (API >= $(ANDROID_MIN_SDK)). Set ANDROID_AVD=<name> to choose one." >&2; \
			fi; \
			exit 1; \
		fi; \
		if [ "$$mode" = tablet ]; then \
			echo "ANDROID_TABLET_AVD is not set - using '$$avd' (API $$best_api)."; \
		else \
			echo "ANDROID_AVD is not set - using '$$avd' (API $$best_api)."; \
		fi; \
	fi; \
	if ! $(ADB) get-state >/dev/null 2>&1; then \
		echo "Starting emulator '$$avd' (this can take a few minutes)..."; \
		$(EMULATOR) -avd "$$avd" -no-boot-anim -no-snapshot-save >/dev/null 2>&1 & \
		emulator_pid=$$!; \
		for attempt in $$(seq 1 100); do \
			if ! kill -0 $$emulator_pid 2>/dev/null; then \
				echo "The emulator process exited during startup." >&2; \
				exit 1; \
			fi; \
		if $(ADB) get-state >/dev/null 2>&1; then \
				break; \
			fi; \
			sleep 3; \
		done; \
	fi; \
	for attempt in $$(seq 1 40); do \
		if $(ADB) shell getprop sys.boot_completed 2>/dev/null | grep -q '^1$$'; then \
			break; \
		fi; \
		sleep 3; \
	done; \
	if ! $(ADB) shell getprop sys.boot_completed 2>/dev/null | grep -q '^1$$'; then \
		echo "The emulator did not finish booting in time." >&2; \
		exit 1; \
	fi; \
	$(ADB) wait-for-device; \
	$(GRADLE) installDebug; \
	$(ADB) shell am start -n $(ANDROID_APP_ID)/.MainActivity; \
	device_model=$$($(ADB) shell getprop ro.product.model | tr -d '\r'); \
	echo "App installed and started on '$$device_model' (AVD: $$avd)."

android-reset: ## remove the app from the Android emulator (fresh start with android-run)
	@test -x $(ADB) || { echo "Android SDK not found at '$(ANDROID_HOME)'." >&2; exit 1; }
	@if ! $(ADB) get-state >/dev/null 2>&1; then \
		echo "No emulator is running - nothing to reset. A fresh 'make android-run' boots a clean emulator."; \
	else \
		$(ADB) uninstall $(ANDROID_APP_ID) 2>/dev/null || echo "The app was not installed on the emulator."; \
		echo "App removed. Start it with: make android-run"; \
	fi

ios-library: ## let the iOS app take the newest InCL library
	@sh $(IOS_DIR)/scripts/update-library.sh

ios-build: ios-library ## build the iOS app for the simulator (Debug)
	@device=$(or $(IOS_RUN_DEVICE),$(IOS_PHONE)) && $(XCODEBUILD) build $(EXPLAIN_NO_DESTINATION)

ios-test: ios-library ## run the iOS unit + UI test suites in the simulator
	@device=$(IOS_PHONE) && $(XCODEBUILD) test $(EXPLAIN_NO_DESTINATION)

ios-coverage: ios-library ## run the iOS tests with code coverage (CI)
	@device=$(IOS_PHONE) && $(XCODEBUILD) -enableCodeCoverage YES test $(EXPLAIN_NO_DESTINATION)

ios-run: ## build and start the app in the iOS phone simulator
	@device=$(IOS_PHONE) && $(MAKE) --no-print-directory ios-run-device IOS_RUN_DEVICE="$$device"

ios-run-tablet: ## build and start the app in the iOS iPad simulator
	@device=$(IOS_TABLET) && $(MAKE) --no-print-directory ios-run-device IOS_RUN_DEVICE="$$device"

ios-run-device: ios-build ios-ensure-booted
	@xcrun simctl install "$(IOS_RUN_DEVICE)" "$(IOS_APP)"
	@xcrun simctl launch "$(IOS_RUN_DEVICE)" "$(BUNDLE_ID)"
	@echo "App started on '$(IOS_RUN_NAME)' (bundle id $(BUNDLE_ID))."

ios-ensure-booted:
	@if xcrun simctl list devices | grep -F "($(IOS_RUN_DEVICE)) (" | grep -q "(Booted)"; then \
		echo "Simulator '$(IOS_RUN_NAME)' is already booted."; \
	else \
		echo "Starting simulator '$(IOS_RUN_NAME)' (the first start can take a minute)..."; \
		xcrun simctl boot "$(IOS_RUN_DEVICE)"; \
		for attempt in 1 2 3 4 5 6 7 8 9 10; do \
			if xcrun simctl list devices | grep -F "($(IOS_RUN_DEVICE)) (" | grep -q "(Booted)"; then break; fi; \
			sleep 5; \
		done; \
	fi
	@if ! xcrun simctl list devices | grep -F "($(IOS_RUN_DEVICE)) (" | grep -q "(Booted)"; then \
		echo "Simulator '$(IOS_RUN_NAME)' did not finish booting. Check the simulator runtime in Xcode." >&2; \
		exit 1; \
	fi
	@if open -a Simulator 2>/dev/null; then \
		osascript -e 'tell application "Simulator" to activate' 2>/dev/null || true; \
	else \
		open -b com.apple.dt.Devices 2>/dev/null || true; \
		osascript -e 'tell application "DeviceHub" to activate' 2>/dev/null || true; \
	fi
	@if xcrun simctl list devices | grep "(Booted)" | grep -Fv "($(IOS_RUN_DEVICE)) (" | grep -q "(Booted)"; then \
		echo "Other simulators are also booted - if the window shows a different device, select '$(IOS_RUN_NAME)' in its device list."; \
	fi

ios-reset: ## remove the app from the phone and tablet simulator (fresh start with ios-run)
	@device=$(IOS_PHONE) && xcrun simctl uninstall "$$device" "$(BUNDLE_ID)" 2>/dev/null \
		|| echo "The app was not installed on the phone simulator."
	@device=$(IOS_TABLET) && xcrun simctl uninstall "$$device" "$(BUNDLE_ID)" 2>/dev/null \
		|| echo "The app was not installed on the tablet simulator."
	@echo "App removed. Start it with: make ios-run or make ios-run-tablet"

ios-open: ios-library ## open the iOS project in Xcode
	@open $(IOS_PROJECT)