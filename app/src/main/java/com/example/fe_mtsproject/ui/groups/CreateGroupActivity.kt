package com.example.fe_mtsproject.ui.groups

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.fe_mtsproject.data.auth.Session
import com.example.fe_mtsproject.data.model.CreateGroupMemberRequest
import com.example.fe_mtsproject.data.model.CreateGroupRequest
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.databinding.ActivityCreateGroupBinding
import kotlinx.coroutines.launch
import retrofit2.HttpException

class CreateGroupActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateGroupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.buttonCreateGroup.setOnClickListener {
            createGroup()
        }

        binding.inputGroupName.setOnEditorActionListener { _, actionId, _ ->
            if(actionId == EditorInfo.IME_ACTION_DONE){
                createGroup()
                true
            }else false
        }

        binding.inputGroupName.doOnTextChanged { _, _, _, _ -> binding.layoutGroupName.error = null }
    }

    private fun createGroup(){
        val name = binding.inputGroupName.text.toString().trim()
        if(name.isEmpty()){
            binding.layoutGroupName.error = "Enter a group name"
            return
        }

        val userId = Session.userId(this)
        if(userId == null){
            Toast.makeText(this, "Please log in again.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = CreateGroupRequest(
            name,
            binding.switchNeedApproval.isChecked,
            binding.switchMembersInvite.isChecked,
            binding.switchAdminsCreate.isChecked
        )

        lifecycleScope.launch {
            setLoading(true)
            try{
                val group = ApiClient.groups.createGroup(request)
                ApiClient.groupMembers.createGroupMember(
                    CreateGroupMemberRequest(group.id, userId, "owner", "active")
                )

                Toast.makeText(this@CreateGroupActivity, "Created ${group.name}", Toast.LENGTH_SHORT).show()
                finish()
            }catch(e: HttpException){
                Log.e("CreateGroupActivity", "Create group rejected ${e.code()}", e)
                if(e.code() == 400){
                    Toast.makeText(this@CreateGroupActivity, "Check the group name and try again.", Toast.LENGTH_SHORT).show()
                }else if(e.code() == 401){
                    Toast.makeText(this@CreateGroupActivity, "Your session expired. Please log in again.", Toast.LENGTH_SHORT).show()
                }else{
                    Toast.makeText(this@CreateGroupActivity, "Couldn't create the group. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Log.e("CreateGroupActivity", "Create group failed", e)
                Toast.makeText(this@CreateGroupActivity, "Couldn't reach the server.", Toast.LENGTH_SHORT).show()
            }finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        binding.buttonCreateGroup.isEnabled = !loading
        binding.buttonCreateGroup.text = if (loading) "" else "Create group"
        binding.inputGroupName.isEnabled = !loading
    }
}
