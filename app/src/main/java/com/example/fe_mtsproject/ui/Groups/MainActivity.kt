package com.example.fe_mtsproject.data.ui.Groups

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.model.GroupModel
import com.example.fe_mtsproject.data.model.UserModel
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.ui.Groups.GroupsAdapter
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvUserGreetings = findViewById<TextView>(R.id.userGreetings)
        val tvGroupCount = findViewById<TextView>(R.id.groupCount)
        val searchBar = findViewById<EditText>(R.id.etSearchCard)
        val btnCreateGroup = findViewById<Button>(R.id.createGroupBtn)
        val btnJoinCodeGroup = findViewById<Button>(R.id.joinCodeGroupBtn)
        val navigationBarView = findViewById<BottomNavigationView>(R.id.bottomNav)
        val rvGroupList = findViewById<RecyclerView>(R.id.groupList)

        val adapter = GroupsAdapter()
        rvGroupList.layoutManager = LinearLayoutManager(this)
        rvGroupList.adapter = adapter

        lifecycleScope.launch{
            try{
//                val user = UserModel(UUID.randomUUID(), "Rina", "rina@example.com", "", LocalDate.now())
//                val groups = listOf(
//                    GroupModel(UUID.randomUUID(), "Class 12A", "X7K-Q2M", false, false, true, LocalDate.now()),
//                    GroupModel(UUID.randomUUID(), "Robotics Club", "ABC-101", false, false, true, LocalDate.now())
//                )
//
                val user = ApiClient.users.getUserById("1")
                val groups = ApiClient.groups.getAllGroups()
                adapter.setData(groups,emptyList(), user)

                tvUserGreetings.text = "Good morning, ${user.name}"
                findViewById<TextView>(R.id.userAvatar).text = user.name.take(2).uppercase()
                tvGroupCount.text = "Your groups · ${groups.size}"

            }catch (e: Exception){
                Toast.makeText(this@MainActivity, "Error", Toast.LENGTH_SHORT).show()
            }
        }

    }
}