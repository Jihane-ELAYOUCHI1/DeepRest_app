package com.example.sleepwell.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepwell.R
import com.example.sleepwell.adapters.TipsAdapter
import com.example.sleepwell.models.Tip

class TipsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tipsAdapter: TipsAdapter

    private val tips = listOf(
        Tip(
            icon = R.drawable.ic_smartphone,
            title = R.string.tip1_title,
            description = R.string.tip1_description,
            resourceUrl = "https://www.youtube.com/watch?v=nm1TxQj9IsQ"
        ),
        Tip(
            icon = R.drawable.ic_thermometer,
            title = R.string.tip2_title,
            description = R.string.tip2_description,
            resourceUrl = "https://www.sleepfoundation.org/bedroom-environment/best-temperature-for-sleep"
        ),
        Tip(
            icon = R.drawable.ic_clock,
            title = R.string.tip3_title,
            description = R.string.tip3_description,
            resourceUrl = "https://www.youtube.com/watch?v=aXflBZXAucQ"
        ),
        Tip(
            icon = R.drawable.ic_coffee,
            title = R.string.tip4_title,
            description = R.string.tip4_description,
            resourceUrl = "https://www.sleepfoundation.org/nutrition/caffeine-and-sleep"
        ),
        Tip(
            icon = R.drawable.ic_activity,
            title = R.string.tip5_title,
            description = R.string.tip5_description,
            resourceUrl = "https://www.youtube.com/watch?v=iQGLyvrJZqY"
        ),
        Tip(
            icon = R.drawable.ic_moon,
            title = R.string.tip6_title,
            description = R.string.tip6_description,
            resourceUrl = "https://www.sleepfoundation.org/bedroom-environment/light-and-sleep"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tips, container, false)

        recyclerView = view.findViewById(R.id.recycler_tips)
        setupRecyclerView()

        return view
    }

    private fun setupRecyclerView() {
        tipsAdapter = TipsAdapter(
            tips = tips,
            onShareClick = { tip -> shareTip(tip) },
            onLearnMoreClick = { tip -> openResource(tip) }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = tipsAdapter
            // Espacement entre les items
            addItemDecoration(
                object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(
                        outRect: android.graphics.Rect,
                        view: View,
                        parent: RecyclerView,
                        state: RecyclerView.State
                    ) {
                        outRect.bottom = 12
                    }
                }
            )
        }
    }

    private fun shareTip(tip: Tip) {
        val shareText = """
            ${getString(tip.title)}
            
            ${getString(tip.description)}
            
            Learn more: ${tip.resourceUrl}
            
            Shared from SleepWell App
        """.trimIndent()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(tip.title))
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_tip)))
    }

    private fun openResource(tip: Tip) {
        tip.resourceUrl?.let { url ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                // Gérer l'erreur si aucun navigateur n'est disponible
                e.printStackTrace()
            }
        }
    }
}