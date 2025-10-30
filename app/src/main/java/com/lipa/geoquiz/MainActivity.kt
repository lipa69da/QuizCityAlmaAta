package com.lipa.geoquiz

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Log
import android.view.Gravity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider

private const val TAG = "MainActivity"

private const val KEY_INDEX = "index"

private const val REQUEST_CODE_CHEAT = 0

private const val KEY_LIMIT_CHEAT = "key_limit_cheat"

class MainActivity : AppCompatActivity() {

    private lateinit var counter: Counter
    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var idkButton: Button
    private lateinit var nextButton: Button
    private lateinit var cheatButton: Button
    private lateinit var prevButton: Button
    private lateinit var questionTextView: TextView
    private lateinit var limitTextView: TextView

    private val quizViewModel: QuizViewModel by lazy {
        ViewModelProvider(this).get(QuizViewModel::class.java)
    }

    @SuppressLint("RestrictedApi")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(TAG, "onCreate(Bundle?) called")
        setContentView(R.layout.activity_main)

        val currentIndex = savedInstanceState?.getInt(KEY_INDEX, 0) ?: 0
        quizViewModel.currentIndex = currentIndex

        counter = Counter()

        trueButton = findViewById(R.id.true_button)
        falseButton = findViewById(R.id.false_button)
        idkButton = findViewById(R.id.idk_button)
        nextButton = findViewById(R.id.next_button)
        cheatButton = findViewById(R.id.cheat_button)
        limitTextView = findViewById(R.id.limit_text_view)
        prevButton = findViewById(R.id.prev_button)
        questionTextView = findViewById(R.id.question_text_view)

        prevButton.setEnabled(false)
        if (quizViewModel.currentIndex == 0) {
            prevButton.setEnabled(false)}
        else {
            prevButton.setEnabled(true)
        }

        if (quizViewModel.currentIndex == quizViewModel.questionBankSize-1) {
            nextButton.setEnabled(false)}
        else {
            nextButton.setEnabled(true)
        }

        quizViewModel.buttonEnabled.observe(this, Observer { enabled ->
            trueButton.setEnabled(enabled)
        })

        trueButton.setOnClickListener { view: View ->
            checkAnswer(true)
            trueButton.setEnabled(false)
            falseButton.setEnabled(false)
            quizViewModel.onLoginButtonClicked()
            if (quizViewModel.limitCheat == 0) {
                cheatButton.setEnabled(false)
            }
        }

        quizViewModel.buttonEnabled.observe(this, Observer { enabled ->
            falseButton.setEnabled(enabled)
        })

        falseButton.setOnClickListener { view: View ->
            checkAnswer(false)
            trueButton.setEnabled(false)
            falseButton.setEnabled(false)
            quizViewModel.onLoginButtonClicked()
            if (quizViewModel.limitCheat == 0) {
                cheatButton.setEnabled(false)
            }
        }

        idkButton.setOnClickListener { view: View ->

            Toast.makeText(
                this,
                R.string.neutral_toast,
                Toast.LENGTH_LONG
            )
                .show()
        }

        questionTextView.setOnClickListener {

            quizViewModel.moveToNext()
            updateQuestion()
            trueButton.setEnabled(true)
            falseButton.setEnabled(true)
            prevButton.setEnabled(true)
            quizViewModel.onDeLoginButtonClicked()
            quizViewModel.isCheater = false
            if (quizViewModel.currentIndex == quizViewModel.questionBankSize-1) {
                nextButton.setEnabled(false)
            }
            if (quizViewModel.currentIndex == quizViewModel.questionBankSize-1) {
                questionTextView.setEnabled(false)
            }
        }

