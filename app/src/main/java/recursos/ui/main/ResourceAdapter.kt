package recursos.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.recursos.databinding.ItemResourceBinding
import recursos.data.model.Resource

class ResourceAdapter(
    private var items: List<Resource>,
    private val onEdit: (Resource) -> Unit,
    private val onDelete: (Resource) -> Unit,
    private val onOpen: (Resource) -> Unit
) : RecyclerView.Adapter<ResourceAdapter.VH>() {

    inner class VH(val binding: ItemResourceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemResourceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = items[position]
        holder.binding.tvTitle.text = r.title
        holder.binding.tvType.text = r.type
        holder.binding.tvDescription.text = r.description
        holder.binding.btnOpen.setOnClickListener { onOpen(r) }
        holder.binding.btnEdit.setOnClickListener { onEdit(r) }
        holder.binding.btnDelete.setOnClickListener { onDelete(r) }

        val img = r.imageUrl
        if (!img.isNullOrEmpty()) {
            holder.binding.ivCover.load(img) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_report_image)
            }
        } else {
            holder.binding.ivCover.setImageResource(android.R.drawable.ic_menu_report_image)
        }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Resource>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
