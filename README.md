# osmand-traffic

OsmAnd~ with a built-in **Traffic** plugin: TomTom live traffic for the overlay, the arrival time and rerouting, plus road closures from state 511 sites. For personal use only: 511 and TomTom terms do not allow redistributing their data.

Download: [GitHub releases](https://github.com/Joeviocoe/osmand-traffic/releases). The APK is for arm64, package `net.osmand.plus.traffic` ("OsmAnd~ Traffic"); it installs next to F-Droid's OsmAnd~.

## Features
- **Traffic overlay:** TomTom flow tiles (512 px, 1-minute expiry) as an online overlay in the Driving profile.
- **511 closures:** while navigating, full closures near the trip are blocked in routing on the matching road and direction, and removed when navigation ends.
  - Add states in Traffic settings → *511 closures*.
  - No key is needed (public site data). An optional developer key per state switches it to that state's API.
- **Traffic delay widget:** the jam delay on your route, shown with a red, yellow or grey icon.
  - Tap it to recalculate around jams and compare up to 3 alternatives timed by TomTom, shown in a 2D overview.
  - Tap a grey line to switch to that route.
- **ETA:** OsmAnd's arrival time is corrected with TomTom's travel time (TT badge). Voice alerts announce new closures and growing jams.
- **Navigation quality of life:**
  - the Navigation button shows the whole route at once, in 2D;
  - the Menu and Navigation buttons stay visible;
  - the overlay transparency slider can be moved with a long press;
  - POIs open with a long press while navigating.

TomTom features need your own API key and are a personal-risk use outside TomTom's free-tier terms; see *About Traffic* in the plugin settings.

## Source
`patches/osmand-traffic.patch` holds all changes to OsmAnd, as one diff against upstream commit [`a41e3a4`](https://github.com/osmandapp/OsmAnd/commit/a41e3a4adcb15055b7472dae86c3a753dbf5d684). The plugin code is in `OsmAnd/src/net/osmand/plus/plugins/traffic/`.

## Build
JDK 21 and the Android SDK are needed.

```
mkdir OsmAnd && cd OsmAnd && git init -q && git remote add origin https://github.com/osmandapp/OsmAnd.git
git fetch --depth 1 origin a41e3a4adcb15055b7472dae86c3a753dbf5d684 && git checkout -q FETCH_HEAD && cd ..
git clone --depth 1 https://github.com/osmandapp/OsmAnd-resources.git resources   # must sit next to OsmAnd/
git -C OsmAnd apply ../patches/osmand-traffic.patch
(cd OsmAnd && ./gradlew :OsmAnd:assembleAndroidFullOpenglArm64Release -x :OsmAnd-java:test)   # optimized (R8)
(cd plugin-tests && ./gradlew test)
```

- `-x :OsmAnd-java:test` skips an upstream test that fails on master.
- Without OsmAnd's publishing key, release builds are signed with the development key in `OsmAnd/keystores/`.

## Layout
| Path | What |
|---|---|
| `patches/osmand-traffic.patch` | All changes to OsmAnd (the Traffic plugin, routing hooks, UI changes). |
| `plugin-tests/` | JVM unit tests for the plugin's pure-logic files, compiled from the patched tree (`./gradlew test`). |
| `tools/push-tomtom-key.sh` | Copies a TomTom key from `.secrets/tomtom.key` to the app over adb (debug builds; the key can also be pasted in the settings). |
| `tools/tile-usage-monitor.sh` | Counts TomTom overlay tile downloads on a phone over adb. |

## Phone setup
1. Install the APK.
2. Menu → Plugins → **Traffic** → enable it.
3. In its settings:
   - paste your TomTom API key;
   - turn on *Traffic widget and alternatives*;
   - add your states under *511 closures*.
4. Configure screen → add the **Traffic delay** widget.
5. Enable the *Online maps* plugin to see the TomTom overlay (Configure map → Overlay map).
