package com.example.rastreadorgastos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FotosFragment : Fragment() {

    private lateinit var fotoDao: FotoDao
    private lateinit var fotoAdapter: FotoAdapter

    private lateinit var btnTomarFoto: Button
    private lateinit var btnSeleccionarFoto: Button
    private lateinit var cardAgregarDescripcion: MaterialCardView
    private lateinit var ivVistaPrevia: ImageView
    private lateinit var etDescripcionFoto: TextInputEditText
    private lateinit var btnGuardarFoto: Button
    private lateinit var btnCancelarFoto: Button
    private lateinit var rvGaleriaFotos: RecyclerView
    private lateinit var tvSinFotos: TextView

    private var rutaFotoTemporal: String? = null
    private var fotoTemporal: Uri? = null

    // Launcher para solicitar permisos
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false

        if (cameraGranted) {
            abrirCamara()
        } else {
            Toast.makeText(
                requireContext(),
                "Permiso de cámara denegado",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Launcher para tomar foto
    private val tomarFotoLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && fotoTemporal != null) {
            mostrarVistaPrevia(fotoTemporal!!)
        } else {
            Toast.makeText(requireContext(), "Error al capturar foto", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher para seleccionar de galería
    private val seleccionarFotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            copiarImagenADirectorioApp(uri)
        } else {
            Toast.makeText(requireContext(), "No se seleccionó ninguna foto", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_fotos, container, false)

        // Inicializar DAO
        fotoDao = FotoDao(requireContext())

        // Inicializar vistas
        inicializarVistas(view)

        // Configurar RecyclerView
        configurarRecyclerView()

        // Cargar fotos guardadas
        cargarFotos()

        // Configurar listeners
        configurarListeners()

        return view
    }

    private fun inicializarVistas(view: View) {
        btnTomarFoto = view.findViewById(R.id.btnTomarFoto)
        btnSeleccionarFoto = view.findViewById(R.id.btnSeleccionarFoto)
        cardAgregarDescripcion = view.findViewById(R.id.cardAgregarDescripcion)
        ivVistaPrevia = view.findViewById(R.id.ivVistaPrevia)
        etDescripcionFoto = view.findViewById(R.id.etDescripcionFoto)
        btnGuardarFoto = view.findViewById(R.id.btnGuardarFoto)
        btnCancelarFoto = view.findViewById(R.id.btnCancelarFoto)
        rvGaleriaFotos = view.findViewById(R.id.rvGaleriaFotos)
        tvSinFotos = view.findViewById(R.id.tvSinFotos)
    }

    private fun configurarRecyclerView() {
        fotoAdapter = FotoAdapter(emptyList())
        rvGaleriaFotos.layoutManager = GridLayoutManager(requireContext(), 2)
        rvGaleriaFotos.adapter = fotoAdapter
    }

    private fun configurarListeners() {
        btnTomarFoto.setOnClickListener {
            verificarPermisosCamara()
        }

        btnSeleccionarFoto.setOnClickListener {
            seleccionarFotoLauncher.launch("image/*")
        }

        btnGuardarFoto.setOnClickListener {
            guardarFoto()
        }

        btnCancelarFoto.setOnClickListener {
            cancelarFoto()
        }
    }

    private fun verificarPermisosCamara() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                abrirCamara()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                mostrarDialogoPermisos()
            }
            else -> {
                requestPermissionLauncher.launch(
                    arrayOf(Manifest.permission.CAMERA)
                )
            }
        }
    }

    private fun mostrarDialogoPermisos() {
        AlertDialog.Builder(requireContext())
            .setTitle("Permiso de Cámara")
            .setMessage("La aplicación necesita acceso a la cámara para tomar fotos de recibos.")
            .setPositiveButton("Aceptar") { _, _ ->
                requestPermissionLauncher.launch(
                    arrayOf(Manifest.permission.CAMERA)
                )
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun abrirCamara() {
        val photoFile = crearArchivoImagen()
        photoFile?.let {
            fotoTemporal = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                it
            )
            rutaFotoTemporal = it.absolutePath
            tomarFotoLauncher.launch(fotoTemporal)
        }
    }

    private fun crearArchivoImagen(): File? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = requireContext().getExternalFilesDir(null)
        return File.createTempFile("JPEG_${timestamp}_", ".jpg", storageDir)
    }

    private fun copiarImagenADirectorioApp(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val photoFile = crearArchivoImagen()

            if (inputStream != null && photoFile != null) {
                val outputStream = FileOutputStream(photoFile)
                inputStream.copyTo(outputStream)
                inputStream.close()
                outputStream.close()

                rutaFotoTemporal = photoFile.absolutePath
                mostrarVistaPrevia(Uri.fromFile(photoFile))
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al copiar imagen", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun mostrarVistaPrevia(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            ivVistaPrevia.setImageBitmap(bitmap)
            cardAgregarDescripcion.visibility = View.VISIBLE
            inputStream?.close()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al mostrar imagen", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    private fun guardarFoto() {
        if (rutaFotoTemporal == null) {
            Toast.makeText(requireContext(), "No hay foto para guardar", Toast.LENGTH_SHORT).show()
            return
        }

        val descripcion = etDescripcionFoto.text.toString()
        val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val foto = Foto(
            rutaImagen = rutaFotoTemporal!!,
            descripcion = descripcion,
            fecha = fecha
        )

        val id = fotoDao.insertarFoto(foto)

        if (id > 0) {
            Toast.makeText(requireContext(), "Foto guardada", Toast.LENGTH_SHORT).show()
            cancelarFoto()
            cargarFotos()
        } else {
            Toast.makeText(requireContext(), "Error al guardar foto", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelarFoto() {
        cardAgregarDescripcion.visibility = View.GONE
        etDescripcionFoto.text?.clear()
        ivVistaPrevia.setImageBitmap(null)
        rutaFotoTemporal = null
        fotoTemporal = null
    }

    private fun cargarFotos() {
        val fotos = fotoDao.obtenerTodasLasFotos()

        if (fotos.isEmpty()) {
            rvGaleriaFotos.visibility = View.GONE
            tvSinFotos.visibility = View.VISIBLE
        } else {
            rvGaleriaFotos.visibility = View.VISIBLE
            tvSinFotos.visibility = View.GONE
            fotoAdapter.actualizarFotos(fotos)
        }
    }
}