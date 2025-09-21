package com.example.btslot4

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class QuizActivity : AppCompatActivity() {

    private lateinit var questionTextView: TextView
    private lateinit var questionTypeTextView: TextView
    private lateinit var option1Button: Button
    private lateinit var option2Button: Button
    private lateinit var option3Button: Button
    private lateinit var option4Button: Button
    private lateinit var scoreTextView: TextView
    private lateinit var nextButton: Button
    private lateinit var playerNameTextView: TextView

    private var currentQuestionIndex = 0
    private var score = 0
    private var playerName = ""
    private var hasAnswered = false
    private var isProcessing = false

    private val questions = arrayOf(
        "Which character has spiky blonde hair and wants to be Hokage?",
        "Which character has orange hair and can stretch like rubber?",
        "Which character has black spiky hair and can go Super Saiyan?",
        "Which character has green hair and uses three swords?",
        "Which character has yellow fur and says 'Pika Pika'?"
    )

    private val options = arrayOf(
        arrayOf("Sasuke", "Naruto", "Ichigo", "Luffy"),
        arrayOf("Naruto", "Natsu", "Luffy", "Ichigo"),
        arrayOf("Vegeta", "Gohan", "Trunks", "Goku"),
        arrayOf("Zoro", "Sanji", "Usopp", "Franky"),
        arrayOf("Charmander", "Pikachu", "Squirtle", "Bulbasaur")
    )

    private val correctAnswers = arrayOf(1, 2, 3, 0, 1)

    private val questionTypes = arrayOf(
        "Anime", "Anime", "Anime", "Anime", "Anime"
    )

    companion object {
        private const val TAG = "QuizActivity"
        private const val KEY_CURRENT_QUESTION = "current_question"
        private const val KEY_SCORE = "score"
        private const val KEY_HAS_ANSWERED = "has_answered"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        setContentView(R.layout.activity_quiz)

        initializeViews()

        playerName = intent.getStringExtra("PLAYER_NAME") ?: "Player"
        playerNameTextView.text = "Welcome, $playerName"

        if (savedInstanceState != null) {
            currentQuestionIndex = savedInstanceState.getInt(KEY_CURRENT_QUESTION, 0)
            score = savedInstanceState.getInt(KEY_SCORE, 0)
            hasAnswered = savedInstanceState.getBoolean(KEY_HAS_ANSWERED, false)
        }

        setupClickListeners()
        displayQuestion()
        updateScore()
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop called")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(TAG, "onSaveInstanceState called")
        outState.putInt(KEY_CURRENT_QUESTION, currentQuestionIndex)
        outState.putInt(KEY_SCORE, score)
        outState.putBoolean(KEY_HAS_ANSWERED, hasAnswered)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState called")
        currentQuestionIndex = savedInstanceState.getInt(KEY_CURRENT_QUESTION, 0)
        score = savedInstanceState.getInt(KEY_SCORE, 0)
        hasAnswered = savedInstanceState.getBoolean(KEY_HAS_ANSWERED, false)
        displayQuestion()
        updateScore()
    }

    private fun initializeViews() {
        questionTextView = findViewById(R.id.questionTextView)
        questionTypeTextView = findViewById(R.id.questionTypeTextView)
        option1Button = findViewById(R.id.option1Button)
        option2Button = findViewById(R.id.option2Button)
        option3Button = findViewById(R.id.option3Button)
        option4Button = findViewById(R.id.option4Button)
        scoreTextView = findViewById(R.id.scoreTextView)
        nextButton = findViewById(R.id.nextButton)
        playerNameTextView = findViewById(R.id.playerNameTextView)
    }

    private fun setupClickListeners() {
        option1Button.setOnClickListener { checkAnswer(0) }
        option2Button.setOnClickListener { checkAnswer(1) }
        option3Button.setOnClickListener { checkAnswer(2) }
        option4Button.setOnClickListener { checkAnswer(3) }
        
        nextButton.setOnClickListener {
            if (isProcessing) return@setOnClickListener
            if (hasAnswered) {
                nextQuestion()
            } else {
                Toast.makeText(this, "Please select an answer first!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayQuestion() {
        if (currentQuestionIndex < questions.size) {
            questionTypeTextView.text = "Category: ${questionTypes[currentQuestionIndex]}"
            questionTextView.text = "Q${currentQuestionIndex + 1}: ${questions[currentQuestionIndex]}"
            option1Button.text = options[currentQuestionIndex][0]
            option2Button.text = options[currentQuestionIndex][1]
            option3Button.text = options[currentQuestionIndex][2]
            option4Button.text = options[currentQuestionIndex][3]

            resetButtonStates()
            hasAnswered = false
        } else {
            questionTypeTextView.text = "🎉 Congratulations!"
            questionTextView.text = "Quiz Complete! Final Score: $score/${questions.size}"
            option1Button.text = ""
            option2Button.text = ""
            option3Button.text = ""
            option4Button.text = ""
            nextButton.text = "Finish"
            nextButton.setOnClickListener { finish() }
        }
    }

    private fun checkAnswer(selectedOption: Int) {
        if (hasAnswered || isProcessing) return
        
        hasAnswered = true
        val correctAnswer = correctAnswers[currentQuestionIndex]
        
        if (selectedOption == correctAnswer) {
            score++
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show()
            highlightCorrectAnswer(selectedOption)
        } else {
            Toast.makeText(this, "Incorrect! Correct answer was: ${options[currentQuestionIndex][correctAnswer]}", Toast.LENGTH_LONG).show()
            highlightIncorrectAnswer(selectedOption, correctAnswer)
        }
        
        updateScore()

        if (selectedOption == correctAnswer) {
            nextButton.postDelayed({
                if (currentQuestionIndex < questions.size - 1) {
                    nextQuestion()
                }
            }, 1500)
        }
    }

    private fun highlightCorrectAnswer(correctOption: Int) {
        val buttons = arrayOf(option1Button, option2Button, option3Button, option4Button)
        buttons[correctOption].setBackgroundColor(getColor(android.R.color.holo_green_light))
    }

    private fun highlightIncorrectAnswer(selectedOption: Int, correctOption: Int) {
        val buttons = arrayOf(option1Button, option2Button, option3Button, option4Button)
        buttons[selectedOption].setBackgroundColor(getColor(android.R.color.holo_red_light))
        buttons[correctOption].setBackgroundColor(getColor(android.R.color.holo_green_light))
    }

    private fun resetButtonStates() {
        val buttons = arrayOf(option1Button, option2Button, option3Button, option4Button)
        buttons.forEach { button ->
            button.setBackgroundColor(getColor(android.R.color.darker_gray))
        }
    }

    private fun nextQuestion() {
        isProcessing = true
        currentQuestionIndex++
        displayQuestion()
        isProcessing = false
    }

    private fun updateScore() {
        scoreTextView.text = "Score: $score/${questions.size}"
    }
}
