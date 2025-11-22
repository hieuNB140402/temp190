package com.charactor.avatar.maker.chrismas.ui.language

import android.annotation.SuppressLint
import android.content.Context
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.core.base.BaseAdapter
import com.charactor.avatar.maker.chrismas.core.extensions.gone
import com.charactor.avatar.maker.chrismas.core.extensions.loadImage
import com.charactor.avatar.maker.chrismas.core.extensions.tap
import com.charactor.avatar.maker.chrismas.core.extensions.visible
import com.charactor.avatar.maker.chrismas.data.model.LanguageModel
import com.charactor.avatar.maker.chrismas.databinding.ItemLanguageBinding

class LanguageAdapter(val context: Context) : BaseAdapter<LanguageModel, ItemLanguageBinding>(
    ItemLanguageBinding::inflate
) {
    var onItemClick: ((String) -> Unit) = {}
    override fun onBind(
        binding: ItemLanguageBinding, item: LanguageModel, position: Int
    ) {
        binding.apply {
            loadImage(root, item.flag, imvFlag, false)
            tvLang.text = item.name

            val (ratio, color) = if (item.activate) {
                R.drawable.ic_tick_lang to context.getColor(R.color.white)
            } else {
                R.drawable.ic_not_tick_lang to context.getColor(R.color.black)
            }
            loadImage(root, ratio, btnRadio, false)

            flMain.setBackgroundResource(if (item.activate) R.drawable.bg_16_stroke_yellow_f6_solid_red_ba else R.drawable.bg_16_solid_white)

            tvLang.setTextColor(color)

            root.tap {
                onItemClick.invoke(item.code)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submitItem(position: Int) {
        items.forEach { it.activate = false }
        items[position].activate = true
        notifyDataSetChanged()
    }
}