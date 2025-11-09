package recursos.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.recursos.databinding.ActivityLoginBinding
import recursos.ui.main.MainActivity
import recursos.util.AuthManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private lateinit var authManager: AuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)

        // Si ya está logueado -> MainActivity
        if (authManager.getToken() != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ok = authManager.checkCredentials(email, pass)
            if (ok) {
                val token = authManager.generateAndSaveToken()
                Toast.makeText(this, "Bienvenido", Toast.LENGTH_SHORT).show()
                val i = Intent(this, MainActivity::class.java)
                i.putExtra("token", token)
                startActivity(i)
                finish()
            } else {
                Toast.makeText(this, "Credenciales incorrectas o usuario no registrado.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
