package com.example.safespend.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.databinding.ItemOnboardingSlideBinding
import com.example.safespend.ui.onboarding.OnboardingSlide

class OnboardingAdapter(
    private val slides: List<OnboardingSlide>
) : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    inner class OnboardingViewHolder(
        val binding: ItemOnboardingSlideBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OnboardingViewHolder {
        val binding = ItemOnboardingSlideBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OnboardingViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: OnboardingViewHolder,
        position: Int
    ) {
        val slide = slides[position]

        holder.binding.tvTitle.text = slide.title
        holder.binding.tvDescription.text = slide.description
        holder.binding.ivIllustration.setImageResource(slide.iconRes)
    }

    override fun getItemCount(): Int {
        return slides.size
    }
}