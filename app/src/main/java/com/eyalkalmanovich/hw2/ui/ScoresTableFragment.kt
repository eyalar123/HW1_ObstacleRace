package com.eyalkalmanovich.hw2.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.eyalkalmanovich.hw2.R
import com.eyalkalmanovich.hw2.model.Record

/** The top ten table. */
class ScoresTableFragment : Fragment(R.layout.fragment_scores_table) {

    var onRecordClicked: ((Record) -> Unit)? = null

    private val adapter = RecordsAdapter { onRecordClicked?.invoke(it) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RecyclerView>(R.id.table_LST_records).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ScoresTableFragment.adapter
        }
        refreshEmptyLabel()
    }

    fun setRecords(records: List<Record>) {
        adapter.setRecords(records)
        refreshEmptyLabel()
    }

    /** The activity may set the records before the view exists. */
    private fun refreshEmptyLabel() {
        view?.findViewById<View>(R.id.table_LBL_empty)?.visibility =
            if (adapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    fun highlight(record: Record) {
        val position = adapter.select(record)
        view?.findViewById<RecyclerView>(R.id.table_LST_records)?.scrollToPosition(position)
    }
}
