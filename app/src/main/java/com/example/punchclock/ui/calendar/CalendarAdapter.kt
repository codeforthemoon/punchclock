package com.example.punchclock.ui.calendar

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.punchclock.R
import com.example.punchclock.data.PunchRecord
import com.example.punchclock.databinding.ItemDayBinding
import com.example.punchclock.databinding.ItemWeekdayBinding
import com.example.punchclock.util.AppSettings
import com.example.punchclock.util.DateTimeUtil

class CalendarAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val cells = mutableListOf<CalendarCell>()
    private var recordMap: Map<String, List<PunchRecord>> = emptyMap()

    fun submit(cellsNew: List<CalendarCell>, records: List<PunchRecord>) {
        cells.clear()
        cells.addAll(cellsNew)
        recordMap = records.groupBy { it.dateKey }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = cells[position].viewType

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == CalendarCell.TYPE_WEEKDAY) {
            val vb = ItemWeekdayBinding.inflate(inflater, parent, false)
            WeekdayVH(vb)
        } else {
            val vb = ItemDayBinding.inflate(inflater, parent, false)
            DayVH(vb)
        }
    }

    override fun getItemCount(): Int = cells.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val cell = cells[position]

        if (holder is WeekdayVH) {
            holder.vb.tvWeekday.text = cell.label ?: ""
            return
        }

        if (holder is DayVH) {
            val day = cell.dayNumber
            val key = cell.dateKey

            holder.vb.tvDay.text = day?.toString() ?: ""
            if (key == null || day == null) {
                holder.vb.tvRecords.text = ""
                holder.vb.root.background =
                    ContextCompat.getDrawable(holder.itemView.context, R.drawable.bg_calendar_cell)
                return
            }

            val records = recordMap[key].orEmpty()

            // ✅ 用固定绑定Key判断是否打卡
            val hasPunch = records.any {
                it.buttonName == AppSettings.BTN1_KEY || it.buttonName == AppSettings.BTN2_KEY
            }

            holder.vb.root.background = ContextCompat.getDrawable(
                holder.itemView.context,
                if (hasPunch) R.drawable.bg_calendar_cell_punched else R.drawable.bg_calendar_cell
            )

            val r1 = records.firstOrNull { it.buttonName == AppSettings.BTN1_KEY }
            val r2 = records.firstOrNull { it.buttonName == AppSettings.BTN2_KEY }

            val red = ContextCompat.getColor(holder.itemView.context, R.color.red_400)
            val green = ContextCompat.getColor(holder.itemView.context, R.color.emerald_400)

            val recordsLayout = holder.vb.recordsLayout
            recordsLayout.removeAllViews()

            r1?.let {
                val recordView = LinearLayout(holder.itemView.context).apply {
                    orientation = LinearLayout.VERTICAL
                    val dot = TextView(holder.itemView.context).apply {
                        text = "●"
                        setTextColor(red)
                        textSize = 16f
                    }
                    val time = TextView(holder.itemView.context).apply {
                        text = DateTimeUtil.displayTimeOnly(it.timestamp)
                        setTextColor(red)
                        textSize = 12f
                    }
                    addView(dot)
                    addView(time)
                }
                recordsLayout.addView(recordView)
            }

            r2?.let {
                val recordView = LinearLayout(holder.itemView.context).apply {
                    orientation = LinearLayout.VERTICAL
                    val dot = TextView(holder.itemView.context).apply {
                        text = "●"
                        setTextColor(green)
                        textSize = 16f
                    }
                    val time = TextView(holder.itemView.context).apply {
                        text = DateTimeUtil.displayTimeOnly(it.timestamp)
                        setTextColor(green)
                        textSize = 12f
                    }
                    addView(dot)
                    addView(time)
                }
                recordsLayout.addView(recordView)
            }
        }
    }

    class WeekdayVH(val vb: ItemWeekdayBinding) : RecyclerView.ViewHolder(vb.root)
    class DayVH(val vb: ItemDayBinding) : RecyclerView.ViewHolder(vb.root)
}
