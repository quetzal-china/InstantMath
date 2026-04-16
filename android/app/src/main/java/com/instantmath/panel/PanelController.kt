package com.instantmath.panel

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import com.instantmath.ai.AiMode
import com.instantmath.ai.AiClientFactory
import com.instantmath.R
import com.instantmath.snippets.Category
import com.instantmath.snippets.SnippetRepository
import com.instantmath.text.TextNormalizer

class PanelController(
    private val context: Context,
    private val windowManager: WindowManager,
    private val toast: (String) -> Unit
) {
    private var panelView: View? = null
    private var isShown = false
    private var currentCategory: Category = Category.LINEAR_ALGEBRA

    private val repo = SnippetRepository(context)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun toggle() {
        if (isShown) dismiss() else show()
    }

    fun dismiss() {
        panelView?.let { windowManager.removeView(it) }
        panelView = null
        isShown = false
    }

    private fun show() {
        if (panelView != null) return

        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view = inflater.inflate(R.layout.overlay_panel, null)

        val layoutType =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.BOTTOM
        params.y = 0

        val editor = view.findViewById<EditText>(R.id.editor)
        val snippetsContainer = view.findViewById<LinearLayout>(R.id.snippets_container)
        val candidatesContainer = view.findViewById<LinearLayout>(R.id.ai_candidates)

        fun render() {
            snippetsContainer.removeAllViews()
            val snippets = repo.getSnippets(currentCategory)
            val inflater2 = LayoutInflater.from(context)
            for (snippet in snippets) {
                val button = inflater2.inflate(R.layout.snippet_button, snippetsContainer, false) as Button
                button.text = snippet.label
                button.setOnClickListener {
                    insertSnippet(editor, snippet.insertText, snippet.cursorOffset)
                    repo.markUsed(snippet.id)
                }
                button.setOnLongClickListener {
                    repo.toggleFavorite(snippet.id)
                    toast("已切换收藏：${snippet.label}")
                    true
                }
                snippetsContainer.addView(button)
            }
        }

        view.findViewById<Button>(R.id.tab_linear).setOnClickListener {
            currentCategory = Category.LINEAR_ALGEBRA
            render()
        }
        view.findViewById<Button>(R.id.tab_calc).setOnClickListener {
            currentCategory = Category.CALCULUS
            render()
        }
        view.findViewById<Button>(R.id.tab_prob).setOnClickListener {
            currentCategory = Category.PROBABILITY
            render()
        }
        view.findViewById<Button>(R.id.tab_discrete).setOnClickListener {
            currentCategory = Category.DISCRETE
            render()
        }
        view.findViewById<Button>(R.id.tab_fav).setOnClickListener {
            currentCategory = Category.FAVORITES
            render()
        }

        view.findViewById<Button>(R.id.btn_backspace).setOnClickListener {
            val start = editor.selectionStart
            val end = editor.selectionEnd
            if (start != end) {
                editor.text.delete(start, end)
            } else if (start > 0) {
                editor.text.delete(start - 1, start)
            }
        }

        view.findViewById<Button>(R.id.btn_clear).setOnClickListener {
            editor.setText("")
        }

        view.findViewById<Button>(R.id.btn_copy).setOnClickListener {
            val raw = editor.text.toString()
            val normalized = TextNormalizer.normalize(raw)
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("InstantMath", normalized))
            toast("已复制到剪贴板")
            dismiss()
        }

        fun requestAi(mode: AiMode) {
            val raw = editor.text.toString().trim()
            if (raw.isBlank()) {
                toast("请输入内容后再使用 AI")
                return
            }

            candidatesContainer.visibility = View.GONE
            candidatesContainer.removeAllViews()
            toast("AI 处理中…")

            val aiClient = AiClientFactory.create(context)
            aiClient.request(mode, raw) { result ->
                mainHandler.post {
                    if (!isShown) return@post
                    result.fold(
                        onSuccess = { candidates ->
                            if (candidates.isEmpty()) {
                                toast("AI 未返回候选")
                                return@fold
                            }

                            candidatesContainer.removeAllViews()
                            val inflater2 = LayoutInflater.from(context)
                            for (candidate in candidates) {
                                val button =
                                    inflater2.inflate(R.layout.snippet_button, candidatesContainer, false) as Button
                                button.text = candidate
                                button.setOnClickListener {
                                    when (mode) {
                                        AiMode.COMPLETE -> {
                                            val cur = editor.text.toString()
                                            val next = if (cur.isBlank()) candidate else "$cur $candidate"
                                            editor.setText(next)
                                            editor.setSelection(editor.text.length)
                                        }
                                        AiMode.REWRITE -> {
                                            editor.setText(candidate)
                                            editor.setSelection(editor.text.length)
                                        }
                                    }
                                    candidatesContainer.visibility = View.GONE
                                }
                                candidatesContainer.addView(button)
                            }
                            candidatesContainer.visibility = View.VISIBLE
                        },
                        onFailure = { e ->
                            toast(e.message ?: "AI 调用失败")
                        }
                    )
                }
            }
        }

        view.findViewById<Button>(R.id.btn_ai_complete).setOnClickListener {
            requestAi(AiMode.COMPLETE)
        }

        view.findViewById<Button>(R.id.btn_ai_rewrite).setOnClickListener {
            requestAi(AiMode.REWRITE)
        }

        render()

        windowManager.addView(view, params)
        panelView = view
        isShown = true
    }

    private fun insertSnippet(editor: EditText, text: String, cursorOffset: Int) {
        val start = editor.selectionStart.coerceAtLeast(0)
        val end = editor.selectionEnd.coerceAtLeast(0)
        val min = minOf(start, end)
        val max = maxOf(start, end)
        editor.text.replace(min, max, text)
        val newCursor = (min + text.length + cursorOffset).coerceIn(0, editor.text.length)
        editor.setSelection(newCursor)
    }
}
