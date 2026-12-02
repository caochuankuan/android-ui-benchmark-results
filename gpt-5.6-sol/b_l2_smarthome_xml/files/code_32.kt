private fun renderSegment(view: TextView, selected: Boolean) {
    view.setBackgroundResource(
        if (selected) {
            R.drawable.bg_segment_selected
        } else {
            R.drawable.bg_segment_normal
        }
    )

    view.setTextColor(
        color(
            if (selected) {
                R.color.primary_dark
            } else {
                R.color.text_secondary
            }
        )
    )

    view.setTypeface(
        view.typeface,
        if (selected) {
            android.graphics.Typeface.BOLD
        } else {
            android.graphics.Typeface.NORMAL
        }
    )
}
