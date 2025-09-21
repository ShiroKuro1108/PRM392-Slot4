package com.example.btslot4

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val startQuizButton = findViewById<Button>(R.id.startQuizButton)
        startQuizButton.setOnClickListener {
            showPlayerNameDialog()
        }
    }

    private fun showPlayerNameDialog() {
        val editText = EditText(this)
        editText.hint = "Enter your name"

        AlertDialog.Builder(this)
            .setTitle("Start Quiz")
            .setMessage("Please enter your name to start the quiz:")
            .setView(editText)
            .setPositiveButton("Start Quiz") { _, _ ->
                val playerName = editText.text.toString().trim()
                val name = if (playerName.isEmpty()) "Player" else playerName
                startQuizActivity(name)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startQuizActivity(playerName: String) {
        val intent = Intent(this, QuizActivity::class.java)
        intent.putExtra("PLAYER_NAME", playerName)
        startActivity(intent)
    }
}