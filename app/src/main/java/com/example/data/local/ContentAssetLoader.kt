package com.example.data.local

import android.content.Context
import com.example.data.model.GrammarBundleJson
import com.example.data.model.GrammarLessonJson
import com.example.data.model.TopicDetailJson
import com.example.data.model.TopicsIndexJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class ContentAssetLoader(private val context: Context) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val indexAdapter = moshi.adapter(TopicsIndexJson::class.java)
    private val detailAdapter = moshi.adapter(TopicDetailJson::class.java)
    private val grammarAdapter = moshi.adapter(GrammarBundleJson::class.java)

    private val detailCache = mutableMapOf<String, TopicDetailJson>()
    private var grammarCache: GrammarBundleJson? = null

    fun loadTopicsIndex(): TopicsIndexJson {
        val json = context.assets.open("content/topics_index.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        return indexAdapter.fromJson(json)
            ?: error("Failed to parse content/topics_index.json")
    }

    fun loadTopicDetail(assetFile: String): TopicDetailJson {
        detailCache[assetFile]?.let { return it }
        val json = context.assets.open("content/topics/$assetFile")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val parsed = detailAdapter.fromJson(json)
            ?: error("Failed to parse content/topics/$assetFile")
        detailCache[assetFile] = parsed
        return parsed
    }

    fun loadGrammarBundle(): GrammarBundleJson {
        grammarCache?.let { return it }
        val json = context.assets.open("content/grammar/grammar_lessons.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val parsed = grammarAdapter.fromJson(json)
            ?: error("Failed to parse content/grammar/grammar_lessons.json")
        grammarCache = parsed
        return parsed
    }

    fun loadGrammarLesson(lessonId: String): GrammarLessonJson? =
        loadGrammarBundle().lessons.firstOrNull { it.id == lessonId }
}
