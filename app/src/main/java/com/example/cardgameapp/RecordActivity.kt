package com.example.cardgameapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.example.cardgameapp.model.record.FreeCellGameRecord
import com.example.cardgameapp.model.record.GameRecord
import com.example.cardgameapp.model.record.SpiderGameRecord
import com.example.cardgameapp.util.RecordStorage

class RecordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record)

        val listView = findViewById<ListView>(R.id.lvRecords)


        val spiderRecords = RecordStorage.getRecords(this, "Spider")
        val freecellRecords = RecordStorage.getRecords(this, "FreeCell")
        val records = spiderRecords + freecellRecords

        val displayList = records.map {
            when(it) {
                is SpiderGameRecord -> "Spider - ${it.difficulty.name} - ${it.date} - ${it.durationSeconds}초 - ${it.score}점"
                is FreeCellGameRecord -> "FreeCell - ${it.date} - ${it.durationSeconds}초 - ${it.moveCount} 이동"
                else -> "${it.gameType} - ${it.date} - ${it.durationSeconds}초"
            }
        }


        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            displayList
        )

        listView.adapter = adapter
    }
}
