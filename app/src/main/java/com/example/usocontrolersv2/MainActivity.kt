package com.example.usocontrolersv2

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

data class Alumno(val nombre: String, val promedio: Double, val estado: String)

class MainActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etSustitutorio: EditText
    private lateinit var examFields: List<EditText>
    private lateinit var labFields: List<EditText>
    private lateinit var btnCalcularPromedio: Button
    private lateinit var btnMostrarRanking: Button
    private lateinit var tvResultado: TextView
    private lateinit var tvRanking: TextView

    private val alumnos = mutableListOf<Alumno>()
    private val formatoNota = DecimalFormat("#0.00")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarControles()
        configurarEventos()
    }

    private fun inicializarControles() {
        etNombre = findViewById(R.id.etNombre)
        etSustitutorio = findViewById(R.id.etSustitutorio)

        examFields = listOf(
            findViewById(R.id.ex1),
            findViewById(R.id.ex2),
            findViewById(R.id.ex3),
            findViewById(R.id.ex4)
        )

        labFields = listOf(
            findViewById(R.id.lab1),
            findViewById(R.id.lab2),
            findViewById(R.id.lab3),
            findViewById(R.id.lab4),
            findViewById(R.id.lab5),
            findViewById(R.id.lab6),
            findViewById(R.id.lab7),
            findViewById(R.id.lab8)
        )

        btnCalcularPromedio = findViewById(R.id.btnCalcularPromedio)
        btnMostrarRanking = findViewById(R.id.btnMostrarRanking)
        tvResultado = findViewById(R.id.tvResultado)
        tvRanking = findViewById(R.id.tvRanking)
    }

    private fun configurarEventos() {
        btnCalcularPromedio.setOnClickListener { calcularYAgregarAlumno() }
        btnMostrarRanking.setOnClickListener { mostrarRanking() }
    }

    private fun calcularYAgregarAlumno() {
        try {
            val nombre = etNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                mostrarMensaje("Ingrese el nombre del alumno")
                return
            }

            val examenes = examFields.map { it.text.toString().toDoubleOrNull() ?: 0.0 }
            val laboratorios = labFields.map { it.text.toString().toDoubleOrNull() ?: 0.0 }

            if (examenes.any { it < 0 || it > 20 } || laboratorios.any { it < 0 || it > 20 }) {
                mostrarMensaje("Las notas deben estar en el rango 0-20")
                return
            }

            var examenesMutable = examenes.toMutableList()
            var labsMutable = laboratorios.toMutableList()

            var promedioTeoria = examenesMutable.sortedDescending().take(3).average()
            var promedioLab = labsMutable.average()
            var promedioFinal = (promedioTeoria * 0.30) + (promedioLab * 0.70)

            // Controlar habilitación del sustitutorio
            etSustitutorio.isEnabled = promedioFinal < 10.5

            val sustitutorio = etSustitutorio.text.toString().toDoubleOrNull()
            if (promedioFinal < 10.5 && sustitutorio != null && sustitutorio in 0.0..20.0) {
                val todas = examenesMutable + labsMutable
                val notaMinima = todas.minOrNull() ?: 0.0

                val indexEnExam = examenesMutable.indexOfFirst { it == notaMinima }
                if (indexEnExam >= 0) {
                    examenesMutable[indexEnExam] = sustitutorio
                } else {
                    val indexEnLab = labsMutable.indexOfFirst { it == notaMinima }
                    if (indexEnLab >= 0) {
                        labsMutable[indexEnLab] = sustitutorio
                    }
                }

                promedioTeoria = examenesMutable.sortedDescending().take(3).average()
                promedioLab = labsMutable.average()
                promedioFinal = (promedioTeoria * 0.30) + (promedioLab * 0.70)
            }

            val estado = if (promedioFinal >= 10.5) "APROBADO ✅" else "DESAPROBADO ❌"

            alumnos.add(Alumno(nombre, promedioFinal, estado))

            tvResultado.text = "Alumno: $nombre\nPromedio Final: ${formatoNota.format(promedioFinal)}\nEstado: $estado"

            limpiarCampos()

        } catch (e: Exception) {
            mostrarMensaje("Error en los datos")
        }
    }

    private fun mostrarRanking() {
        if (alumnos.size < 3) {
            mostrarMensaje("Debe haber al menos 3 alumnos")
            return
        }
        val ranking = alumnos.sortedByDescending { it.promedio }
        val textoRanking = ranking.mapIndexed { i, a ->
            "${i + 1}. ${a.nombre}: ${formatoNota.format(a.promedio)} (${a.estado})"
        }.joinToString("\n")
        tvRanking.text = textoRanking
    }

    private fun limpiarCampos() {
        etNombre.text.clear()
        etSustitutorio.text.clear()
        examFields.forEach { it.text.clear() }
        labFields.forEach { it.text.clear() }

    }

    private fun mostrarMensaje(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
