package com.example.mycoachmark.view
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.mycoachmark.R


class HeaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : ConstraintLayout(context, attrs, defStyle) {


    private val btnBack: ImageButton
    private val btnAction: ImageButton
    private val tvTitle: TextView


    var onBackClick: (() -> Unit)? = null
    var onActionClick: (() -> Unit)? = null


    init {
        LayoutInflater.from(context).inflate(R.layout.nav_header, this, true)


        btnBack = findViewById(R.id.btnBack)
        btnAction = findViewById(R.id.btnAction)
        tvTitle = findViewById(R.id.tvTitle)


// Default listeners to call the lambdas
        btnBack.setOnClickListener { onBackClick?.invoke() }
        btnAction.setOnClickListener { onActionClick?.invoke() }


// Read custom attributes
        attrs?.let {
            val a = context.obtainStyledAttributes(it, R.styleable.HeaderView, 0, 0)
            val title = a.getString(R.styleable.HeaderView_titleText)
            val showAction = a.getBoolean(R.styleable.HeaderView_showAction, true)
            val actionIcon = a.getResourceId(R.styleable.HeaderView_actionIcon, -1)
            a.recycle()


            tvTitle.text = title ?: tvTitle.text
            btnAction.visibility = if (showAction) View.VISIBLE else View.GONE
            if (actionIcon != -1) btnAction.setImageResource(actionIcon)
        }
    }


    // Helpers to update UI from code
    fun setTitle(text: CharSequence) { tvTitle.text = text }
    fun showAction(show: Boolean) { btnAction.visibility = if (show) View.VISIBLE else View.GONE }
    fun setActionIcon(resId: Int) { btnAction.setImageResource(resId) }
}