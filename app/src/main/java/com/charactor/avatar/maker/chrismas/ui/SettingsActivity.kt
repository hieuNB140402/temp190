package com.charactor.avatar.maker.chrismas.ui

import android.view.LayoutInflater
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.core.base.BaseActivity
import com.charactor.avatar.maker.chrismas.core.extensions.gone
import com.charactor.avatar.maker.chrismas.core.extensions.handleBackLeftToRight
import com.charactor.avatar.maker.chrismas.core.extensions.policy
import com.charactor.avatar.maker.chrismas.core.extensions.select
import com.charactor.avatar.maker.chrismas.core.extensions.setImageActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.setTextActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.shareApp
import com.charactor.avatar.maker.chrismas.core.extensions.startIntentRightToLeft
import com.charactor.avatar.maker.chrismas.core.extensions.visible
import com.charactor.avatar.maker.chrismas.core.utils.key.IntentKey
import com.charactor.avatar.maker.chrismas.core.utils.state.RateState
import com.charactor.avatar.maker.chrismas.databinding.ActivitySettingsBinding
import com.charactor.avatar.maker.chrismas.ui.language.LanguageActivity
import com.charactor.avatar.maker.chrismas.core.extensions.tap
import com.charactor.avatar.maker.chrismas.core.helper.RateHelper
import kotlin.jvm.java

class SettingsActivity : BaseActivity<ActivitySettingsBinding>() {
    override fun setViewBinding(): ActivitySettingsBinding {
        return ActivitySettingsBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        initRate()
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarLeft.tap { handleBackLeftToRight() }
            btnLang.tap { startIntentRightToLeft(LanguageActivity::class.java, IntentKey.INTENT_KEY) }
            btnShare.tap(1500) { shareApp() }
            btnRate.tap {
                RateHelper.showRateDialog(this@SettingsActivity, sharePreference){ state ->
                    if (state != RateState.CANCEL){
                        btnRate.gone()
                        showToast(R.string.have_rated)
                    }
                }
            }
            btnPolicy.tap(1500) { policy() }
        }
    }

    override fun initText() {
        binding.actionBar.tvCenter.select()
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            setImageActionBar(btnActionBarLeft, R.drawable.ic_back)
            setTextActionBar(tvCenter, getString(R.string.settings))
        }
    }

    private fun initRate() {
        if (sharePreference.getIsRate(this)) {
            binding.btnRate.gone()
        } else {
            binding.btnRate.visible()
        }
    }
}