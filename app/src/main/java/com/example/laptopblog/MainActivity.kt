package com.example.laptopblog

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject

data class BlogPost(
    var title: String,
    var content: String
)

class MainActivity : Activity() {

    private lateinit var postTitleEditText: EditText
    private lateinit var postContentEditText: EditText
    private lateinit var savePostButton: Button
    private lateinit var clearFormButton: Button
    private lateinit var postsContainer: LinearLayout

    private val posts = mutableListOf<BlogPost>()
    private var editingIndex: Int? = null

    private val sharedPreferences by lazy {
        getSharedPreferences("blog_posts_storage", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        postTitleEditText = findViewById(R.id.postTitleEditText)
        postContentEditText = findViewById(R.id.postContentEditText)
        savePostButton = findViewById(R.id.savePostButton)
        clearFormButton = findViewById(R.id.clearFormButton)
        postsContainer = findViewById(R.id.postsContainer)

        loadPosts()

        savePostButton.setOnClickListener {
            savePost()
        }

        clearFormButton.setOnClickListener {
            clearForm()
        }

        renderPosts()
    }

    private fun savePost() {
        val title = postTitleEditText.text.toString().trim()
        val content = postContentEditText.text.toString().trim()

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, getString(R.string.empty_fields_error), Toast.LENGTH_SHORT).show()
            return
        }

        val currentEditingIndex = editingIndex
        if (currentEditingIndex == null) {
            posts.add(BlogPost(title, content))
            Toast.makeText(this, getString(R.string.post_added), Toast.LENGTH_SHORT).show()
        } else {
            posts[currentEditingIndex] = BlogPost(title, content)
            Toast.makeText(this, getString(R.string.post_updated), Toast.LENGTH_SHORT).show()
        }

        savePostsToStorage()
        clearForm()
        renderPosts()
    }

    private fun startEditPost(index: Int) {
        val post = posts[index]

        editingIndex = index
        postTitleEditText.setText(post.title)
        postContentEditText.setText(post.content)
        savePostButton.text = getString(R.string.save_changes_button)
    }

    private fun deletePost(index: Int) {
        posts.removeAt(index)

        val currentEditingIndex = editingIndex
        if (currentEditingIndex == index) {
            clearForm()
        } else if (currentEditingIndex != null && currentEditingIndex > index) {
            editingIndex = currentEditingIndex - 1
        }

        savePostsToStorage()
        renderPosts()

        Toast.makeText(this, getString(R.string.post_deleted), Toast.LENGTH_SHORT).show()
    }

    private fun clearForm() {
        editingIndex = null
        postTitleEditText.text.clear()
        postContentEditText.text.clear()
        savePostButton.text = getString(R.string.add_post_button)
    }

    private fun renderPosts() {
        postsContainer.removeAllViews()

        if (posts.isEmpty()) {
            val emptyTextView = TextView(this).apply {
                text = getString(R.string.empty_posts)
                textSize = 16f
                setPadding(8, 24, 8, 8)
            }

            postsContainer.addView(emptyTextView)
            return
        }

        posts.forEachIndexed { index, post ->
            val cardLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 20, 24, 20)
                setBackgroundResource(R.drawable.post_card_background)
            }

            val cardParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }

            val titleTextView = TextView(this).apply {
                text = post.title
                textSize = 18f
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val contentTextView = TextView(this).apply {
                text = post.content
                textSize = 15f
                setPadding(0, 8, 0, 12)
            }

            val actionsLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val editButton = Button(this).apply {
                text = getString(R.string.edit_button)
                setOnClickListener {
                    startEditPost(index)
                }
            }

            val deleteButton = Button(this).apply {
                text = getString(R.string.delete_button)
                setOnClickListener {
                    deletePost(index)
                }
            }

            val actionButtonParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )

            actionsLayout.addView(editButton, actionButtonParams)
            actionsLayout.addView(
                deleteButton,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = 8
                }
            )

            cardLayout.addView(titleTextView)
            cardLayout.addView(contentTextView)
            cardLayout.addView(actionsLayout)

            postsContainer.addView(cardLayout, cardParams)
        }
    }

    private fun loadPosts() {
        val savedPosts = sharedPreferences.getString(POSTS_KEY, null)

        if (savedPosts.isNullOrBlank()) {
            posts.addAll(getDefaultPosts())
            savePostsToStorage()
            return
        }

        val jsonArray = JSONArray(savedPosts)
        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            posts.add(
                BlogPost(
                    title = item.getString("title"),
                    content = item.getString("content")
                )
            )
        }
    }

    private fun savePostsToStorage() {
        val jsonArray = JSONArray()

        posts.forEach { post ->
            val item = JSONObject()
            item.put("title", post.title)
            item.put("content", post.content)
            jsonArray.put(item)
        }

        sharedPreferences.edit()
            .putString(POSTS_KEY, jsonArray.toString())
            .apply()
    }

    private fun getDefaultPosts(): List<BlogPost> {
        return listOf(
            BlogPost(
                title = "Як обрати ноутбук для навчання",
                content = "Під час вибору ноутбука варто враховувати ціну, продуктивність процесора, обсяг оперативної пам’яті, SSD, автономність, масу пристрою та якість екрана."
            ),
            BlogPost(
                title = "Чому важливе порівняння альтернатив",
                content = "У темі покупки ноутбука кілька моделей можуть бути схожими за характеристиками, тому зручно порівнювати їх за критеріями та поступово визначати найкращий варіант."
            )
        )
    }

    companion object {
        private const val POSTS_KEY = "posts"
    }
}
