package com.charactor.avatar.maker.chrismas.ui.intro

import android.content.Context
import com.charactor.avatar.maker.chrismas.core.base.BaseAdapter
import com.charactor.avatar.maker.chrismas.core.extensions.loadImage
import com.charactor.avatar.maker.chrismas.core.extensions.select
import com.charactor.avatar.maker.chrismas.core.extensions.strings
import com.charactor.avatar.maker.chrismas.data.model.IntroModel
import com.charactor.avatar.maker.chrismas.databinding.ItemIntroBinding

class IntroAdapter(val context: Context) : BaseAdapter<IntroModel, ItemIntroBinding>(
    ItemIntroBinding::inflate
) {
    override fun onBind(binding: ItemIntroBinding, item: IntroModel, position: Int) {
        binding.apply {
            loadImage(root, item.image, imvImage, false)
            tvContent.text = context.strings(item.content)
            tvContent.select()
        }
    }
}