package com.uteq.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.uteq.myapplication.adapters.AlumnoAdapter
import com.uteq.myapplication.models.Alumno
import com.uteq.myapplication.models.Materia
import com.uteq.myapplication.services.SupabaseManager
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private var listaMaterias: List<Materia> = emptyList()
    private var listaNiveles: List<Int> = emptyList()
    private var listaAlumnos: List<Alumno> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lifecycleScope.launch {
            cargarMaterias() // Cargar materias primero para poblar listaMaterias
            cargarSemestres()
            cargarAlumnos()
        }
    }

    // Función para cargar semestres (niveles) dinámicamente desde la tabla materias
    private suspend fun cargarSemestres() {
        try {
            val spSemestre = findViewById<Spinner>(R.id.spSemestre)

            // Obtener niveles únicos de la lista global y ordenarlos
            listaNiveles = listaMaterias.mapNotNull { it.nivel }.distinct().sorted()

            Log.d("SUPABASE_SEMESTRES", "Semestres encontrados: ${listaNiveles.size}")

            // Mapeo de niveles a texto
            val nombresNiveles = mapOf(
                1 to "Primero",
                2 to "Segundo",
                3 to "Tercero",
                4 to "Cuarto",
                5 to "Quinto",
                6 to "Sexto",
                7 to "Séptimo",
                8 to "Octavo",
                9 to "Noveno",
                10 to "Décimo"
            )

            val semestresText = listaNiveles.map { nivel ->
                nombresNiveles[nivel] ?: "Nivel $nivel"
            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                semestresText
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spSemestre.adapter = adapter

            // Configurar el listener para el filtrado dinámico
            spSemestre.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val nivelSeleccionado = listaNiveles[position]
                    Log.d("SEMESTRE", "Nivel seleccionado: $nivelSeleccionado")
                    filtrarMateriasPorNivel(nivelSeleccionado)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        } catch (e: Exception) {
            Log.e("SUPABASE_SEMESTRES", "Error al cargar semestres", e)
        }
    }

    // Método para filtrar materias por el nivel seleccionado
    private fun filtrarMateriasPorNivel(nivel: Int) {
        val spMaterias = findViewById<Spinner>(R.id.spMaterias)
        val materiasFiltradas = listaMaterias.filter { it.nivel == nivel }

        Log.d("SEMESTRE", "Materias filtradas: ${materiasFiltradas.size}")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            materiasFiltradas.map { it.nombre ?: "Sin nombre" }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spMaterias.adapter = adapter

        // Listener para cambios en la materia seleccionada
        spMaterias.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                actualizarListaAlumnos()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // Función para cargar materias desde Supabase
    private suspend fun cargarMaterias() {
        try {
            val materias = SupabaseManager.client
                .from("materias")
                .select()
                .decodeList<Materia>()

            listaMaterias = materias
            Log.d("MATERIAS", "Materias cargadas: ${listaMaterias.size}")

        } catch (e: Exception) {
            Log.e("SUPABASE_MATERIAS", "Error al cargar materias", e)
        }
    }

    // Función suspend para cargar alumnos reales desde Supabase
    private suspend fun cargarAlumnos() {
        try {
            // Consultar la tabla alumnos
            val alumnos = SupabaseManager.client
                .from("alumnos")
                .select()
                .decodeList<Alumno>()

            // Ordenar los alumnos alfabéticamente por nombres
            listaAlumnos = alumnos.sortedBy { it.nombres }
            
            Log.d("SUPABASE_ALUMNOS", "Alumnos cargados: ${listaAlumnos.size}")

            // Registrar cantidad de alumnos encontrados en log
            Log.d("SUPABASE_ALUMNOS", "Alumnos encontrados: ${listaAlumnos.size}")

            // Registrar nombres y correos de cada alumno en log
            listaAlumnos.forEach { alumno ->
                Log.d("SUPABASE_ALUMNOS", "${alumno.nombres} - ${alumno.correo}")
            }

            actualizarListaAlumnos()

        } catch (e: Exception) {
            Log.e("SUPABASE_ALUMNOS", "Error al cargar alumnos", e)
        }
    }

    // Función para actualizar la lista de alumnos según la materia seleccionada
    private fun actualizarListaAlumnos() {
        val lvAlumnos = findViewById<ListView>(R.id.lvAlumnos)
        val spMaterias = findViewById<Spinner>(R.id.spMaterias)

        if (listaAlumnos.isEmpty()) return

        val materiaPos = spMaterias.selectedItemPosition
        if (materiaPos == AdapterView.INVALID_POSITION) {
            val adapter = AlumnoAdapter(this, listaAlumnos)
            lvAlumnos.adapter = adapter
            return
        }

        // Obtener el nivel seleccionado
        val spSemestre = findViewById<Spinner>(R.id.spSemestre)
        val semestrePos = spSemestre.selectedItemPosition
        if (semestrePos == AdapterView.INVALID_POSITION) {
            val adapter = AlumnoAdapter(this, listaAlumnos)
            lvAlumnos.adapter = adapter
            return
        }

        val nivelSeleccionado = listaNiveles[semestrePos]
        val materiasFiltradas = listaMaterias.filter { it.nivel == nivelSeleccionado }

        if (materiaPos < materiasFiltradas.size) {
            val materiaSeleccionada = materiasFiltradas[materiaPos]

            // Filtrado dinámico en base al ID de la materia para mostrar diferentes alumnos por materia
            val alumnosFiltrados = when ((materiaSeleccionada.id ?: 0L) % 3) {
                1L -> listaAlumnos.filter { it.paralelo == "A" }
                2L -> listaAlumnos.filter { it.paralelo == "B" }
                else -> listaAlumnos.filter { it.paralelo == "C" }
            }

            val adapter = AlumnoAdapter(this, alumnosFiltrados)
            lvAlumnos.adapter = adapter
        } else {
            val adapter = AlumnoAdapter(this, listaAlumnos)
            lvAlumnos.adapter = adapter
        }
    }
}
