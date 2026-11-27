package com.example.jobfinder.presentation.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.jobfinder.R
import com.example.jobfinder.data.remote.dto.VacancyDto
import com.example.jobfinder.databinding.ItemOwnedVacancyBinding
import com.example.jobfinder.util.Labels
import com.example.jobfinder.util.salaryRangeText

// список «ваши вакансии» в кабинете: статус и кнопки действий
class OwnedVacancyAdapter(
    private val onEdit: (VacancyDto) -> Unit,
    private val onToggle: (VacancyDto) -> Unit,
    private val onDelete: (VacancyDto) -> Unit
) : RecyclerView.Adapter<OwnedVacancyAdapter.Holder>() {

    private val items = mutableListOf<VacancyDto>()

    fun submit(list: List<VacancyDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class Holder(val binding: ItemOwnedVacancyBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemOwnedVacancyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val vacancy = items[position]
        val b = holder.binding
        val published = vacancy.status == "PUBLISHED"

        b.titleText.text = vacancy.title
        b.subtitleText.text = buildString {
            append(vacancy.company)
            if (vacancy.city.isNotBlank()) append(" • ").append(vacancy.city)
        }
        b.salaryText.text = salaryRangeText(vacancy.salaryMin, vacancy.salaryMax)
            .ifEmpty { b.root.context.getString(R.string.empty_salary) }

        b.statusBadge.text = b.root.context.getString(
            if (published) R.string.published else R.string.draft
        )
        b.statusBadge.setBackgroundResource(
            if (published) R.drawable.bg_badge_published else R.drawable.bg_badge_draft
        )
        b.statusBadge.setTextColor(
            ContextCompat.getColor(b.root.context, R.color.text_primary)
        )

        b.btnEdit.setOnClickListener { onEdit(vacancy) }
        b.btnToggle.setOnClickListener { onToggle(vacancy) }
        b.btnDelete.setOnClickListener { onDelete(vacancy) }
        b.btnToggle.setImageResource(
            if (published) R.drawable.ic_eye_off else R.drawable.ic_eye
        )
        b.btnToggle.contentDescription = b.root.context.getString(R.string.desc_toggle_status)
        b.chipsText.text = buildString {
            append(Labels.experienceLabel(vacancy.experience))
            append(" • ").append(Labels.scheduleLabel(vacancy.schedule))
        }
    }
}
