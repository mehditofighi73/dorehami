package com.example.ui.games

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import java.io.Serializable

/**
 * SnapshotStateList is not directly Bundle-saveable. Store a defensive ArrayList copy;
 * every element must be Serializable so Android can restore the full domain objects.
 */
internal fun <T : Serializable> serializableSnapshotStateListSaver():
    Saver<SnapshotStateList<T>, ArrayList<T>> = Saver(
        save = { state -> ArrayList(state) },
        restore = { saved -> mutableStateListOf<T>().apply { addAll(saved) } },
    )

/** Persist the mutable per-player counters without losing their observable state container. */
internal val stringIntSnapshotStateMapSaver: Saver<
    SnapshotStateMap<String, Int>,
    ArrayList<String>,
> = Saver(
    save = { state ->
        ArrayList<String>(state.size * 2).apply {
            state.forEach { (key, value) ->
                add(key)
                add(value.toString())
            }
        }
    },
    restore = { saved ->
        mutableStateMapOf<String, Int>().apply {
            saved.chunked(2).forEach { pair ->
                if (pair.size == 2) {
                    pair[1].toIntOrNull()?.let { put(pair[0], it) }
                }
            }
        }
    },
)

/** Persist category-indexed scoring maps used by the explosive name-and-family game. */
internal val intIntSnapshotStateMapSaver: Saver<
    SnapshotStateMap<Int, Int>,
    ArrayList<Int>,
> = Saver(
    save = { state ->
        ArrayList<Int>(state.size * 2).apply {
            state.forEach { (key, value) ->
                add(key)
                add(value)
            }
        }
    },
    restore = { saved ->
        mutableStateMapOf<Int, Int>().apply {
            saved.chunked(2).forEach { pair ->
                if (pair.size == 2) put(pair[0], pair[1])
            }
        }
    },
)
