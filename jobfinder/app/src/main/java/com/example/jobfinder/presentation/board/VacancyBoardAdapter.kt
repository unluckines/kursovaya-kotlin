package com.example.jobfinder.presentation.board

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.jobfinder.R
import com.example.jobfinder.data.remote.dto.VacancyDto
import com.example.jobfinder.databinding.ItemVacancyBinding
import com.example.jobfinder.util.Labels
import com.example.jobfinder.util.salaryRangeText

// карточка вакансии на доске «Ищу работу»
class VacancyBoardAdapter(
    private val onClick: (VacancyDto) -> Unit
) : RecyclerView.Adapter<VacancyBoardAdapter.Holder>(), BoardAdapter {

    private val items = mutableListOf<VacancyDto>()

    fun submit(list: List<VacancyDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun submitItems(items: List<*>) {
        submit(items.filterIsInstance<VacancyDto>())
    }

    class Holder(val binding: ItemVacancyBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemVacancyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val vacancy = items[position]
        val b = holder.binding
        b.titleText.text = vacancy.title
        b.subtitleText.text = buildString {
            append(vacancy.company)
            if (vacancy.city.isNotBlank()) append(" • ").append(vacancy.city)
        }
        b.salaryText.text = salaryRangeText(vacancy.salaryMin, vacancy.salaryMax)
            .ifEmpty { b.root.context.getString(R.string.empty_salary) }
        b.chipsText.text = buildString {
            append(Labels.experienceLabel(vacancy.experience))
            append(" • ").append(Labels.scheduleLabel(vacancy.schedule))
        }
        showIf(b.descText, vacancy.description.isNotBlank())
        b.descText.text = vacancy.description
        b.authorText.text = b.root.context.getString(R.string.author_prefix, vacancy.authorName)
        b.root.setOnClickListener { onClick(vacancy) }
    }

    private fun showIf(view: TextView, visible: Boolean) {
        view.visibility = if (visible) View.VISIBLE else View.GONE
    }
}
