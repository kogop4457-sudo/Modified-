package com.example.license

/**
 * Google Sheet + Apps Script license backend.
 *
 * After deploying Code.gs as a Web App, paste its /exec URL below.
 * Example format: https://script.google.com/macros/s/DEPLOYMENT_ID/exec
 */
object RemoteLicenseConfig {
  private const val SHEET_LICENSE_WEB_APP_URL =
    "PASTE_YOUR_APPS_SCRIPT_WEB_APP_URL_HERE"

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
