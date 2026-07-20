package com.example.data.local

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri

class RestaurantContentProvider : ContentProvider() {

    private lateinit var database: AppDatabase

    companion object {
        private const val AUTHORITY = "com.example.provider"
        private const val PATH_RESTAURANTS = "restaurants"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_RESTAURANTS")

        private const val CODE_RESTAURANTS = 1
        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_RESTAURANTS, CODE_RESTAURANTS)
        }
    }

    override fun onCreate(): Boolean {
        context?.let { ctx ->
            database = AppDatabase.getDatabase(ctx)
            return true
        }
        return false
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        return when (uriMatcher.match(uri)) {
            CODE_RESTAURANTS -> {
                // Room cursor queries must not run on the main thread if they block,
                // but standard ContentProvider queries are called synchronously from caller threads.
                database.restaurantDao().getAllRestaurantsCursor()
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            CODE_RESTAURANTS -> "vnd.android.cursor.dir/vnd.com.example.provider.restaurants"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        return 0
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        return 0
    }
}
