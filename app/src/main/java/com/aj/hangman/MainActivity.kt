package com.aj.hangman

import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var tvWord: TextView
    private lateinit var tvLives: TextView
    private lateinit var tvWrong: TextView
    private lateinit var btnNewGame: Button
    private lateinit var keyboard: GridLayout

    // Game state
    private var targetWord: String = ""
    private var revealedChars: CharArray = charArrayOf()
    private var usedLetters = mutableSetOf<Char>()
    private var wrongLetters = mutableSetOf<Char>()
    private var lives = 6
    private var playing = true

    private val words = listOf(
        "ANDROID", "KOTLIN", "HANGMAN", "WIDGET", "LAYOUT",
        "FRAGMENT", "VIEWMODEL", "DATABASE", "NETWORK", "RECYCLER"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTitle = findViewById(R.id.tvTitle)
        tvWord = findViewById(R.id.tvWord)
        tvLives = findViewById(R.id.tvLives)
        tvWrong = findViewById(R.id.tvWrong)
        btnNewGame = findViewById(R.id.btnNewGame)
        keyboard = findViewById(R.id.keyboard)

        // Restore if rotated
        if (savedInstanceState != null) {
            targetWord = savedInstanceState.getString("targetWord", "")
            revealedChars = savedInstanceState.getString("revealed", "")!!.toCharArray()
            usedLetters = savedInstanceState.getString("used", "")!!
                .toCharArray().toMutableSet()
            wrongLetters = savedInstanceState.getString("wrong", "")!!
                .toCharArray().toMutableSet()
            lives = savedInstanceState.getInt("lives", 6)
            playing = savedInstanceState.getBoolean("playing", true)
        } else {
            startNewGame()
        }

        setupKeyboard() // creates A–Z buttons
        refreshUI()

        btnNewGame.setOnClickListener { startNewGame() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("targetWord", targetWord)
        outState.putString("revealed", String(revealedChars))
        outState.putString("used", usedLetters.joinToString(""))
        outState.putString("wrong", wrongLetters.joinToString(""))
        outState.putInt("lives", lives)
        outState.putBoolean("playing", playing)
    }

    private fun startNewGame() {
        targetWord = words[Random.nextInt(words.size)]
        revealedChars = CharArray(targetWord.length) { '_' }
        usedLetters.clear()
        wrongLetters.clear()
        lives = 6
        playing = true

        // re-enable all keys
        for (i in 0 until keyboard.childCount) {
            val btn = keyboard.getChildAt(i) as Button
            btn.isEnabled = true
        }
        refreshUI()
    }

    private fun setupKeyboard() {
        // Only create once
        if (keyboard.childCount > 0) return

        keyboard.columnCount = 7 // nice compact grid
        val letters = ('A'..'Z').toList()

        letters.forEach { ch ->
            val btn = Button(this).apply {
                text = ch.toString()
                isAllCaps = false
                setOnClickListener { onGuess(ch, this) }
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(6, 6, 6, 6)
            }
            keyboard.addView(btn, params)
        }
    }

    private fun onGuess(letter: Char, sourceBtn: Button) {
        if (!playing) return
        val up = letter.uppercaseChar()
        if (usedLetters.contains(up)) return

        usedLetters.add(up)
        sourceBtn.isEnabled = false

        if (targetWord.contains(up)) {
            // Reveal all positions
            targetWord.forEachIndexed { idx, c ->
                if (c == up) revealedChars[idx] = c
            }
            // Win check
            if (!revealedChars.contains('_')) {
                playing = false
            }
        } else {
            wrongLetters.add(up)
            lives -= 1
            if (lives <= 0) {
                playing = false
                // Reveal the full word on lose
                for (i in targetWord.indices) revealedChars[i] = targetWord[i]
            }
        }
        refreshUI()
    }

    private fun refreshUI() {
        tvTitle.text = if (playing) "Hangman" else {
            if (lives > 0) "You won! 🎉" else "Game over 😵"
        }
        tvWord.text = revealedChars.joinToString(" ")
        tvLives.text = "Lives: $lives"
        tvWrong.text = if (wrongLetters.isEmpty())
            "Wrong: —"
        else
            "Wrong: " + wrongLetters.sorted().joinToString(" ")
    }
}