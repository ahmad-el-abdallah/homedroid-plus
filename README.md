<div align="center">

<img src="docs/logo/homedroid-mark-512.png" width="96" alt="Homedroid Plus icon">

# Homedroid Plus

**Turn an old Android phone into a home server, with a Debian shell and a safe side-by-side install.**

[![Release](https://img.shields.io/github/v/release/ahmad-el-abdallah/homedroid-plus?label=release)](https://github.com/ahmad-el-abdallah/homedroid-plus/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3ddc84)
![arm64](https://img.shields.io/badge/CPU-arm64-informational)
![Root optional](https://img.shields.io/badge/root-optional-orange)

[**Download the APK**](https://github.com/ahmad-el-abdallah/homedroid-plus/releases/latest/download/Homedroid-Plus-2.0.1.1-arm64-v8a.apk) ·
[Releases](https://github.com/ahmad-el-abdallah/homedroid-plus/releases) ·
[Upstream README](docs/upstream/README.md)

<img src="docs/screenshots/plus-terminal-shells.png" width="900" alt="Homedroid Plus web dashboard: Terminal and SSH page with Phone shell, Alpine Linux and Debian">

</div>

> **Unofficial fork.** Homedroid Plus is a modified version of [Homedroid](https://github.com/sudiptacmd/homedroid)
> by Sudipta Goswami (GPL-3.0). It is **not affiliated with or endorsed by** the original project. All the credit for the
> app, the module catalog and the native runtime belongs to the original author; this fork adds the changes listed below.

## What Homedroid Plus is

One APK, no Termux. It runs a web dashboard on your phone (port 8800) and manages self-hosted **modules**
(25 in the catalog: Jellyfin, Radarr, qBittorrent, Home Assistant, Immich, Vaultwarden…) inside a Linux userland that runs
through proot. It works on **rooted and unrooted** phones. Root only unlocks a few extra features.

## What this fork adds

| Change | What it does |
|---|---|
| **Debian shell** | A third shell next to *Phone shell* and *Alpine Linux*: the official Debian image (bookworm-slim, pinned by digest) installed on first use. In the dashboard choose **Terminal & SSH → Debian**. Over SSH type `debian`, or `ssh -t phone debian apt update`. Works without root. |
| **Installs beside the original** | The app id is `dev.homedroid.plus` and the name is *Homedroid Plus*, so it installs next to the official Homedroid and never replaces it or touches its data. |
| **Own update channel** | The in-app updater looks at *this* repository's releases, not upstream's, so it never offers you the wrong APK. |
| **Magisk on more ROMs** | Root features now also find `su` in `/system_ext/bin/su`, where Magisk puts it on some ROMs (for example the RedMagic 5G). |
| **Dev build option** | `-Pvariant=dev` builds a separate "Homedroid Dev" app (`dev.homedroid.dev`) for testing. |

<p align="center">
  <img src="docs/screenshots/plus-debian-install.png" width="720" alt="Install Debian prompt in the Homedroid Plus dashboard">
</p>

## Download and install

1. Download the APK: **[Homedroid-Plus-2.0.1.1-arm64-v8a.apk](https://github.com/ahmad-el-abdallah/homedroid-plus/releases/latest/download/Homedroid-Plus-2.0.1.1-arm64-v8a.apk)**
   (and `SHA256SUMS` from the [release page](https://github.com/ahmad-el-abdallah/homedroid-plus/releases/latest) to check it).
2. On the phone, allow installing apps from your browser or file manager, then open the APK.
3. Open **Homedroid Plus**, start the server, and note the dashboard password shown in the app.
4. From a computer on the same Wi-Fi, open `http://<phone-ip>:8800`.

**Requirements:** Android 8.0 or newer, an **arm64** phone (most phones since 2017), free storage for the modules you install (Jellyfin alone is about 400 MB). 32-bit and x86 phones are not supported in this release.

> **Signing note:** releases are signed with a debug-key certificate, not a private release key. That is fine for
> sideloading, and updates install over earlier Homedroid Plus releases, but Android may show an "unknown developer" warning
> and Play Protect may ask you to scan the app.

## Works with or without root

Homedroid Plus **never roots your phone**. Everything below works on any phone unless it says *Root*.

| Feature | No root | Root |
|---|:---:|:---:|
| Web dashboard, phone app, module catalog (Jellyfin, Radarr, Home Assistant, Immich, Vaultwarden…) | ✅ | ✅ |
| Debian, Alpine and phone shells, SSH and SFTP | ✅ | ✅ |
| Tunnels (Cloudflare), Tailscale, Caddy domains, backups, routines, cluster | ✅ | ✅ |
| Keep modules alive (stops Android's phantom-process limit killing them) | – | ✅ |
| Standard ports 80 / 443 / 53 | – | ✅ |
| Wi-Fi repeater without a proxy | – | ✅ |
| Mount USB disks (ext4, exFAT, NTFS, F2FS) | – | ✅ |
| CPU power profile | – | ✅ |
| Scheduled reboot | – | ✅ |
| Run modules in a real chroot instead of proot (experimental) | – | ✅ |

Root features live under **Root features** in the dashboard. They are all **off by default**, each changes only what it
describes, and each is undone when you turn it off. Without root the page simply shows that root isn't available, and the
rest of the app is unaffected. If you use Magisk, grant the app access in **Magisk → Superuser** (some Magisk versions
don't show the popup, and you have to add the app there by hand).

**What has been tested:** the code passes the project's JVM unit tests, 535 Node tests and lint, and this fork was run on one **rooted RedMagic 5G (Android 11)**, where Jellyfin, Radarr, qBittorrent, Prowlarr, the Debian shell
and the root grant all worked. Behaviour on unrooted phones is the original Homedroid's, and the Debian shell uses the same
proot runtime as Alpine, but this release was not re-tested on an unrooted device.

## Screenshots

The images below are from the original Homedroid (same dashboard and phone UI); the two images above show what Plus adds.

<p align="center">
  <img src="docs/screenshots/dashboard-overview-dark.png" width="440" alt="Dashboard overview with server health">
  <img src="docs/screenshots/dashboard-modules-dark.png" width="440" alt="Module catalog">
</p>
<p align="center">
  <img src="docs/screenshots/phone-main.png" width="190" alt="Phone overview">
  <img src="docs/screenshots/phone-apps.png" width="190" alt="App library">
  <img src="docs/screenshots/phone-settings.png" width="190" alt="Settings">
</p>

## Build it yourself

```sh
git clone https://github.com/ahmad-el-abdallah/homedroid-plus.git
cd homedroid-plus
source tools/dev.sh                       # local JDK 21 + Android SDK
./gradlew :app:assembleRelease            # Homedroid Plus (dev.homedroid.plus)
./gradlew :app:assembleDebug -Pvariant=dev   # a separate "Homedroid Dev" test build
node --test tests/*.test.cjs              # dashboard / catalog tests
./gradlew testDebugUnitTest compileDebugKotlin lintDebug
```

The native binaries (proot, Caddy, cloudflared, Tailscale, sshd, FFmpeg) are **not** built by a plain `assembleRelease`:
they come from the original Homedroid 2.0.1 APK (built from `native/`). Put its `lib/arm64-v8a/*.so` files in
`app/src/main/jniLibs/arm64-v8a/`, as described in `AGENTS.md` and `docs/`. The released APK already contains them.

## Credits and license

- **Homedroid** by [Sudipta Goswami](https://github.com/sudiptacmd/homedroid) and contributors, which this fork is built on.
- Debian image: the official Docker Hub `debian` image. Other third-party components: see [THIRD_PARTY.md](THIRD_PARTY.md).
- Licensed under the **GNU GPL v3.0** ([LICENSE](LICENSE)). If you distribute a modified version, you must also make
  its source available under the same license.

Homedroid Plus is provided as is, with no warranty. Rooting a phone and running a server on it is at your own risk.
