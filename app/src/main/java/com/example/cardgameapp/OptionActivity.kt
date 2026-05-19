package com.example.cardgameapp

import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cardgameapp.spider.SpiderDifficulty
import com.example.cardgameapp.util.DifficultySettings

class OptionActivity : AppCompatActivity() {

    private lateinit var radioGroup: RadioGroup
    private lateinit var easyButton: RadioButton
    private lateinit var normalButton: RadioButton
    private lateinit var hardButton: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_option)

        radioGroup = findViewById(R.id.SpiderDifSet)
        easyButton = findViewById(R.id.easy)
        normalButton = findViewById(R.id.normal)
        hardButton = findViewById(R.id.hard)

        // 현재 저장된 난이도 불러와 체크
        when (DifficultySettings.getDifficulty(this)) {
            SpiderDifficulty.EASY -> easyButton.isChecked = true
            SpiderDifficulty.MEDIUM -> normalButton.isChecked = true
            SpiderDifficulty.HARD -> hardButton.isChecked = true
        }

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val selectedDifficulty = when (checkedId) {
                R.id.easy -> SpiderDifficulty.EASY
                R.id.normal -> SpiderDifficulty.MEDIUM
                R.id.hard -> SpiderDifficulty.HARD
                else -> SpiderDifficulty.EASY
            }

            DifficultySettings.saveDifficulty(this, selectedDifficulty)
            Toast.makeText(this, "난이도 '${selectedDifficulty.name}' 로 설정되었습니다.", Toast.LENGTH_SHORT).show()
        }

    }

}
