package com.example.lab3

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateListOf

data class Category(
    val id: Int,
    val name: String
)

data class User(
    val id: Int,
    val username: String,
    val password: String,
    val name: String
)

data class Comment(
    val id: Int,
    val author: String,
    val text: String
)

data class Article(
    val id: Int,
    val title: String,
    val authorId: Int?,
    val author: String,
    val date: String,
    val categoryId: Int,
    val text: String,
    val comments: MutableList<Comment>
)

@Composable
fun BlogScreen() {
    val categories = listOf(
        Category(1, "Node.js"),
        Category(2, "Express"),
        Category(3, "React")
    )

    val users = listOf(
        User(1, "admin", "admin123", "Адміністратор"),
        User(2, "student", "student123", "Студент")
    )

    val articles = remember {
        mutableStateListOf(
            Article(
                id = 1,
                title = "Node.js",
                authorId = null,
                author = "Микола Варченко",
                date = "2026-06-01",
                categoryId = 1,
                text = "Node.js — це середовище виконання JavaScript, яке дозволяє створювати серверні застосунки.",
                comments = mutableListOf(
                    Comment(
                        id = 1,
                        author = "Студент",
                        text = "Корисна стаття про Node.js."
                    )
                )
            ),
            Article(
                id = 2,
                title = "Express",
                authorId = null,
                author = "Микола Варченко",
                date = "2026-06-01",
                categoryId = 2,
                text = "Express — це фреймворк для Node.js, який спрощує створення маршрутів, обробку запитів і відповідей.",
                comments = mutableListOf()
            ),
            Article(
                id = 3,
                title = "React",
                authorId = null,
                author = "Микола Варченко",
                date = "2026-06-01",
                categoryId = 3,
                text = "React дозволяє створювати односторінкові додатки, у яких інтерфейс оновлюється без повного перезавантаження сторінки.",
                comments = mutableListOf()
            )
        )
    }

    var searchText by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var isCategoryMenuOpen by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var currentUser by remember { mutableStateOf<User?>(null) }
    var loginError by remember { mutableStateOf("") }
    var articleTitle by remember { mutableStateOf("") }
    var articleText by remember { mutableStateOf("") }
    var articleCategoryId by remember { mutableStateOf<Int?>(null) }
    var isArticleCategoryMenuOpen by remember { mutableStateOf(false) }
    var articleError by remember { mutableStateOf("") }

    val filteredArticles = articles.filter { article ->
        val searchValue = searchText.lowercase().trim()

        val matchesSearch =
            article.title.lowercase().contains(searchValue) ||
                    article.text.lowercase().contains(searchValue) ||
                    article.author.lowercase().contains(searchValue)

        val matchesCategory =
            selectedCategoryId == null || article.categoryId == selectedCategoryId

        matchesSearch && matchesCategory
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 40.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Блог",
            style = MaterialTheme.typography.headlineMedium
        )

        if (currentUser == null) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = {
                    Text(text = "Логін")
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = {
                    Text(text = "Пароль")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val user = users.find {
                        it.username == username.trim() && it.password == password.trim()
                    }

                    if (user == null) {
                        loginError = "Невірний логін або пароль"
                    } else {
                        currentUser = user
                        username = ""
                        password = ""
                        loginError = ""
                    }
                }
            ) {
                Text(text = "Увійти")
            }

            if (loginError.isNotEmpty()) {
                Text(text = loginError)
            }
        } else {
            Text(text = "Користувач: ${currentUser?.name}")

            Button(
                onClick = {
                    currentUser = null
                }
            ) {
                Text(text = "Вийти")
            }
        }

        if (currentUser != null) {
            Text(
                text = "Додати нову статтю",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = articleTitle,
                onValueChange = { articleTitle = it },
                label = {
                    Text(text = "Назва статті")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Box {
                Button(
                    onClick = {
                        isArticleCategoryMenuOpen = true
                    }
                ) {
                    val selectedArticleCategoryName =
                        categories.find { it.id == articleCategoryId }?.name ?: "Оберіть категорію"

                    Text(text = selectedArticleCategoryName)
                }

                DropdownMenu(
                    expanded = isArticleCategoryMenuOpen,
                    onDismissRequest = {
                        isArticleCategoryMenuOpen = false
                    }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = {
                                Text(text = category.name)
                            },
                            onClick = {
                                articleCategoryId = category.id
                                isArticleCategoryMenuOpen = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = articleText,
                onValueChange = { articleText = it },
                label = {
                    Text(text = "Текст статті")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (articleTitle.trim().isEmpty() || articleText.trim().isEmpty() || articleCategoryId == null) {
                        articleError = "Усі поля статті повинні бути заповнені"
                    } else {
                        val newArticle = Article(
                            id = articles.size + 1,
                            title = articleTitle.trim(),
                            authorId = currentUser?.id,
                            author = currentUser?.name ?: "Користувач",
                            date = getCurrentDate(),
                            categoryId = articleCategoryId ?: 1,
                            text = articleText.trim(),
                            comments = mutableListOf()
                        )

                        articles.add(newArticle)

                        articleTitle = ""
                        articleText = ""
                        articleCategoryId = null
                        articleError = ""
                    }
                }
            ) {
                Text(text = "Додати статтю")
            }

            if (articleError.isNotEmpty()) {
                Text(text = articleError)
            }
        }

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = {
                Text(text = "Пошук статей")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Box {
            Button(
                onClick = {
                    isCategoryMenuOpen = true
                }
            ) {
                val selectedCategoryName =
                    categories.find { it.id == selectedCategoryId }?.name ?: "Усі"

                Text(text = "Категорія: $selectedCategoryName")
            }

            DropdownMenu(
                expanded = isCategoryMenuOpen,
                onDismissRequest = {
                    isCategoryMenuOpen = false
                }
            ) {
                DropdownMenuItem(
                    text = {
                        Text(text = "Усі")
                    },
                    onClick = {
                        selectedCategoryId = null
                        isCategoryMenuOpen = false
                    }
                )

                categories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(text = category.name)
                        },
                        onClick = {
                            selectedCategoryId = category.id
                            isCategoryMenuOpen = false
                        }
                    )
                }
            }
        }

        if (filteredArticles.isEmpty()) {
            Text(text = "Статей не знайдено.")
        } else {
            filteredArticles.forEach { article ->
                ArticleCard(
                    article = article,
                    categories = categories,
                    categoryName = categories.find { it.id == article.categoryId }?.name ?: "Без категорії",
                    currentUser = currentUser,
                    onAddComment = { articleId, commentText ->
                        val articleIndex = articles.indexOfFirst { it.id == articleId }

                        if (articleIndex != -1) {
                            val oldArticle = articles[articleIndex]

                            val updatedComments = oldArticle.comments.toMutableList()
                            updatedComments.add(
                                Comment(
                                    id = updatedComments.size + 1,
                                    author = currentUser?.name ?: "Користувач",
                                    text = commentText
                                )
                            )

                            articles[articleIndex] = oldArticle.copy(
                                comments = updatedComments
                            )
                        }
                    },
                    onEditArticle = { articleId, newTitle, newText, newCategoryId ->
                        val articleIndex = articles.indexOfFirst { it.id == articleId }

                        if (articleIndex != -1) {
                            val oldArticle = articles[articleIndex]

                            articles[articleIndex] = oldArticle.copy(
                                title = newTitle,
                                text = newText,
                                categoryId = newCategoryId
                            )
                        }
                    },
                    onDeleteArticle = { articleId ->
                        val articleIndex = articles.indexOfFirst { it.id == articleId }

                        if (articleIndex != -1) {
                            articles.removeAt(articleIndex)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ArticleCard(
    article: Article,
    categories: List<Category>,
    categoryName: String,
    currentUser: User?,
    onAddComment: (Int, String) -> Unit,
    onEditArticle: (Int, String, String, Int) -> Unit,
    onDeleteArticle: (Int) -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    var commentError by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf(article.title) }
    var editText by remember { mutableStateOf(article.text) }
    var editCategoryId by remember { mutableStateOf(article.categoryId) }
    var isEditCategoryMenuOpen by remember { mutableStateOf(false) }
    var editError by remember { mutableStateOf("") }

    val canModifyArticle = currentUser != null && currentUser.id == article.authorId

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isEditing) {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = {
                        Text(text = "Назва статті")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    Button(
                        onClick = {
                            isEditCategoryMenuOpen = true
                        }
                    ) {
                        val selectedEditCategoryName =
                            categories.find { it.id == editCategoryId }?.name ?: "Оберіть категорію"

                        Text(text = selectedEditCategoryName)
                    }

                    DropdownMenu(
                        expanded = isEditCategoryMenuOpen,
                        onDismissRequest = {
                            isEditCategoryMenuOpen = false
                        }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = {
                                    Text(text = category.name)
                                },
                                onClick = {
                                    editCategoryId = category.id
                                    isEditCategoryMenuOpen = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    label = {
                        Text(text = "Текст статті")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (editTitle.trim().isEmpty() || editText.trim().isEmpty()) {
                            editError = "Назва і текст статті повинні бути заповнені"
                        } else {
                            onEditArticle(
                                article.id,
                                editTitle.trim(),
                                editText.trim(),
                                editCategoryId
                            )

                            editError = ""
                            isEditing = false
                        }
                    }
                ) {
                    Text(text = "Зберегти")
                }

                Button(
                    onClick = {
                        editTitle = article.title
                        editText = article.text
                        editCategoryId = article.categoryId
                        editError = ""
                        isEditing = false
                    }
                ) {
                    Text(text = "Скасувати")
                }

                if (editError.isNotEmpty()) {
                    Text(text = editError)
                }
            } else {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Автор: ${article.author} | Дата: ${article.date} | Категорія: $categoryName",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = article.text,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (canModifyArticle) {
                    Button(
                        onClick = {
                            editTitle = article.title
                            editText = article.text
                            editCategoryId = article.categoryId
                            editError = ""
                            isEditing = true
                        }
                    ) {
                        Text(text = "Редагувати")
                    }

                    Button(
                        onClick = {
                            onDeleteArticle(article.id)
                        }
                    ) {
                        Text(text = "Видалити")
                    }
                }
            }

            if (article.comments.isEmpty()) {
                Text(
                    text = "Коментарів поки немає.",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                article.comments.forEach { comment ->
                    Text(
                        text = "${comment.author}: ${comment.text}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (currentUser != null) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = {
                        Text(text = "Текст коментаря")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (commentText.trim().isEmpty()) {
                            commentError = "Текст коментаря повинен бути заповнений"
                        } else {
                            onAddComment(article.id, commentText.trim())
                            commentText = ""
                            commentError = ""
                        }
                    }
                ) {
                    Text(text = "Додати коментар")
                }

                if (commentError.isNotEmpty()) {
                    Text(text = commentError)
                }
            }
        }
    }
}

fun getCurrentDate(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date())
}