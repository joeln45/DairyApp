package android.cs.stir.ac.uk.diaryapp.adapters

import android.cs.stir.ac.uk.diaryapp.databinding.ItemDiaryEntryBinding
import android.cs.stir.ac.uk.diaryapp.databinding.ItemSectionHeaderBinding
import android.cs.stir.ac.uk.diaryapp.models.DiaryEntry
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load

class DiaryEntryAdapter(
    private val onMenuClick: (View, DiaryEntry) -> Unit
) : ListAdapter<DiaryListItem, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is DiaryListItem.Header -> TYPE_HEADER
        is DiaryListItem.Entry -> TYPE_ENTRY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(
                ItemSectionHeaderBinding.inflate(inflater, parent, false)
            )
            TYPE_ENTRY -> EntryViewHolder(
                ItemDiaryEntryBinding.inflate(inflater, parent, false),
                onMenuClick
            )
            else -> error("Unknown viewType: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is DiaryListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is DiaryListItem.Entry -> (holder as EntryViewHolder).bind(item.entry)
        }
    }

    class HeaderViewHolder(private val binding: ItemSectionHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DiaryListItem.Header) {
            binding.tvSectionHeader.text = item.label
        }
    }

    class EntryViewHolder(
        private val binding: ItemDiaryEntryBinding,
        private val onMenuClick: (View, DiaryEntry) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: DiaryEntry) {
            binding.tvEntryDate.text =
                if (entry.isFavorite) "⭐  ${entry.date}" else entry.date
            binding.tvEntryContent.text = entry.content

            entry.mood?.let {
                binding.tvEntryMood.text = it.label
                binding.tvEntryMood.visibility = View.VISIBLE
                binding.tvEntryEmoji.text = it.emoji
                binding.tvEntryEmoji.visibility = View.VISIBLE
            } ?: run {
                binding.tvEntryMood.visibility = View.GONE
                binding.tvEntryEmoji.visibility = View.GONE
            }

            if (entry.tags.isNotEmpty()) {
                binding.tvEntryTags.text = entry.tags.joinToString("  ") { "#$it" }
                binding.tvEntryTags.visibility = View.VISIBLE
            } else {
                binding.tvEntryTags.visibility = View.GONE
            }

            // Photo via Coil — full-width hero at the top of the card.
            if (entry.photoUri != null) {
                binding.ivEntryPhoto.visibility = View.VISIBLE
                binding.ivEntryPhoto.load(entry.photoUri) {
                    crossfade(true)
                }
            } else {
                binding.ivEntryPhoto.visibility = View.GONE
            }

            binding.btnEntryMenu.setOnClickListener { onMenuClick(it, entry) }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ENTRY = 1

        val DiffCallback = object : DiffUtil.ItemCallback<DiaryListItem>() {
            override fun areItemsTheSame(oldItem: DiaryListItem, newItem: DiaryListItem): Boolean =
                when {
                    oldItem is DiaryListItem.Header && newItem is DiaryListItem.Header ->
                        oldItem.label == newItem.label
                    oldItem is DiaryListItem.Entry && newItem is DiaryListItem.Entry ->
                        oldItem.entry.id == newItem.entry.id
                    else -> false
                }

            override fun areContentsTheSame(oldItem: DiaryListItem, newItem: DiaryListItem): Boolean =
                oldItem == newItem
        }
    }
}

sealed interface DiaryListItem {
    data class Header(val label: String) : DiaryListItem
    data class Entry(val entry: DiaryEntry) : DiaryListItem
}
