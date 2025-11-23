package com.charactor.avatar.maker.chrismas.dialog

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.core.base.BaseDialog
import com.charactor.avatar.maker.chrismas.core.extensions.invisible
import com.charactor.avatar.maker.chrismas.core.extensions.loadImage
import com.charactor.avatar.maker.chrismas.core.extensions.tap
import com.charactor.avatar.maker.chrismas.core.extensions.visible
import com.charactor.avatar.maker.chrismas.databinding.DialogSpeechBinding
import kotlin.apply
import kotlin.text.trim
import kotlin.toString
import androidx.core.graphics.createBitmap

class DialogSpeech(val context: Activity, val path: String) : BaseDialog<DialogSpeechBinding>(context, maxWidth = true, maxHeight = true) {
    override val layoutId: Int = R.layout.dialog_speech
    override val isCancelOnTouchOutside: Boolean = false
    override val isCancelableByBack: Boolean = false
    var onDoneClick: ((Bitmap) -> Unit) = { }

    override fun initView() {
        binding.apply {
            edtSpeech.isFocusableInTouchMode = true
            edtSpeech.isFocusable = true
            edtSpeech.requestFocus()

            loadImage(context, path, imvBubble)
        }

    }

    override fun initAction() {
        binding.apply {
            layoutRoot.tap {
                if (!TextUtils.isEmpty(edtSpeech.text.toString().trim())) {
                    edtSpeech.clearFocus()
                    edtSpeech.invisible()
                    tvGetText.visible()
                    val bitmap = getBitmapFromEditText()
                    onDoneClick.invoke(bitmap)
                }
                this@DialogSpeech.dismiss()
            }

            binding.edtSpeech.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    binding.tvGetText.text = p0.toString()
                }

                override fun afterTextChanged(p0: Editable?) {}
            })
        }
    }

    override fun onDismissListener() {}

    private fun getBitmapFromEditText(): Bitmap {
        val backgroundDrawable = binding.layoutBubble.background

        val bitmap = createBitmap(binding.layoutBubble.width, binding.layoutBubble.height)
        val canvas = Canvas(bitmap)
        binding.layoutBubble.draw(canvas)

        if (backgroundDrawable != null) {
            backgroundDrawable.setBounds(0, 0, canvas.width, canvas.height)
            backgroundDrawable.draw(canvas)
        }
        return bitmap
    }
}