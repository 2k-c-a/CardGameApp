package com.example.cardgameapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.cardgameapp.spider.SpiderActivity
import com.example.cardgameapp.freecell.FreeCellActivity


class GameSelectActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_select)

        findViewById<Button>(R.id.btnSpider).setOnClickListener {
            startActivity(Intent(this, SpiderActivity::class.java))
        }

        findViewById<Button>(R.id.btnFreecell).setOnClickListener {
            startActivity(Intent(this, FreeCellActivity::class.java))
        }


    }
}
