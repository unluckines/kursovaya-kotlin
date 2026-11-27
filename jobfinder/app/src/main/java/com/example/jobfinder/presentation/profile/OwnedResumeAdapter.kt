package com.example.jobfinder.presentation.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.jobfinder.R
import com.example.jobfinder.data.remote.dto.ResumeDto
import com.example.jobfinder.databinding.ItemOwnedResumeBinding
import com.example.jobfinder.util.salaryRangeText

// список «ваши резюме» в кабинете: статус и кнопки действий
class OwnedResumeAdapter(
    private val onEdit: (ResumeDto) -> Unit,
    private val onToggle: (ResumeDto) -> Unit,
    private val onDelete: (ResumeDto) -> Unit
) : RecyclerView.Adapter<OwnedResumeAdapter.Holder>() {

    private val items = mutableListOf<ResumeDto>()

    fun submit(list: List<ResumeDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class Holder(val binding: ItemOwnedResumeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemOwnedResumeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val resume = items[position]
        val b = holder.binding
        val published = resume.status == "PUBLISHED"

        b.titleText.text = resume.title
        b.subtitleText.text = buildString {
            append(resume.fullName)
            if (resume.city.isNotBlank()) append(" • ").append(resume.city)
        }
        b.salaryText.text = salaryRangeText(resume.salaryDesired, null)
            .ifEmpty { b.root.context.getString(R.string.empty_salary) }
        b.chipsText.text = "Опыт: ${resume.experienceYears} лет"

        b.statusBadge.text = b.root.context.getString(
            if (published) R.string.published else R.string.draft
        )
        b.statusBadge.setBackgroundResource(
            if (published) R.drawable.bg_badge_published else R.drawable.bg_badge_draft
        )
        b.statusBadge.setTextColor(
            ContextCompat.getColor(b.root.context, R.color.text_primary)
        )

        b.btnEdit.setOnClickListener { onEdit(resume) }
        b.btnToggle.setOnClickListener { onToggle(resume) }
        b.btnDelete.setOnClickListener { onDelete(resume) }
        b.btnToggle.setImageResource(
            if (published) R.drawable.ic_eye_off else R.drawable.ic_eye
        )
        b.btnToggle.contentDescription = b.root.context.getString(R.string.desc_toggle_status)
    }
}
