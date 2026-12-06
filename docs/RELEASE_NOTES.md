NAS Uploader v1.3.0 (version code 7)

Adds live transfer speed and estimated remaining time to upload and download
status. The NAS file browser now lists files newest-modified first. Tap a file
to open it as before; long-press a file to download it to a folder chosen in
Settings. The download folder uses Android's Storage Access Framework, so the
app does not request all-files storage permission.

Uses the existing persistent-signing workflow and pinned certificate. Older
debug-signed installations still require a one-time reinstall; record NAS settings
and credentials first. Persistent release installations can update in place.

CI runs unit tests, release lint and APK assembly. The release workflow verifies
the signing identity, APK signature, package/version and non-debuggable status,
and publishes checksums. NAS/device integration is not tested by CI.