        nextButton.setOnClickListener {

            quizViewModel.moveToNext()
            updateQuestion()
            trueButton.setEnabled(true)
            falseButton.setEnabled(true)
            prevButton.setEnabled(true)
            quizViewModel.onDeLoginButtonClicked()
            quizViewModel.isCheater = false
            if (quizViewModel.currentIndex == quizViewModel.questionBankSize-1) {
                nextButton.setEnabled(false)
            }
            if (quizViewModel.currentIndex == quizViewModel.questionBankSize-1) {
                questionTextView.setEnabled(false)
            }
        }

        limitTextView.text = ("Лимит : ${quizViewModel.limitCheat}")

        if (quizViewModel.limitCheat == 0) {
            cheatButton.setEnabled(false)
        }

        cheatButton.setOnClickListener {view ->

            val answerIsTrue =
                quizViewModel.currentQuestionAnswer
            val intent =
                CheatActivity.newIntent(this@MainActivity, answerIsTrue)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val options = ActivityOptions
                .makeClipRevealAnimation(view, 0, 0, view.width, view.height)

            startActivityForResult(intent, REQUEST_CODE_CHEAT, options.toBundle())
            } else {
                startActivityForResult(intent, REQUEST_CODE_CHEAT)
            }
        }

        updateQuestion()

        prevButton.setOnClickListener {

            quizViewModel.moveToPrev()
            updateQuestion()
            nextButton.setEnabled(true)
            questionTextView.setEnabled(true)
            if (quizViewModel.currentIndex == 0) {
                prevButton.setEnabled(false)
            }
        }

        updateQuestion()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?)
    {
        super.onActivityResult(requestCode,
            resultCode, data)

        if (resultCode != Activity.RESULT_OK) {
            return
        }

        if (requestCode == REQUEST_CODE_CHEAT)
        {
            quizViewModel.isCheater =
                data?.getBooleanExtra(EXTRA_ANSWER_SHOWN, false) ?: false
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart() called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume() called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause() called")
    }

    override fun onSaveInstanceState(savedInstanceState: Bundle) {
        super.onSaveInstanceState(savedInstanceState)
        Log.i(TAG, "onSaveInstanceState")
        savedInstanceState.putInt(KEY_INDEX,
            quizViewModel.currentIndex)
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop() called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy() called")
    }

    private fun updateQuestion() {
//        val questionTextResId = questionBank[currentIndex].textResId
        val questionTextResId = quizViewModel.currentQuestionText
        questionTextView.setText(questionTextResId)
    }

    private fun checkAnswer(userAnswer: Boolean) {

        val correctAnswer = quizViewModel.currentQuestionAnswer

        if (userAnswer == correctAnswer) {
            quizViewModel.simpleCount += 1
        }

        val messageResId = when {
            userAnswer == correctAnswer ->
                R.string.correct_toast
            else -> R.string.incorrect_toast
        }

        val messageResIdCheat = if (quizViewModel.isCheater == false) {
            R.string.bravo_toast
        } else {
            quizViewModel.simpleCountCheat += 1
            quizViewModel.limitCheat -= 1
            limitTextView.text = ("Лимит : ${quizViewModel.limitCheat}")
            R.string.judgment_toast
        }
        
        Toast.makeText(
            this, messageResId,
            Toast.LENGTH_LONG
        )
            .show()

        Toast.makeText(
            this, messageResIdCheat,
            Toast.LENGTH_LONG
        ).apply { setGravity(Gravity.TOP, 0, 100)}
            .show()

        Toast.makeText(this, "Всего Подсмотров : ${quizViewModel.simpleCountCheat}",
            Toast.LENGTH_LONG
        ).apply { setGravity(Gravity.BOTTOM, 0, 200)}
            .show()

        if (quizViewModel.currentIndex == quizViewModel.questionBankSize-1) {
            val finRes = (quizViewModel.simpleCount * 100) / (quizViewModel.questionBankSize)
            Toast.makeText(this, "Ваш Результат $finRes %",
                Toast.LENGTH_LONG
            ).apply { setGravity(Gravity.TOP, 0, 200)}
                .show()
        }
    }
    data class Question(@StringRes val textResId: Int, val answer: Boolean)

}

