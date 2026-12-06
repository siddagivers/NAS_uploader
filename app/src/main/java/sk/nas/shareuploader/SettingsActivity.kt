package sk.nas.shareuploader

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile

class SettingsActivity : Activity() {
    private lateinit var host: EditText
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var domain: EditText
    private lateinit var share: EditText
    private lateinit var folder: EditText
    private lateinit var baseUrl: EditText
    private lateinit var downloadFolderText: TextView
    private lateinit var downloadFolderButton: Button
    private lateinit var testText: TextView
    private lateinit var testProgress: ProgressBar
    private lateinit var testButton: Button
    private lateinit var saveButton: Button
    private lateinit var original: NasSettings
    private var downloadFolderUri: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        host = findViewById(R.id.edtHost)
        username = findViewById(R.id.edtUsername)
        password = findViewById(R.id.edtPassword)
        domain = findViewById(R.id.edtDomain)
        share = findViewById(R.id.edtShare)
        folder = findViewById(R.id.edtFolder)
        baseUrl = findViewById(R.id.edtBaseUrl)
        downloadFolderText = findViewById(R.id.txtDownloadFolder)
        downloadFolderButton = findViewById(R.id.btnChooseDownloadFolder)
        testText = findViewById(R.id.txtTest)
        testProgress = findViewById(R.id.testProgress)
        testButton = findViewById(R.id.btnTest)
        saveButton = findViewById(R.id.btnSave)

        original = try { SettingsStore(this).load() } catch (e: Exception) {
            testText.text = SmbUploader.readableError(e)
            NasSettings()
        }
        host.setText(original.host)
        username.setText(original.username)
        domain.setText(original.domain)
        share.setText(original.share)
        folder.setText(original.folder)
        baseUrl.setText(original.baseUrl)
        downloadFolderUri = original.downloadFolder
        downloadFolderText.text = displayDownloadFolder(downloadFolderUri)
        saveButton.setOnClickListener { save() }
        testButton.setOnClickListener { test() }
        downloadFolderButton.setOnClickListener { chooseDownloadFolder() }
    }

    private fun fromFields(): NasSettings = NasSettings(
        host = host.text.toString().trim(),
        username = username.text.toString().trim(),
        password = password.text.toString().takeIf { it.isNotEmpty() } ?: original.password,
        domain = domain.text.toString().trim(),
        share = share.text.toString().trim(),
        folder = folder.text.toString().trim().replace('/', '\\').trim('\\'),
        baseUrl = baseUrl.text.toString().trim(),
        downloadFolder = downloadFolderUri
    )

    private fun save() {
        val value = fromFields()
        value.validate()?.let { testText.text = it; return }
        try {
            SettingsStore(this).save(value)
            setResult(RESULT_OK)
            finish()
        } catch (e: Exception) {
            testText.text = SmbUploader.readableError(e)
        }
    }

    private fun test() {
        val value = fromFields()
        value.validate()?.let { testText.text = it; return }
        testButton.isEnabled = false
        saveButton.isEnabled = false
        testText.text = "Connecting to NAS…"
        testProgress.visibility = View.VISIBLE
        Thread {
            val message = try { SmbUploader(this).testConnection(value) }
                catch (e: Exception) { "Connection failed: ${SmbUploader.readableError(e)}" }
            runOnUiThread {
                testProgress.visibility = View.GONE
                testButton.isEnabled = true
                saveButton.isEnabled = true
                testText.text = message
            }
        }.start()
    }

    private fun chooseDownloadFolder() {
        val picker = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        if (downloadFolderUri.isNotBlank()) {
            runCatching {
                picker.putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse(downloadFolderUri))
            }
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(picker, REQUEST_DOWNLOAD_FOLDER)
        } catch (e: Exception) {
            testText.text = "Cannot open the folder picker: ${SmbUploader.readableError(e)}"
        }
    }

    @Deprecated("System folder picker returns through the Activity result callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_DOWNLOAD_FOLDER || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { contentResolver.takePersistableUriPermission(uri, flags) }
            .onFailure { testText.text = "Folder was selected, but Android could not remember it permanently: ${SmbUploader.readableError(it)}" }
        downloadFolderUri = uri.toString()
        downloadFolderText.text = displayDownloadFolder(downloadFolderUri)
        testText.text = "Tap Save settings to use this download folder."
    }

    private fun displayDownloadFolder(value: String): String {
        if (value.isBlank()) return "Not selected"
        val name = runCatching { DocumentFile.fromTreeUri(this, Uri.parse(value))?.name }.getOrNull()
        return if (name.isNullOrBlank()) value else name + "\n" + value
    }

    companion object {
        private const val REQUEST_DOWNLOAD_FOLDER = 412
    }
}
