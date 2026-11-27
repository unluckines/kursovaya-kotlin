package com.example.jobfinder.presentation.board

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.jobfinder.R
import com.example.jobfinder.data.remote.dto.ResumeDto
import com.example.jobfinder.databinding.ItemResumeBinding
import com.example.jobfinder.util.salaryRangeText

// карточка резюме на доске «Ищу сотрудника»
class ResumeBoardAdapter(
    private val onClick: (ResumeDto) -> Unit
) : RecyclerView.Adapter<ResumeBoardAdapter.Holder>(), BoardAdapter {

    private val items = mutableListOf<ResumeDto>()

    fun submit(list: List<ResumeDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun submitItems(items: List<*>) {
        submit(items.filterIsInstance<ResumeDto>())
    }

    class Holder(val binding: ItemResumeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemResumeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val resume = items[position]
        val b = holder.binding
        b.titleText.text = resume.title
        b.nameText.text = resume.fullName
        b.subtitleText.text = buildString {
            if (resume.city.isNotBlank()) append(resume.city)
            append(" • Опыт: ${resume.experienceYears} лет")
        }
        b.salaryText.text = salaryRangeText(resume.salaryDesired, null)
            .ifEmpty { b.root.context.getString(R.string.empty_salary) }
        showIf(b.skillsText, resume.skills.isNotBlank())
        b.skillsText.text = resume.skills
        showIf(b.descText, resume.description.isNotBlank())
        b.descText.text = resume.description
        b.authorText.text = b.root.context.getString(R.string.author_resume_prefix, resume.authorName)
        b.root.setOnClickListener { onClick(resume) }
    }

    private fun showIf(view: TextView, visible: Boolean) {
        view.visibility = if (visible) View.VISIBLE else View.GONE
    }
}
