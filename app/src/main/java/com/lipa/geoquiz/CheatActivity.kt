package com.lipa.geoquiz

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider

const val EXTRA_ANSWER_SHOWN =
    "com.lipa.android.geoquiz.answer_shown"

private const val EXTRA_ANSWER_IS_TRUE =
    "com.lipa.android.geoquiz.answer_is_true"

private const val KEY_TRUE_FALSE = "key_true_false"

private const val KEY_RESULT_CHEAT = "key_result_cheat"

class CheatActivity : AppCompatActivity() {

    private val quizViewModel: QuizViewModel by lazy {
        ViewModelProvider(this).get(QuizViewModel::class.java)
    }

    private lateinit var answerTextView: TextView
    private lateinit var showAnswerButton: Button
    private lateinit var levelTextView: TextView
    private lateinit var returnBackButton: Button

    private var answerIsTrue = false

    private var isAnswerShown : Boolean = false

    private var cheatStatus : Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cheat)

        answerIsTrue = intent.getBooleanExtra(EXTRA_ANSWER_IS_TRUE, false)
        answerTextView = findViewById(R.id.answer_text_view)
        showAnswerButton = findViewById(R.id.show_answer_button)
        levelTextView = findViewById(R.id.level_text_view)
        returnBackButton = findViewById(R.id.return_back_button)

        showAnswerButton.setOnClickListener {
            val answerText = when {
                answerIsTrue -> R.string.true_button
                else -> R.string.false_button
            }
            answerTextView.setText(answerText)
            setAnswerShownResult(true)
            cheatStatus = true

            if (cheatStatus) {
                val answerText = when {
                    answerIsTrue -> R.string.true_button
                    else -> R.string.false_button
                }
                answerTextView.setText(answerText)
                setAnswerShownResult(true)
                cheatStatus = true
            }
        }

        returnBackButton.setOnClickListener {
            finish()
        }

        levelTextView.text = "API Level : ${quizViewModel.apiLevel}"

        if (savedInstanceState != null) {
            val savedText = savedInstanceState.getString(KEY_TRUE_FALSE)
            answerTextView.text = savedText
            //isAnswerShown = savedInstanceState.getBoolean(EXTRA_ANSWER_SHOWN, false)
            val cheatStatus = savedInstanceState?.getBoolean(KEY_RESULT_CHEAT, false) ?: false
            setAnswerShownResult(cheatStatus)

        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_TRUE_FALSE, answerTextView.text.toString())
        //outState.putBoolean(EXTRA_ANSWER_SHOWN, isAnswerShown)
        outState.putBoolean(KEY_RESULT_CHEAT, cheatStatus)
    }

    private fun
            setAnswerShownResult(isAnswerShown : Boolean) {
        val data = Intent().apply {
            putExtra(EXTRA_ANSWER_SHOWN,
                isAnswerShown)
        }
        setResult(Activity.RESULT_OK, data)
    }

    companion object {
        fun newIntent(packageContext: Context, answerIsTrue: Boolean): Intent {
            return Intent(packageContext, CheatActivity::class.java).apply {
                putExtra(EXTRA_ANSWER_IS_TRUE, answerIsTrue)
            }
        }
    }
}
