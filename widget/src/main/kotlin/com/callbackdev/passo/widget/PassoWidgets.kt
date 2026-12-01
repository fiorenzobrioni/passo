package com.callbackdev.passo.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.callbackdev.passo.widget.glance.GlanceWidget
import com.callbackdev.passo.widget.glance.GlanceWidgetReceiver
import com.callbackdev.passo.widget.words.WordsWidget
import com.callbackdev.passo.widget.words.WordsWidgetReceiver
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The two cards, as the settings screen and the previews need to tell them apart. */
enum class WidgetKind {
    /** «At a glance»: the ring, the number, the sentence, and the day hour by hour. */
    GLANCE,

    /** «In words»: the number and the day in type. */
    WORDS,
}

/**
 * The widgets as one household: who is placed, and how to repaint them. Repaints go by the
 * system's own mapping of ids to providers, never by Glance's class bookkeeping (that way, every
 * widget was seen repainted with the last-placed one's content), and always through
 * [WidgetRefresh] first, because `update()` alone wakes a live session without reloading it.
 */
object PassoWidgets {
    private val household: List<Pair<Class<out GlanceAppWidgetReceiver>, () -> GlanceAppWidget>> = listOf(
        GlanceWidgetReceiver::class.java to { GlanceWidget() },
        WordsWidgetReceiver::class.java to { WordsWidget() },
    )

    fun hasWidgets(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        return household.any { (receiver, _) -> manager.getAppWidgetIds(ComponentName(context, receiver)).isNotEmpty() }
    }

    /** Which card [appWidgetId] is; null for an id the host has not bound yet. */
    fun kindOf(context: Context, appWidgetId: Int): WidgetKind? =
        when (AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider?.className) {
            GlanceWidgetReceiver::class.java.name -> WidgetKind.GLANCE
            WordsWidgetReceiver::class.java.name -> WidgetKind.WORDS
            else -> null
        }

    /** Every placed card, with a fresh model. */
    suspend fun updateAll(context: Context) = update(context) { true }

    /** One card, with a fresh model: its settings screen's «apply now». */
    suspend fun updateOne(context: Context, appWidgetId: Int) = update(context) { it == appWidgetId }

    private val fromSettings = SettingsWork(CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))

    /**
     * A look chosen in a card's settings: saved, then the card repainted with it, whatever
     * becomes of the screen that chose it ([SettingsWork]).
     */
    fun applyLook(context: Context, appWidgetId: Int, look: WidgetLook) {
        val app = context.applicationContext
        fromSettings.apply(
            save = { app.widgetEntryPoint().looks().set(appWidgetId, look) },
            repaint = { repaintFromSettings(app, appWidgetId) },
        )
    }

    /**
     * The card repainted once more as its settings close, after every choice still on its way:
     * each choice repaints by itself, and this is what is left to count on if one of those did
     * not get through. The card on the home screen is then the one the settings showed last.
     */
    fun settle(context: Context, appWidgetId: Int) {
        val app = context.applicationContext
        fromSettings.settle { repaintFromSettings(app, appWidgetId) }
    }

    /**
     * Off the main thread, as every other repaint is: asking which cards are placed is a call
     * to the system, and the settings ask as the reader leaves, in the middle of the way out.
     */
    private suspend fun repaintFromSettings(app: Context, appWidgetId: Int) {
        withContext(Dispatchers.Default) { runCatching { updateOne(app, appWidgetId) } }
    }

    private suspend fun update(context: Context, which: (Int) -> Boolean) {
        WidgetRefresh.invalidate()
        val manager = AppWidgetManager.getInstance(context)
        val glance = GlanceAppWidgetManager(context)
        household.forEach { (receiver, widget) ->
            manager.getAppWidgetIds(ComponentName(context, receiver)).filter(which).forEach { id ->
                runCatching { widget().update(context, glance.getGlanceIdBy(id)) }
            }
        }
    }
}

/** What Glance's classes, which Hilt does not build, need from the graph. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface WidgetEntryPoint {
    fun loader(): WidgetModelLoader

    fun looks(): WidgetLookStore
}

internal fun Context.widgetEntryPoint(): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, WidgetEntryPoint::class.java)

/**
 * Where one card's model comes from, for its `provideGlance`: the loader when the graph can hand
 * one over, and otherwise a card that says the day could not be read. Either way the card reaches
 * `provideContent`: Glance keeps its loading spinner on screen until it does.
 */
internal class CardModels(context: Context, private val appWidgetId: Int) {
    private val loader: WidgetModelLoader? = try {
        context.widgetEntryPoint().loader()
    } catch (e: Exception) {
        Log.e(WidgetModelLoader.TAG, "No model loader for widget $appWidgetId", e)
        null
    }

    suspend fun load(): WidgetModel = loader?.loadForCard(appWidgetId) ?: WidgetModel.unavailable()
}

/** A removed card takes its look with it. */
abstract class PassoWidgetReceiver : GlanceAppWidgetReceiver() {
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val app = context.applicationContext
        // Glance's own onDeleted has already held the broadcast open with goAsync, which hands its
        // pending result out once: here it is null, and finishing it crashes the process (a card
        // on a Galaxy S24 Ultra, 8 Oct 2026, with these same lines). The look is forgotten in
        // the time Glance's own work keeps the broadcast open; if the process went first, a few
        // bytes stay under an id never reused.
        val pending: PendingResult? = goAsync()
        Cleanup.launch {
            try {
                runCatching { app.widgetEntryPoint().looks().forget(appWidgetIds) }
            } finally {
                pending?.finish()
            }
        }
    }

    private companion object {
        val Cleanup = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}
