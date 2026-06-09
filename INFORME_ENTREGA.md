# UNIVERSIDAD TÉCNICA ESTATAL DE QUEVEDO
## FACULTAD DE CIENCIAS DE LA INGENIERÍA
### INGENIERÍA EN SOFTWARE

---

**Asignatura:** Desarrollo de Aplicaciones Móviles  
**Tema de la Práctica:** PRÁCTICA EN CLASE: LISTVIEW + GLIDE + SUPABASE SDK  
**Estudiante:** *(Escriba su nombre completo aquí)*  
**Semestre / Paralelo:** Sexto Semestre  
**Fecha:** 9 de Junio de 2026  

---

## 1. Enlace al Repositorio de GitHub
El código fuente completo de la aplicación, el archivo `README.md` y las configuraciones de gradle están publicados en el siguiente repositorio público de GitHub:

*   **URL del Repositorio:** `https://github.com/TU_USUARIO/TU_REPOSITORIO` *(Reemplace con su enlace real)*

---

## 2. Código de la Clase de Datos `Alumno` (`Alumno.kt`)
Esta clase de datos representa la estructura de un estudiante de la UTEQ y está anotada con `@Serializable` para permitir la deserialización directa desde las respuestas JSON de Supabase:

```kotlin
package com.uteq.myapplication.models

import kotlinx.serialization.Serializable

@Serializable
data class Alumno(
    val id: Int = 0,
    val nombres: String = "",
    val correo: String = "",
    val telefono: String = "",
    val foto: String = "",
    val paralelo: String = ""
)
```

---

## 3. Código del Adaptador Personalizado `AlumnoAdapter` (`AlumnoAdapter.kt`)
Clase que hereda de `ArrayAdapter<Alumno>`. Gestiona el inflado de la vista personalizada `item_alumno.xml` y realiza la carga de la imagen del estudiante con transformación circular usando **Glide**:

```kotlin
package com.uteq.myapplication.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.uteq.myapplication.R
import com.uteq.myapplication.models.Alumno

class AlumnoAdapter(context: Context, alumnos: List<Alumno>) :
    ArrayAdapter<Alumno>(context, 0, alumnos) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_alumno, parent, false)

        val alumno = getItem(position)

        val imgFoto = view.findViewById<ImageView>(R.id.imgFoto)
        val txtNombre = view.findViewById<TextView>(R.id.txtNombre)
        val txtCorreo = view.findViewById<TextView>(R.id.txtCorreo)
        val txtTelefono = view.findViewById<TextView>(R.id.txtTelefono)

        alumno?.let {
            // Se muestra el nombre del alumno en mayúsculas para diseño institucional
            txtNombre.text = it.nombres.uppercase()
            txtCorreo.text = it.correo
            txtTelefono.text = it.telefono

            // Carga dinámica de imágenes circulares con Glide
            if (it.foto.isNotEmpty()) {
                Glide.with(context)
                    .load(it.foto)
                    .circleCrop()
                    .placeholder(android.R.drawable.sym_def_app_icon)
                    .error(android.R.drawable.sym_def_app_icon)
                    .into(imgFoto)
            } else {
                imgFoto.setImageResource(android.R.drawable.sym_def_app_icon)
            }
        }

        return view
    }
}
```

---

## 4. Código de la Consulta Asíncrona a Supabase (`MainActivity.kt`)
La consulta se realiza mediante el SDK de Supabase, de forma asíncrona dentro de la corrutina `lifecycleScope.launch`, y ordena a los alumnos alfabéticamente por su nombre:

```kotlin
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

        // Registrar cantidad de alumnos encontrados en logcat
        Log.d("SUPABASE_ALUMNOS", "Alumnos encontrados: ${listaAlumnos.size}")

        // Registrar nombres y correos de cada alumno
        listaAlumnos.forEach { alumno ->
            Log.d("SUPABASE_ALUMNOS", "${alumno.nombres} - ${alumno.correo}")
        }

        actualizarListaAlumnos()

    } catch (e: Exception) {
        Log.e("SUPABASE_ALUMNOS", "Error al cargar alumnos", e)
    }
}
```

---

## 5. Capturas de la Aplicación Funcionando
*(Pegue en esta sección las capturas de pantalla de su emulador o dispositivo móvil ejecutando la aplicación. Se deben visualizar los dropdowns de Semestre, de Materias, y el ListView con la foto circular de los alumnos, nombres en mayúsculas e iconos de contacto).*

1.  **Captura de Pantalla 1: Listado general de estudiantes.**
2.  **Captura de Pantalla 2: Listado filtrado por Materia seleccionada.**
