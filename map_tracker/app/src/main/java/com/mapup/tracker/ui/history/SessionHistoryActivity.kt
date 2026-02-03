package com.mapup.tracker.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mapup.tracker.R
import com.mapup.tracker.data.local.AppDatabase
import com.mapup.tracker.ui.detail.SessionAdapter
import com.mapup.tracker.ui.detail.SessionDetailActivity
import kotlinx.coroutines.launch

class SessionHistoryActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: SessionAdapter
    private lateinit var txtEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_session_history)

        recycler = findViewById(R.id.recyclerSessions)
        txtEmpty = findViewById(R.id.txtEmpty)

        setupRecycler()
        observeSessions()
    }

    // =====================================================

    private fun setupRecycler() {

        adapter = SessionAdapter { session ->

            val intent = Intent(this, SessionDetailActivity::class.java)
            intent.putExtra("sessionId", session.id)
            startActivity(intent)
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
    }

    // =====================================================

    private fun observeSessions() {

        val dao = AppDatabase.get(this).trackingDao()

        lifecycleScope.launch {

            dao.getSessions().collect { sessionList ->

                adapter.submitList(sessionList)

                // ✅ EMPTY STATE HANDLING
                if (sessionList.isEmpty()) {
                    txtEmpty.visibility = View.VISIBLE
                    recycler.visibility = View.GONE
                } else {
                    txtEmpty.visibility = View.GONE
                    recycler.visibility = View.VISIBLE
                }
            }
        }
    }
}
