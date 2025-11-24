package com.example.sleepwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sleepwell.R
import com.example.sleepwell.models.Tip
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class TipsAdapter(
    private val tips: List<Tip>,
    private val onShareClick: (Tip) -> Unit,
    private val onLearnMoreClick: (Tip) -> Unit
) : RecyclerView.Adapter<TipsAdapter.TipViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tip, parent, false)
        return TipViewHolder(view)
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) {
        holder.bind(tips[position], onShareClick, onLearnMoreClick)
    }

    override fun getItemCount(): Int = tips.size

    class TipViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: MaterialCardView = itemView.findViewById(R.id.card_tip)
        private val icon: ImageView = itemView.findViewById(R.id.img_tip_icon)
        private val title: TextView = itemView.findViewById(R.id.tv_tip_title)
        private val description: TextView = itemView.findViewById(R.id.tv_tip_description)
        private val btnShare: MaterialButton = itemView.findViewById(R.id.btn_share_tip)
        private val btnLearnMore: MaterialButton = itemView.findViewById(R.id.btn_learn_more)

        fun bind(
            tip: Tip,
            onShareClick: (Tip) -> Unit,
            onLearnMoreClick: (Tip) -> Unit
        ) {
            icon.setImageResource(tip.icon)
            title.setText(tip.title)
            description.setText(tip.description)

            btnShare.setOnClickListener {
                onShareClick(tip)
            }

            // Afficher le bouton Learn More seulement si une URL existe
            if (tip.resourceUrl != null) {
                btnLearnMore.visibility = View.VISIBLE
                btnLearnMore.setOnClickListener {
                    onLearnMoreClick(tip)
                }
            } else {
                btnLearnMore.visibility = View.GONE
            }

            // Animation légère au clic sur la card
            card.setOnClickListener {
                onLearnMoreClick(tip)
            }
        }
    }
}