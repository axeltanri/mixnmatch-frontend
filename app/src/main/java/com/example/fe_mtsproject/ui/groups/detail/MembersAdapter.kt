package com.example.fe_mtsproject.ui.groups.detail

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.model.GroupMemberModel
import com.example.fe_mtsproject.data.model.UserModel
import java.util.UUID

data class MemberRow(
    val member: GroupMemberModel,
    val user: UserModel?
)

class MembersAdapter: RecyclerView.Adapter<MembersAdapter.ViewHolder>() {
    private var _memberList = listOf<MemberRow>()
    private var _userId: UUID? = null

    private val avatarColors = listOf(
        R.color.mm_avatar_red, R.color.mm_avatar_indigo, R.color.mm_avatar_sky,
        R.color.mm_avatar_amber, R.color.mm_avatar_green, R.color.mm_avatar_pink, R.color.mm_avatar_violet
    )

    fun setData(members: List<MemberRow>, userId: UUID?){
        _memberList = members
        _userId = userId
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.element_role_member, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val row = _memberList[position]
        val context = holder.itemView.context
        val name = row.user?.name ?: "Unknown user"

        holder.tvAvatar.text = name.take(2).uppercase()
        holder.tvAvatar.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, avatarColors[Math.floorMod(name.hashCode(), avatarColors.size)])
        )
        holder.tvName.text = name

        if(row.member.userId == _userId){
            holder.tvStatus.visibility = View.VISIBLE
            holder.tvStatus.text = "You"
        }else if(row.member.status == "pending"){
            holder.tvStatus.visibility = View.VISIBLE
            holder.tvStatus.text = "Waiting for approval"
        }else{
            holder.tvStatus.visibility = View.GONE
        }

        if(row.member.role == "owner"){
            setBadge(holder, "Owner", R.color.mm_primary_soft, R.color.mm_primary)
        }else if(row.member.role == "admin"){
            setBadge(holder, "Admin", R.color.mm_success_soft, R.color.mm_green)
        }else{
            setBadge(holder, "Member", R.color.mm_heat_0, R.color.mm_text_secondary)
        }

        holder.divider.visibility = if (position == _memberList.size - 1) View.GONE else View.VISIBLE
    }

    override fun getItemCount(): Int = _memberList.size

    private fun setBadge(holder: ViewHolder, text: String, background: Int, textColor: Int){
        val context = holder.itemView.context
        holder.tvBadgeRole.text = text
        holder.tvBadgeRole.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, background))
        holder.tvBadgeRole.setTextColor(ContextCompat.getColor(context, textColor))
    }

    class ViewHolder (view: View): RecyclerView.ViewHolder(view){
        val tvAvatar: TextView = view.findViewById(R.id.avatar)
        val tvName: TextView = view.findViewById(R.id.text_role_name)
        val tvStatus: TextView = view.findViewById(R.id.text_role_status)
        val tvBadgeRole: TextView = view.findViewById(R.id.badge_role)
        val divider: View = view.findViewById(R.id.divider)
    }
}
