package recursos.ui.main


import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.recursos.databinding.ActivityAddEditResourceBinding
import recursos.data.model.Resource

class AddEditResourceActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RESOURCE = "extra_resource"
    }

    private lateinit var binding: ActivityAddEditResourceBinding
    private var editingResource: Resource? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditResourceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingResource = intent.getSerializableExtra(EXTRA_RESOURCE) as? Resource

        if (editingResource != null) {
            title = "Editar recurso"
            binding.etTitle.setText(editingResource?.title)
            binding.etType.setText(editingResource?.type)
            binding.etLink.setText(editingResource?.link)
            binding.etImage.setText(editingResource?.imageUrl)
            binding.etDescription.setText(editingResource?.description)
        } else {
            title = "Agregar recurso"
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val type = binding.etType.text.toString().trim()
            val link = binding.etLink.text.toString().trim()
            val image = binding.etImage.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()

            if (title.isEmpty() || type.isEmpty() || link.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.WEB_URL.matcher(link).matches()) {
                Toast.makeText(this, "Enlace inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val resource = Resource(
                id = editingResource?.id,
                title = title,
                description = description,
                type = type,
                link = link,
                imageUrl = if (image.isEmpty()) null else image
            )

            val out = Intent()
            out.putExtra("resource", resource)
            setResult(Activity.RESULT_OK, out)
            finish()
        }
    }
}
