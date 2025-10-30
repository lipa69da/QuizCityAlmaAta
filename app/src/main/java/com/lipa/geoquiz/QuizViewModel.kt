package com.lipa.geoquiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import com.lipa.geoquiz.MainActivity.Question
import android.os.Build

class QuizViewModel : ViewModel() {

    var currentIndex: Int = 0

    var isCheater = false

    private val questionBank = listOf(
        Question(
            R.string.question_australia,
            true
        ),
        Question(
            R.string.question_oceans,
            true
        ),
        Question(
            R.string.question_mideast,
            false
        ),
        Question(
            R.string.question_africa,
            false
        ),
        Question(
            R.string.question_americas,
            true
        ),
        Question(
            R.string.question_asia,
            true
        )
    )

    val currentQuestionAnswer: Boolean
        get() = questionBank[currentIndex].answer
    val currentQuestionText: Int
        get() = questionBank[currentIndex].textResId
    val questionBankSize: Int = questionBank.size

    var simpleCount : Int = 0

    var simpleCountCheat : Int = 0

    val apiLevel = Build.VERSION.SDK_INT

    var limitCheat : Int = 3

    private val _buttonEnabled: MutableLiveData<Boolean> = MutableLiveData(true)
    val buttonEnabled: LiveData<Boolean> = _buttonEnabled

    fun setButtonEnabled(enabled: Boolean) {
        _buttonEnabled.value = enabled
    }

    fun onLoginButtonClicked() {
            setButtonEnabled(false)
        }

    fun onDeLoginButtonClicked() {
        setButtonEnabled(true)
    }

    fun moveToNext() {
        currentIndex = (currentIndex + 1) %
                questionBank.size
    }

    fun moveToPrev() {
        currentIndex = (currentIndex - 1) %
                questionBank.size
    }
}
