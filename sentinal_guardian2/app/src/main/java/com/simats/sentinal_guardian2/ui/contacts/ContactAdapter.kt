package com.simats.sentinal_guardian2.ui.contacts

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.sentinal_guardian2.databinding.ItemContactBinding
import com.simats.sentinal_guardian2.models.Contact

class ContactAdapter(
    private var contacts: List<Contact>,
    private val onDeleteClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    class ContactViewHolder(
        val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactViewHolder {

        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ContactViewHolder,
        position: Int
    ) {

        val contact = contacts[position]

        // NAME
        holder.binding.tvName.text =
            contact.name

        // PHONE
        holder.binding.tvPhone.text =
            contact.phone

        // RELATION
        holder.binding.tvRelation.text =
            contact.relation ?: "Emergency Contact"

        // CLICK PHONE NUMBER -> DIAL
        holder.binding.tvPhone.setOnClickListener {

            val intent = Intent(
                Intent.ACTION_DIAL
            )

            intent.data = Uri.parse(
                "tel:${contact.phone}"
            )

            holder.itemView.context.startActivity(
                intent
            )
        }

        // DELETE BUTTON CLICK
        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(contact)
        }
    }

    override fun getItemCount(): Int {
        return contacts.size
    }

    fun updateContacts(newContacts: List<Contact>) {

        contacts = newContacts

        notifyDataSetChanged()
    }
}