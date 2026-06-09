# Práctica en Clase: ListView + Glide + Supabase SDK

Este proyecto consiste en una aplicación Android nativa desarrollada en Kotlin que se conecta a una base de datos en **Supabase** utilizando su SDK oficial para obtener, ordenar y visualizar información de estudiantes de la universidad **UTEQ**. 

La interfaz está diseñada con componentes de la interfaz de usuario clásicos de Android, respetando las restricciones de diseño y uso de componentes indicadas.

---

## 📱 Capturas de Pantalla
A continuación se muestra el funcionamiento de la interfaz de usuario en la aplicación:

| Pantalla Principal (Materia Seleccionada) | Detalle de Lista de Alumnos |
| :---: | :---: |
| ![Funcionamiento 1](app/src/main/res/drawable/logo_uteq.png) | *(Coloque aquí la captura de pantalla de su dispositivo móvil)* |

---

## 🛠️ Tecnologías y Librerías Utilizadas

La aplicación cumple estrictamente con las restricciones de la práctica:
*   **Lenguaje:** Kotlin
*   **Base de Datos (BaaS):** Supabase SDK (`io.github.jan.supabase`)
*   **Carga de Imágenes:** Glide con transformación circular (`CircleCrop`)
*   **Componentes de UI:**
    *   `ListView` (con `ArrayAdapter` personalizado)
    *   `Spinner` (para selección de Semestre y Materias)
    *   `ImageView` (para logotipo y fotos de alumnos)
    *   `TextView` (para nombres y datos informativos)
    *   Contenedores: `LinearLayout` y `ConstraintLayout`

*Nota: No se utiliza Jetpack Compose, RecyclerView, Retrofit ni Firebase.*

---

## 🔑 Configuración del Proyecto (Seguridad de Credenciales)

Por razones de seguridad, las credenciales de la base de datos de Supabase **no están escritas directamente en el código fuente**. Se almacenan localmente en el archivo `local.properties` y se inyectan en tiempo de compilación a través de Gradle.

### Paso 1: Configurar `local.properties`
Cree o modifique el archivo `local.properties` en la raíz del proyecto y añada sus claves de Supabase:

```properties
SUPABASE_URL=https://xxxxxxxxxxxxxxxxxxxx.supabase.co
SUPABASE_KEY=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Paso 2: Lectura en `app/build.gradle.kts`
El archivo gradle carga el archivo `local.properties` e inyecta las variables en el archivo autocreado `BuildConfig`:

```kotlin
val localProperties = Properties()
localProperties.load(rootProject.file("local.properties").inputStream())

android {
    ...
    defaultConfig {
        ...
        buildConfigField(
            "String",
            "SUPABASE_URL",
            "\"${localProperties.getProperty("SUPABASE_URL")}\""
        )
        buildConfigField(
            "String",
            "SUPABASE_KEY",
            "\"${localProperties.getProperty("SUPABASE_KEY")}\""
        )
    }
}
```

---

## 📂 Estructura del Proyecto

```
MyApplication2/
├── app/
│   ├── build.gradle.kts          # Dependencias y configuración BuildConfig
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/uteq/myapplication/
│           │   ├── MainActivity.kt        # Control principal, carga asíncrona y Spinners
│           │   ├── adapters/
│           │   │   └── AlumnoAdapter.kt   # Adaptador personalizado heredado de ArrayAdapter
│           │   ├── models/
│           │   │   ├── Alumno.kt          # Clase de datos de Alumno
│           │   │   └── Materia.kt         # Clase de datos de Materias
│           │   └── services/
│           │       └── SupabaseManager.kt # Inicialización del cliente Supabase
│           └── res/
│               ├── drawable/              # Logotipo institucional e iconos descriptivos
│               │   ├── ic_email.xml
│               │   └── ic_phone.xml
│               └── layout/
│                   ├── activity_main.xml  # Layout de la pantalla principal
│                   └── item_alumno.xml    # Layout personalizado para cada fila del ListView
├── local.properties              # URL y API Key de Supabase (excluido en .gitignore)
└── build.gradle.kts              # Script de compilación raíz
```

---

## 📝 Código Clave de la Entrega

### 1. Clase de Datos `Alumno` (`Alumno.kt`)
Clase anotada con `@Serializable` para la deserialización automática de las respuestas JSON del SDK de Supabase:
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

### 2. Adaptador Personalizado `AlumnoAdapter` (`AlumnoAdapter.kt`)
Hereda de `ArrayAdapter<Alumno>` y enlaza los datos de cada estudiante con el diseño personalizado `item_alumno.xml`. Implementa la carga de fotos circulares mediante Glide:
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
            txtNombre.text = it.nombres.uppercase()
            txtCorreo.text = it.correo
            txtTelefono.text = it.telefono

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

### 3. Consulta Asíncrona a Supabase (`MainActivity.kt`)
La consulta se ejecuta de forma asíncrona dentro de `lifecycleScope.launch` y ordena a los alumnos alfabéticamente por nombres:
```kotlin
// Consulta de alumnos en base de datos
private suspend fun cargarAlumnos() {
    try {
        val alumnos = SupabaseManager.client
            .from("alumnos")
            .select()
            .decodeList<Alumno>()

        // Ordenar alfabéticamente por nombre
        listaAlumnos = alumnos.sortedBy { it.nombres }

        Log.d("SUPABASE_ALUMNOS", "Alumnos encontrados: ${listaAlumnos.size}")
        
        actualizarListaAlumnos()
    } catch (e: Exception) {
        Log.e("SUPABASE_ALUMNOS", "Error al cargar alumnos", e)
    }
}
```

---

## 🚀 Instrucciones de Instalación y Ejecución

1.  Clone el repositorio en su máquina local.
2.  Abra el proyecto en **Android Studio (Ladybug / Koala o superior)**.
3.  Cree el archivo `local.properties` en la raíz con su `SUPABASE_URL` y `SUPABASE_KEY` correspondientes.
4.  Sincronice el proyecto con Gradle.
5.  Ejecute la aplicación en un dispositivo físico o emulador con **Android 8.0 (API 26) o superior**.
