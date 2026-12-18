package com.example.fe_mtsproject.data.ui.Groups

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.auth.Session
import com.example.fe_mtsproject.data.model.GroupModel
import com.example.fe_mtsproject.data.model.UserModel
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.databinding.ActivityMainBinding
import com.example.fe_mtsproject.ui.Groups.CreateGroupActivity
import com.example.fe_mtsproject.ui.Groups.GroupsAdapter
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : AppCompatActivity() {
    private val adapter = GroupsAdapter()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnCreateGroup = findViewById<Button>(R.id.createGroupBtn)
        val rvGroupList = findViewById<RecyclerView>(R.id.groupList)

        rvGroupList.layoutManager = LinearLayoutManager(this)
        rvGroupList.adapter = adapter

        btnCreateGroup.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadHome()
    }

    private fun loadHome() {
        val userId = Session.userId(this) ?: return

        lifecycleScope.launch{
            try{
                val user = ApiClient.users.getUserById(userId.toString())
                val groups = ApiClient.groups.getAllGroups()
                adapter.setData(groups,emptyList(), user)

                findViewById<TextView>(R.id.userGreetings).text = "Good morning, ${user.name}"
                findViewById<TextView>(R.id.userAvatar).text = user.name.take(2).uppercase()
                findViewById<TextView>(R.id.groupCount).text = "Your groups · ${groups.size}"

            }catch (e: Exception){
                Log.e("MainActivity", "Loading home failed", e)
                Toast.makeText(this@MainActivity, "Error", Toast.LENGTH_SHORT).show()
            }
        }
    }
}