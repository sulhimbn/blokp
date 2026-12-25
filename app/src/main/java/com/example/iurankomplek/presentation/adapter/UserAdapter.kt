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

class UserAdapter(users: List<DataItem>) :
    RecyclerView.Adapter<UserAdapter.ListViewHolder>(){

    private val usersList: MutableList<DataItem> = users.toMutableList()

    val users: List<DataItem> get() = usersList
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val binding = ItemListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListViewHolder(binding)
    }
    
    fun setUsers(newUsers: List<DataItem>) {
        val diffCallback = UserDiffCallback(usersList, newUsers)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        usersList.clear()
        usersList.addAll(newUsers)
        diffResult.dispatchUpdatesTo(this)
    }
    
     fun addUser(newUser: DataItem?) {
         newUser?.let { user ->
             // Validate required fields before adding to prevent null values
             val email = user.email ?: ""
             val firstName = user.first_name ?: ""
             val lastName = user.last_name ?: ""
             if (email.isNotBlank() && (firstName.isNotBlank() || lastName.isNotBlank())) {
                 usersList.add(user)
                 notifyItemInserted(usersList.lastIndex)
             }
         }
     }
    
    fun clear(){
        val size = usersList.size
        usersList.clear()
        notifyItemRangeRemoved(0, size)
    }
    
    override fun getItemCount(): Int = usersList.size
    
     override fun onBindViewHolder(holder: ListViewHolder, position: Int){
          val user = usersList[position]
          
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