package com.example.fe_mtsproject.ui.Groups

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.fe_mtsproject.R
import com.google.android.material.appbar.MaterialToolbar

class GroupDetailActivity : AppCompatActivity(){
    private val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group_activity)


        toolbar.setNavigationOnClickListener {
            finish()
        }
    }
}