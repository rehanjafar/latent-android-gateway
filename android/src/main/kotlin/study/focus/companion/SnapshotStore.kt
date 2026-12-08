package study.focus.companion

import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import study.focus.core.ActiveSession
import study.focus.core.FocusState
import study.focus.core.HISTORY_LIMIT
import study.focus.core.MAX_LABEL
import study.focus.core.SessionRecord
import java.io.File
import java.io.FileNotFoundException

internal class SnapshotStore(file: File) {
    private val atom = AtomicFile(file)

    fun read(): FocusState {
        val data = try {
            atom.readFully()
        } catch (e: FileNotFoundException) {
            if (atom.baseFile.exists()) throw e
            return FocusState()
        }
        require(data.size < 256_000) { "Snapshot exceeds expected size" }
        val root = JSONObject(data.toString(Charsets.UTF_8))
        check(root.getInt("version") == 1) { "Unsupported snapshot version" }
        val history = root.getJSONArray("history")
        require(history.length() <= HISTORY_LIMIT)
        return FocusState(
            active = root.optJSONObject("active")?.let {
                val label = it.getString("label")
                val elapsed = it.getLong("elapsedMs")
                require(elapsed >= 0 && label.length <= MAX_LABEL)
                ActiveSession(it.getString("id"), label, elapsed)
            },
            history = List(history.length()) { index ->
                val item = history.getJSONObject(index)
                val label = item.getString("label")
                val duration = item.getLong("durationMs")
                require(duration >= 0 && label.length <= MAX_LABEL)
                SessionRecord(item.getString("id"), label, duration, item.getLong("endedEpochMs"))
            },
        )
    }

    fun write(checkpoint: FocusState) {
        val history = JSONArray()
        for (item in checkpoint.history) history.put(JSONObject()
            .put("id", item.id).put("label", item.label)
            .put("durationMs", item.durationMs).put("endedEpochMs", item.endedEpochMs))
        val active = checkpoint.active?.let {
            check(it.runningSinceMs == null)
            JSONObject().put("id", it.id).put("label", it.label).put("elapsedMs", it.elapsedMs)
        }
        val root = JSONObject().put("version", 1).put("active", active ?: JSONObject.NULL).put("history", history)
        val output = atom.startWrite()
        try {
            output.write(root.toString().toByteArray(Charsets.UTF_8))
            output.fd.sync()
            atom.finishWrite(output)
        } catch (e: Exception) {
            atom.failWrite(output)
            throw e
        }
    }
}
