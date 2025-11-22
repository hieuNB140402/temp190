package com.charactor.avatar.maker.chrismas.ui.home

import android.annotation.SuppressLint
import android.view.LayoutInflater
import androidx.lifecycle.lifecycleScope
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.core.base.BaseActivity
import com.charactor.avatar.maker.chrismas.core.extensions.rateApp
import com.charactor.avatar.maker.chrismas.core.extensions.select
import com.charactor.avatar.maker.chrismas.core.extensions.setImageActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.startIntentRightToLeft
import com.charactor.avatar.maker.chrismas.core.helper.LanguageHelper
import com.charactor.avatar.maker.chrismas.core.helper.MediaHelper
import com.charactor.avatar.maker.chrismas.core.utils.key.ValueKey
import com.charactor.avatar.maker.chrismas.core.utils.state.RateState
import com.charactor.avatar.maker.chrismas.databinding.ActivityHomeBinding
import com.charactor.avatar.maker.chrismas.ui.SettingsActivity
import com.charactor.avatar.maker.chrismas.ui.my_creation.MyCreationActivity
import com.charactor.avatar.maker.chrismas.ui.choose_character.ChooseCharacterActivity
import com.charactor.avatar.maker.chrismas.core.extensions.tap
import com.charactor.avatar.maker.chrismas.core.extensions.strings
import com.charactor.avatar.maker.chrismas.ui.random_character.RandomCharacterActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.system.exitProcess

class HomeActivity : BaseActivity<ActivityHomeBinding>() {

    override fun setViewBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        sharePreference.setCountBack(sharePreference.getCountBack() + 1)
        deleteTempFolder()
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarRight.tap { startIntentRightToLeft(SettingsActivity::class.java) }
            btnCreate.tap { startIntentRightToLeft(ChooseCharacterActivity::class.java) }
            btnMyAlbum.tap { startIntentRightToLeft(MyCreationActivity::class.java) }
            btnQuickMaker.tap { startIntentRightToLeft(RandomCharacterActivity::class.java) }
        }
    }

    override fun initText() {
        super.initText()
        binding.actionBar.tvCenter.select()
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            setImageActionBar(btnActionBarRight, R.drawable.ic_settings)
        }
    }

    @SuppressLint("MissingSuperCall", "GestureBackNavigation")
    override fun onBackPressed() {
        if (!sharePreference.getIsRate(this) && sharePreference.getCountBack() % 2 == 0) {
            rateApp(sharePreference) { state ->
                if (state != RateState.CANCEL) {
                    showToast(R.string.have_rated)
                }
                lifecycleScope.launch {
                    withContext(Dispatchers.Main) {
                        delay(1000)
                        exitProcess(0)
                    }
                }
            }
        } else {
            exitProcess(0)
        }
    }

    private fun deleteTempFolder() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dataTemp = MediaHelper.getImageInternal(this@HomeActivity, ValueKey.RANDOM_TEMP_ALBUM)
            if (dataTemp.isNotEmpty()) {
                dataTemp.forEach {
                    val file = File(it)
                    file.delete()
                }
            }
        }
    }

    private fun updateText() {
        binding.apply {
            tv1.text = strings(R.string.character_maker)
            tv2.text = strings(R.string.quick_maker)
            tv3.text = strings(R.string.my_character)
        }
    }

    override fun onRestart() {
        super.onRestart()
        deleteTempFolder()
        LanguageHelper.setLocale(this)
        updateText()
    }
}