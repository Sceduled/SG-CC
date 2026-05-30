package com.simats.sentinal_guardian2.ui.contacts

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.sentinal_guardian2.databinding.ActivityContactsBinding
import com.simats.sentinal_guardian2.models.Contact
import com.simats.sentinal_guardian2.models.ContactRequest
import com.simats.sentinal_guardian2.network.RetrofitClient
import com.simats.sentinal_guardian2.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ContactsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContactsBinding
    private lateinit var adapter: ContactAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // UPDATED ADAPTER WITH DELETE FUNCTION
        adapter = ContactAdapter(
            emptyList(),
            onDeleteClick = { contact ->
                showDeleteDialog(contact)
            }
        )

        binding.rvContacts.layoutManager =
            LinearLayoutManager(this)

        binding.rvContacts.adapter = adapter

        loadContacts()

        binding.fabAdd.setOnClickListener {
            showAddContactDialog()
        }
    }

    // LOAD CONTACTS
    private fun loadContacts() {

        binding.progressBar.visibility = View.VISIBLE

        val token =
            "Bearer ${sessionManager.fetchAuthToken()}"

        lifecycleScope.launch(Dispatchers.IO) {

            try {

                val response =
                    RetrofitClient.instance.getContacts(token)

                withContext(Dispatchers.Main) {

                    binding.progressBar.visibility =
                        View.GONE

                    if (
                        response.isSuccessful &&
                        response.body() != null
                    ) {

                        adapter.updateContacts(
                            response.body()!!
                        )

                    } else {

                        Toast.makeText(
                            this@ContactsActivity,
                            "Failed to load contacts",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {

                    binding.progressBar.visibility =
                        View.GONE

                    Toast.makeText(
                        this@ContactsActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // SHOW ADD CONTACT DIALOG
    private fun showAddContactDialog() {

        val layout = LinearLayout(this)

        layout.orientation = LinearLayout.VERTICAL

        layout.setPadding(50, 40, 50, 10)

        val etName = EditText(this)
        etName.hint = "Contact Name"

        val etPhone = EditText(this)
        etPhone.hint = "Phone Number"

        val etRelation = EditText(this)
        etRelation.hint = "Relation"

        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etRelation)

        AlertDialog.Builder(this)
            .setTitle("Add Emergency Contact")
            .setView(layout)

            .setPositiveButton("Add") { _, _ ->

                val name =
                    etName.text.toString().trim()

                val phone =
                    etPhone.text.toString().trim()

                val relation =
                    etRelation.text.toString().trim()

                if (
                    name.isEmpty() ||
                    phone.isEmpty()
                ) {

                    Toast.makeText(
                        this,
                        "Name and phone required",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    addContact(
                        name,
                        phone,
                        relation
                    )
                }
            }

            .setNegativeButton("Cancel", null)

            .show()
    }

    // ADD CONTACT API
    private fun addContact(
        name: String,
        phone: String,
        relation: String
    ) {

        val token =
            "Bearer ${sessionManager.fetchAuthToken()}"

        val request = ContactRequest(
            name,
            phone,
            relation
        )

        lifecycleScope.launch(Dispatchers.IO) {

            try {

                val response =
                    RetrofitClient.instance.addContact(
                        token,
                        request
                    )

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful) {

                        Toast.makeText(
                            this@ContactsActivity,
                            "Contact Added",
                            Toast.LENGTH_SHORT
                        ).show()

                        loadContacts()

                    } else {

                        Toast.makeText(
                            this@ContactsActivity,
                            "Failed to add contact",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        this@ContactsActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // DELETE CONFIRMATION DIALOG
    private fun showDeleteDialog(contact: Contact) {

        AlertDialog.Builder(this)
            .setTitle("Delete Contact")
            .setMessage(
                "Are you sure you want to delete ${contact.name}?"
            )

            .setPositiveButton("Delete") { _, _ ->
                deleteContact(contact.id)
            }

            .setNegativeButton("Cancel", null)

            .show()
    }

    // DELETE CONTACT API
    private fun deleteContact(contactId: Int) {

        val token =
            "Bearer ${sessionManager.fetchAuthToken()}"

        lifecycleScope.launch(Dispatchers.IO) {

            try {

                val response =
                    RetrofitClient.instance.deleteContact(
                        token,
                        contactId
                    )

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful) {

                        Toast.makeText(
                            this@ContactsActivity,
                            "Contact Deleted",
                            Toast.LENGTH_SHORT
                        ).show()

                        loadContacts()

                    } else {

                        Toast.makeText(
                            this@ContactsActivity,
                            "Failed to delete contact",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        this@ContactsActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}