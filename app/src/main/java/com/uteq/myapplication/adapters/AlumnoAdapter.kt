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
