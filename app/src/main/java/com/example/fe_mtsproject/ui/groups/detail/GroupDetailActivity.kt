package com.example.fe_mtsproject.ui.groups.detail

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.auth.Session
import com.example.fe_mtsproject.data.model.GroupMemberModel
import com.example.fe_mtsproject.data.model.GroupModel
import com.example.fe_mtsproject.data.model.UserModel
import com.example.fe_mtsproject.data.remote.ApiClient
import com.example.fe_mtsproject.databinding.ActivityGroupActivityBinding
import kotlinx.coroutines.launch
import retrofit2.HttpException

class GroupDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGroupActivityBinding
    private lateinit var groupId: String
    private val adapter = ActivitiesAdapter()
    private val membersAdapter = MembersAdapter()
    private var group: GroupModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra("groupId")
        if(id == null){
            finish()
            return
        }
        groupId = id

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.toolbar.setOnMenuItemClickListener { item ->
            if(item.itemId == R.id.action_group_settings){
                Toast.makeText(this, "Group settings isn't built yet.", Toast.LENGTH_SHORT).show()
                true
            }else false
        }

        binding.recyclerActivities.adapter = adapter
        binding.recyclerMembers.adapter = membersAdapter

        binding.elementNavigationHead.tabActivities.setOnClickListener {
            showTab(false)
        }

        binding.elementNavigationHead.tabMembers.setOnClickListener {
            showTab(true)
        }

        binding.buttonNewActivity.setOnClickListener {
            Toast.makeText(this, "New activity isn't built yet.", Toast.LENGTH_SHORT).show()
        }

        binding.elementInviteCode.buttonShareCode.setOnClickListener {
            shareInviteCode()
        }
    }

    override fun onResume() {
        super.onResume()
        loadGroup()
    }

    private fun loadGroup(){
        val userId = Session.userId(this)

        lifecycleScope.launch {
            try{
                val group = ApiClient.groups.getGroupById(groupId)
                val members = getMembers()
                val activities = ApiClient.activities.getActivities(groupId)
                val users = getUsers()
                this@GroupDetailActivity.group = group

                val activeMembers = members.filter { it.status == "active" }
                val role = members.find { it.userId == userId }?.role ?: "member"
                val isManager = role == "owner" || role == "admin"
                val canInvite = isManager || group.membersCanInvite
                val canCreate = role == "owner" || (role == "admin" && group.adminsCanCreateActivities)

                binding.toolbar.title = group.name
                binding.toolbar.subtitle = "${memberText(activeMembers.size)} · ${roleText(role)}"
                binding.elementNavigationHead.tabMembers.text = "Members (${activeMembers.size})"

                binding.elementInviteCode.root.visibility = if (canInvite) View.VISIBLE else View.GONE
                binding.elementInviteCode.textInviteCode.text = group.inviteCode
                binding.buttonNewActivity.visibility = if (canCreate) View.VISIBLE else View.GONE

                val visibleActivities = if (isManager) activities else activities.filter { it.status != "draft" }
                binding.textActivityCount.text = "Activities · ${visibleActivities.size}"
                binding.cardEmptyActivities.visibility = if (visibleActivities.isEmpty()) View.VISIBLE else View.GONE

                val roleOrder = listOf("owner", "admin", "member")
                val memberRows = members
                    .map { member -> MemberRow(member, users.find { it.id == member.userId }) }
                    .sortedWith(compareBy({ roleOrder.indexOf(it.member.role) }, { it.member.status != "active" }, { it.user?.name ?: "" }))
                binding.textMemberCount.text = "Members · ${activeMembers.size}"
                membersAdapter.setData(memberRows, userId)

                val cards = visibleActivities.map { activity ->
                    val teams = ApiClient.teams.getTeams(activity.id.toString())
                    val placed = ApiClient.teams.getTeamMembers(activity.id.toString())
                    ActivityCard(activity, teams, placed)
                }
                adapter.setData(cards, activeMembers.size, userId)
            }catch(e: HttpException){
                Log.e("GroupDetailActivity", "Loading group rejected ${e.code()}", e)
                if(e.code() == 404){
                    Toast.makeText(this@GroupDetailActivity, "This group doesn't exist anymore.", Toast.LENGTH_SHORT).show()
                }else{
                    Toast.makeText(this@GroupDetailActivity, "Couldn't load the group.", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Log.e("GroupDetailActivity", "Loading group failed", e)
                Toast.makeText(this@GroupDetailActivity, "Couldn't reach the server.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun getMembers(): List<GroupMemberModel> {
        return try{
            ApiClient.groupMembers.getGroupMembers(groupId)
        }catch(e: HttpException){
            if(e.code() == 404) emptyList() else throw e
        }
    }

    private suspend fun getUsers(): List<UserModel> {
        return try{
            ApiClient.users.getAllUsers()
        }catch(e: Exception){
            Log.e("GroupDetailActivity", "Loading users failed", e)
            emptyList()
        }
    }

    private fun showTab(members: Boolean){
        val tabs = binding.elementNavigationHead
        val selected = if (members) tabs.tabMembers else tabs.tabActivities
        val other = if (members) tabs.tabActivities else tabs.tabMembers

        selected.setBackgroundResource(R.drawable.bg_segment_selected)
        selected.setTextColor(getColor(R.color.mm_text_primary))
        selected.setTypeface(null, Typeface.BOLD)

        val outValue = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
        other.setBackgroundResource(outValue.resourceId)
        other.setTextColor(getColor(R.color.mm_text_secondary))
        other.setTypeface(null, Typeface.NORMAL)

        binding.sectionActivities.visibility = if (members) View.GONE else View.VISIBLE
        binding.sectionMembers.visibility = if (members) View.VISIBLE else View.GONE
    }

    private fun shareInviteCode(){
        val group = group ?: return
        val code = group.inviteCode
        if(code.isNullOrEmpty()) return

        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "Join ${group.name} on MixNMatch with the invite code: $code")
        startActivity(Intent.createChooser(intent, "Share invite code"))
    }

    private fun memberText(count: Int): String {
        return if (count == 1) "1 member" else "$count members"
    }

    private fun roleText(role: String): String {
        return when (role) {
            "owner" -> "You are the owner"
            "admin" -> "You are an admin"
            else -> "You are a member"
        }
    }
}
