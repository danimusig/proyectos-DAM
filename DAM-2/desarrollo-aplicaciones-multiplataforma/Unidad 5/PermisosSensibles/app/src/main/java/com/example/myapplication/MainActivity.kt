package com.example.myapplication

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var imagenSelfie: ImageView
    private var uriFotoTemporal: Uri? = null
    private var uriFotoMostrada: Uri? = null

    private val lanzadorPermisoCamara =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) {
                abrirCamara()
            } else {
                Toast.makeText(this, R.string.permission_denied_message, Toast.LENGTH_LONG).show()
            }
        }

    private val lanzadorCamara =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { guardada ->
            if (guardada && uriFotoTemporal != null) {
                uriFotoMostrada = uriFotoTemporal
                imagenSelfie.setImageURI(null)
                imagenSelfie.setImageURI(uriFotoMostrada)
            }
            uriFotoTemporal = null
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, margenes ->
            val barrasSistema = margenes.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barrasSistema.left, barrasSistema.top, barrasSistema.right, barrasSistema.bottom)
            margenes
        }

        imagenSelfie = findViewById(R.id.ivPhoto)
        val botonCamara = findViewById<MaterialButton>(R.id.btnCamera)

        if (savedInstanceState != null) {
            uriFotoTemporal = savedInstanceState.getParcelable("uri_temporal", Uri::class.java)
            uriFotoMostrada = savedInstanceState.getParcelable("uri_mostrada", Uri::class.java)
            if (uriFotoMostrada != null) {
                imagenSelfie.setImageURI(uriFotoMostrada)
            }
        }

        botonCamara.setOnClickListener {
            comprobarYAbrirCamara()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable("uri_temporal", uriFotoTemporal)
        outState.putParcelable("uri_mostrada", uriFotoMostrada)
    }

    private fun comprobarYAbrirCamara() {
        val permisoCamara = Manifest.permission.CAMERA
        if (ContextCompat.checkSelfPermission(this, permisoCamara) == PackageManager.PERMISSION_GRANTED) {
            abrirCamara()
        } else if (ActivityCompat.shouldShowRequestPermissionRationale(this, permisoCamara)) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.camera_rationale_title)
                .setMessage(R.string.camera_rationale_message)
                .setPositiveButton(R.string.camera_rationale_accept) { _, _ ->
                    lanzadorPermisoCamara.launch(permisoCamara)
                }
                .setNegativeButton(R.string.camera_rationale_cancel, null)
                .show()
        } else {
            lanzadorPermisoCamara.launch(permisoCamara)
        }
    }

    private fun abrirCamara() {
        try {
            val archivoFoto = File.createTempFile("selfie_", ".jpg", externalCacheDir ?: cacheDir)
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", archivoFoto)
            uriFotoTemporal = uri
            lanzadorCamara.launch(uri)
        } catch (_: IOException) {
            Toast.makeText(this, R.string.cache_file_error, Toast.LENGTH_LONG).show()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.camera_unavailable, Toast.LENGTH_LONG).show()
        }
    }
}
