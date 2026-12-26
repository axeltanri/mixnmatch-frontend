package com.example.fe_mtsproject.ui.groups.detail

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.fe_mtsproject.R
import com.example.fe_mtsproject.data.model.ActivityModel
import com.example.fe_mtsproject.data.model.TeamMemberModel
import com.example.fe_mtsproject.data.model.TeamModel
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

data class ActivityCard(
    val activity: ActivityModel,
    val teams: List<TeamModel>,
    val placed: List<TeamMemberModel>
)

class ActivitiesAdapter: RecyclerView.Adapter<ActivitiesAdapter.ViewHolder>() {
    private var _cardList = listOf<ActivityCard>()
    private var _memberCount = 0
    private var _userId: UUID? = null

    private val tileColors = listOf(
        R.color.mm_avatar_indigo, R.color.mm_avatar_sky, R.color.mm_avatar_green,
        R.color.mm_avatar_amber, R.color.mm_avatar_pink, R.color.mm_avatar_violet, R.color.mm_avatar_teal
    )
    private val deadlineFormat = DateTimeFormatter.ofPattern("EEE, d MMM · HH:mm", Locale.ENGLISH)

    fun setData(cards: List<ActivityCard>, memberCount: Int, userId: UUID?){
        _cardList = cards
        _memberCount = memberCount
        _userId = userId
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.element_activitiy_cards, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val card = _cardList[position]
        val activity = card.activity
        val context = holder.itemView.context
        val slots = card.teams.sumOf { it.capacity }
        val openSlots = (slots - card.placed.size).coerceAtLeast(0)

        holder.tvActivityTile.text = activity.name.take(1).uppercase()
        holder.tvActivityTile.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, tileColors[Math.floorMod(activity.name.hashCode(), tileColors.size)])
        )
        holder.tvActivityName.text = activity.name
        holder.tvActivityInfo.text = teamInfo(card.teams)

        holder.tvOpenSlots.visibility = View.VISIBLE
        holder.progress.visibility = View.VISIBLE
        holder.tvPlaced.setTextColor(ContextCompat.getColor(context, R.color.mm_text_primary))
        holder.progress.max = _memberCount.coerceAtLeast(1)
        holder.progress.progress = card.placed.size

        if(activity.status == "picking"){
            setBadge(holder, "Picking open", R.color.mm_warning_soft, R.color.mm_orange)
            holder.tvPlaced.text = "${card.placed.size} of $_memberCount placed"
            holder.tvOpenSlots.text = "$openSlots open slots"
            holder.progress.setIndicatorColor(ContextCompat.getColor(context, R.color.mm_primary))

            val deadline = formatDeadline(activity.pickDeadline)
            if(deadline != null){
                setFooter(holder, "Picking closes $deadline", R.drawable.ic_clock_warning, R.color.mm_orange)
            }else{
                setFooter(holder, "Picking is open", R.drawable.ic_clock_warning, R.color.mm_orange)
            }
        }else if(activity.status == "final"){
            setBadge(holder, "Teams final", R.color.mm_success_soft, R.color.mm_green)
            holder.tvPlaced.text = "${card.placed.size} of $_memberCount placed"
            holder.tvOpenSlots.text = "Done"
            holder.progress.setIndicatorColor(ContextCompat.getColor(context, R.color.mm_green))

            val myTeamId = card.placed.find { it.userId == _userId }?.teamId
            val myTeam = card.teams.find { it.id == myTeamId }
            if(myTeam != null){
                setFooter(holder, "You are in ${myTeam.name}", R.drawable.ic_check_primary, R.color.mm_primary)
            }else{
                setFooter(holder, "You are not in a team", R.drawable.ic_clock_muted, R.color.mm_text_secondary)
            }
        }else{
            setBadge(holder, "Draft", R.color.mm_heat_0, R.color.mm_text_secondary)
            holder.tvPlaced.text = "Draft · $slots slots for $_memberCount members"
            holder.tvPlaced.setTextColor(ContextCompat.getColor(context, R.color.mm_orange))
            holder.tvOpenSlots.visibility = View.GONE
            holder.progress.visibility = View.GONE
            setFooter(holder, "Only owner and admins can see this", R.drawable.ic_clock_muted, R.color.mm_text_secondary)
        }
    }

    override fun getItemCount(): Int = _cardList.size

    private fun setBadge(holder: ViewHolder, text: String, background: Int, textColor: Int){
        val context = holder.itemView.context
        holder.tvBadgeStatus.text = text
        holder.tvBadgeStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, background))
        holder.tvBadgeStatus.setTextColor(ContextCompat.getColor(context, textColor))
    }

    private fun setFooter(holder: ViewHolder, text: String, icon: Int, textColor: Int){
        holder.tvFooter.text = text
        holder.tvFooter.setTextColor(ContextCompat.getColor(holder.itemView.context, textColor))
        holder.tvFooter.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0)
    }

    private fun teamInfo(teams: List<TeamModel>): String {
        if(teams.isEmpty()) return "No teams yet"

        val count = if (teams.size == 1) "1 team" else "${teams.size} teams"
        val min = teams.minOf { it.capacity }
        val max = teams.maxOf { it.capacity }
        val size = if(min == max){
            "$max per team"
        }else if(max - min == 1){
            "$min or $max per team"
        }else{
            "up to $max per team"
        }
        return "$count · $size"
    }

    private fun formatDeadline(date: String?): String? {
        if(date == null) return null

        return try{
            deadlineFormat.format(Instant.parse(date).atZone(ZoneId.systemDefault()))
        }catch(e: Exception){
            null
        }
    }

    class ViewHolder (view: View): RecyclerView.ViewHolder(view){
        val tvActivityTile: TextView = view.findViewById(R.id.activity_tile)
        val tvActivityName: TextView = view.findViewById(R.id.text_activity_name)
        val tvActivityInfo: TextView = view.findViewById(R.id.text_activity_info)
        val tvBadgeStatus: TextView = view.findViewById(R.id.badge_status)
        val tvPlaced: TextView = view.findViewById(R.id.text_placed)
        val tvOpenSlots: TextView = view.findViewById(R.id.text_open_slots)
        val progress: LinearProgressIndicator = view.findViewById(R.id.progress)
        val tvFooter: TextView = view.findViewById(R.id.text_footer)
    }
}
