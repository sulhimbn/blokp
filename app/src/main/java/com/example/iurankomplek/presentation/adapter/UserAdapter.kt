package com.example.iurankomplek.presentation.adapter
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.iurankomplek.databinding.ItemListBinding
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.utils.ImageLoader
import com.example.iurankomplek.utils.DataValidator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserAdapter(
    private var users: MutableList<DataItem>,
    private val coroutineScope: CoroutineScope
):
    RecyclerView.Adapter<UserAdapter.ListViewHolder>(){

    val currentUsers: List<DataItem> get() = users.toList()

    // Notifications are only meaningful once attached to a RecyclerView; guard so
    // the adapter is safe to use (e.g. in unit tests) before attachment.
    private var isAttached = false

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        isAttached = true
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        isAttached = false
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val binding = ItemListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListViewHolder(binding)
    }
    
    fun setUsers(newUsers: List<DataItem>) {
        coroutineScope.launch {
            val diffCallback = UserDiffCallback(this@UserAdapter.users, newUsers)
            val diffResult = DiffUtil.calculateDiff(diffCallback)

            this@UserAdapter.users.clear()
            this@UserAdapter.users.addAll(newUsers)
            if (isAttached) {
                diffResult.dispatchUpdatesTo(this@UserAdapter)
            }
        }
    }
    
     fun addUser(newUser: DataItem?) {
         newUser?.let { user ->
             // Validate required fields before adding to prevent null values
             val email = user.email ?: ""
             val firstName = user.first_name ?: ""
             val lastName = user.last_name ?: ""
             if (email.isNotBlank() && (firstName.isNotBlank() || lastName.isNotBlank())) {
                 users.add(user)
                 if (isAttached) notifyItemInserted(users.lastIndex)
             }
         }
     }
    
    fun clear(){
        val size = users.size
        users.clear()
        if (isAttached) notifyItemRangeRemoved(0, size)
    }
    
    override fun getItemCount(): Int = users.size
    
     override fun onBindViewHolder(holder: ListViewHolder, position: Int){
          val user = users[position]
          
          // Load avatar image with proper caching and error handling using ImageLoader
          ImageLoader.loadCircularImage(
              context = holder.binding.root.context,
              imageView = holder.binding.itemAvatar,
              url = user.avatar
          )
          
          // Safely construct and display user name
          val firstName = user.first_name ?: ""
          val lastName = user.last_name ?: ""
          val userName = mutableListOf<String>().apply {
              if (firstName.isNotBlank()) add(DataValidator.sanitizeName(firstName))
              if (lastName.isNotBlank()) add(DataValidator.sanitizeName(lastName))
          }.joinToString(" ")
          holder.binding.itemName.text = userName.ifEmpty { "Unknown User" }
          
          // Safely display email
          val email = user.email ?: ""
          holder.binding.itemEmail.text = email.takeIf { it.isNotBlank() } ?: "No email"
          
          // Safely display address
          val alamat = user.alamat ?: ""
          holder.binding.itemAddress.text = alamat.takeIf { it.isNotBlank() } ?: "No address"
          
          // Safely display iuran perwarga with validation
          val iuranPerwargaValue = if (user.iuran_perwarga >= 0) user.iuran_perwarga else 0
          holder.binding.itemIuranPerwarga.text = "Iuran Perwarga ${DataValidator.formatCurrency(iuranPerwargaValue)}"
          
          // Safely display total iuran individu with validation
          val totalIuranIndividuValue = if (user.total_iuran_individu >= 0) user.total_iuran_individu else 0
          holder.binding.itemIuranIndividu.text = "Total Iuran Individu ${DataValidator.formatCurrency(totalIuranIndividuValue)}"
        }

        class ListViewHolder(val binding: ItemListBinding) : RecyclerView.ViewHolder(binding.root)

        class UserDiffCallback(
        private val oldList: List<DataItem>,
        private val newList: List<DataItem>
    ) : DiffUtil.Callback() {
        
        override fun getOldListSize(): Int = oldList.size
        
        override fun getNewListSize(): Int = newList.size
        
        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            // Use a composite key of name + address which is more stable than email
            // Email can change, but name and address combination rarely changes together
            val oldItem = oldList[oldItemPosition]
            val newItem = newList[newItemPosition]
            return oldItem.first_name == newItem.first_name &&
                   oldItem.last_name == newItem.last_name &&
                   oldItem.alamat == newItem.alamat
        }
        
        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}