package ru.university.taskcalendar.ui.calendar

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.university.taskcalendar.R
import ru.university.taskcalendar.databinding.ItemCalendarDayBinding
import java.time.LocalDate

class CalendarAdapter(
    private val onDateClick: (LocalDate) -> Unit
) : ListAdapter<CalendarDay, CalendarAdapter.DayViewHolder>(DayDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemCalendarDayBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DayViewHolder(
        private val binding: ItemCalendarDayBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CalendarDay) = with(binding) {
            val date = item.date
            if (date == null) {
                textDayNumber.text = ""
                textDayNumber.background = null
                viewTaskDot.visibility = View.INVISIBLE
                root.setOnClickListener(null)
                root.isClickable = false
                return@with
            }

            textDayNumber.text = date.dayOfMonth.toString()
            val ctx = root.context

            when {
                item.isSelected -> {
                    textDayNumber.setBackgroundResource(R.drawable.bg_calendar_day_selected)
                    textDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.on_primary))
                    textDayNumber.setTypeface(null, Typeface.BOLD)
                }
                item.isToday -> {
                    textDayNumber.setBackgroundResource(R.drawable.bg_calendar_day_today)
                    textDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.on_primary_container))
                    textDayNumber.setTypeface(null, Typeface.BOLD)
                }
                else -> {
                    textDayNumber.background = null
                    textDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.on_surface))
                    textDayNumber.setTypeface(null, Typeface.NORMAL)
                }
            }

            viewTaskDot.visibility = if (item.hasTasks) View.VISIBLE else View.INVISIBLE

            root.isClickable = true
            root.setOnClickListener { onDateClick(date) }
        }
    }

    private object DayDiffCallback : DiffUtil.ItemCallback<CalendarDay>() {
        override fun areItemsTheSame(oldItem: CalendarDay, newItem: CalendarDay): Boolean =
            oldItem.date == newItem.date

        override fun areContentsTheSame(oldItem: CalendarDay, newItem: CalendarDay): Boolean =
            oldItem == newItem
    }
}
