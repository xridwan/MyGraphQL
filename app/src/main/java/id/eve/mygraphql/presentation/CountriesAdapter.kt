package id.eve.mygraphql.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.eve.mygraphql.databinding.ViewItemCountryBinding
import id.eve.mygraphql.domain.SimpleCountry

class CountriesAdapter :
    ListAdapter<SimpleCountry, CountriesAdapter.CountriesViewHolder>(DiffCallback) {

    var onItemClick: ((SimpleCountry) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CountriesViewHolder {
        val binding = ViewItemCountryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CountriesViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CountriesViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class CountriesViewHolder(
        private val binding: ViewItemCountryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SimpleCountry) {
            binding.tvEmoji.text = item.emoji
            binding.tvCountry.text = item.name

            binding.root.setOnClickListener {
                onItemClick?.invoke(item)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<SimpleCountry>() {
            override fun areItemsTheSame(
                oldItem: SimpleCountry,
                newItem: SimpleCountry
            ): Boolean {
                return oldItem.code == newItem.code
            }

            override fun areContentsTheSame(
                oldItem: SimpleCountry,
                newItem: SimpleCountry
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}