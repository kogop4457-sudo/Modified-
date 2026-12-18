package com.example.license

/**
 * Google Sheet + Apps Script license backend.
 *
 * After deploying Code.gs as a Web App, paste its /exec URL below.
 * Example format: https://script.google.com/macros/s/DEPLOYMENT_ID/exec
 */
object RemoteLicenseConfig {
  private const val SHEET_LICENSE_WEB_APP_URL =
    "https://script.google.com/macros/s/AKfycbylH35tywpxjg8S1srlk3Cz7arOWD1r9UdtgbrPYWfj8JmM6XvxF3So_zIjUhMc4JJplA/exec"

  @Volatile private var remoteUpdateRequired: Boolean = false

  fun resolveSheetLicenseEndpoint(): String = SHEET_LICENSE_WEB_APP_URL.trim()

  // Retained for legacy callers; update-policy checks are currently separate.
  fun resolveKeyEndpoint(): String = resolveSheetLicenseEndpoint()

  fun resolveUpdateManifestEndpoint(): String = resolveKeyEndpoint()

  fun isUpdateBlocked(): Boolean = remoteUpdateRequired

  fun setUpdateBlocked(blocked: Boolean) {
    remoteUpdateRequired = blocked
  }
}
