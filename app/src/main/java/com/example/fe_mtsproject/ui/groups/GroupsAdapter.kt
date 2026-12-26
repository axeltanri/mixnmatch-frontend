package com.example.fe_mtsproject.ui.groups

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.model.ActivityModel
import com.example.fe_mtsproject.data.model.GroupMemberModel
import com.example.fe_mtsproject.data.model.GroupModel
import com.example.fe_mtsproject.data.model.UserModel
import com.example.fe_mtsproject.ui.groups.detail.GroupDetailActivity

class GroupsAdapter: RecyclerView.Adapter<GroupsAdapter.ViewHolder>() {
    private var _groupList = listOf<GroupModel>()
    private var _groupMemberList = listOf<GroupMemberModel>()
    private var _activityList = listOf<ActivityModel>()
    private var _user: UserModel? = null

    fun setData(groups: List<GroupModel>, members: List<GroupMemberModel>, user: UserModel){
        _groupList = groups
        _groupMemberList = members
        _user = user
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.element_groupcard,parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val groupDetail = _groupList[position]
        val userRoleDetail = _groupMemberList.find {
         it.groupId == groupDetail.id && it.userId == _user?.id
        }
        val activityInGroup = _activityList.groupBy { it.groupId }
        Log.d("activityInGroup", activityInGroup.toString())


        holder.tvGroupTitle.text = groupDetail.name
        holder.tvBadgeRole.text = userRoleDetail?.role ?: "Member"
        holder.tvGroupTile.text = groupDetail.name.take(2).uppercase()
        holder.tvGroupInfo.text = _groupMemberList.size.toString() + " member(s) · " + activityInGroup.size + " activities"

        holder.tvGroupNotification.visibility = View.GONE

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, GroupDetailActivity::class.java)
                .putExtra("groupId", groupDetail.id.toString())
            holder.itemView.context.startActivity(intent)
        }
    }
    override fun getItemCount(): Int = _groupList.size


    class ViewHolder (view: View): RecyclerView.ViewHolder(view){
        val tvGroupTile: TextView = view.findViewById(R.id.groupTile)
        val tvGroupTitle: TextView = view.findViewById(R.id.groupTitle)
        val tvBadgeRole: TextView = view.findViewById(R.id.badge_role)
        val tvGroupInfo: TextView = view.findViewById(R.id.groupInfo)
        val tvGroupNotification: TextView = view.findViewById(R.id.groupNotification)
    }

}
