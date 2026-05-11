package android.cs.stir.ac.uk.diaryapp.adapters

import android.cs.stir.ac.uk.diaryapp.R
import android.cs.stir.ac.uk.diaryapp.databinding.ItemHeatmapCellBinding
import android.cs.stir.ac.uk.diaryapp.viewmodels.HeatmapCell
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class HeatmapAdapter : ListAdapter<HeatmapCell, HeatmapAdapter.CellViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CellViewHolder {
        val binding = ItemHeatmapCellBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CellViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CellViewHolder, position: Int) =
        holder.bind(getItem(position))

    class CellViewHolder(private val binding: ItemHeatmapCellBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cell: HeatmapCell) {
            val colorRes = when (cell.intensity()) {
                0 -> R.color.heatmap_0
                1 -> R.color.heatmap_1
                2 -> R.color.heatmap_2
                3 -> R.color.heatmap_3
                else -> R.color.heatmap_4
            }
            val color = ContextCompat.getColor(binding.root.context, colorRes)
            binding.cellView.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 6f * binding.root.resources.displayMetrics.density
                setColor(color)
            }
            binding.cellView.contentDescription =
                "${cell.date}: ${cell.entryCount} entries"
        }
    }

    private object Diff : DiffUtil.ItemCallback<HeatmapCell>() {
        override fun areItemsTheSame(o: HeatmapCell, n: HeatmapCell) = o.date == n.date
        override fun areContentsTheSame(o: HeatmapCell, n: HeatmapCell) = o == n
    }
}
