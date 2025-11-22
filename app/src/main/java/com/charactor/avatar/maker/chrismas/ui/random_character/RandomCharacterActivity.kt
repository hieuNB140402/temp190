package com.charactor.avatar.maker.chrismas.ui.random_character

import android.app.ActivityOptions
import android.content.Intent
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.ui.customize.CustomizeCharacterActivity
import com.charactor.avatar.maker.chrismas.ui.customize.CustomizeCharacterViewModel
import com.charactor.avatar.maker.chrismas.ui.home.DataViewModel
import com.charactor.avatar.maker.chrismas.core.base.BaseActivity
import com.charactor.avatar.maker.chrismas.core.extensions.dLog
import com.charactor.avatar.maker.chrismas.core.extensions.eLog
import com.charactor.avatar.maker.chrismas.core.extensions.handleBackLeftToRight
import com.charactor.avatar.maker.chrismas.core.extensions.hideNavigation
import com.charactor.avatar.maker.chrismas.core.extensions.setImageActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.setTextActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.tap
import com.charactor.avatar.maker.chrismas.core.extensions.startIntentRightToLeft
import com.charactor.avatar.maker.chrismas.core.extensions.visible
import com.charactor.avatar.maker.chrismas.core.helper.InternetHelper
import com.charactor.avatar.maker.chrismas.core.helper.MediaHelper
import com.charactor.avatar.maker.chrismas.core.utils.key.IntentKey
import com.charactor.avatar.maker.chrismas.core.utils.key.ValueKey
import com.charactor.avatar.maker.chrismas.data.model.custom.SuggestionModel
import com.charactor.avatar.maker.chrismas.databinding.ActivityRandomCharacterBinding
import com.charactor.avatar.maker.chrismas.dialog.YesNoDialog
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.get
import kotlin.getValue
import kotlin.text.compareTo

class RandomCharacterActivity : BaseActivity<ActivityRandomCharacterBinding>() {
    private val viewModel: RandomCharacterViewModel by viewModels()
    private val dataViewModel: DataViewModel by viewModels()
    private val customizeCharacterViewModel: CustomizeCharacterViewModel by viewModels()
    private val randomCharacterAdapter by lazy { RandomCharacterAdapter(this) }

    override fun setViewBinding(): ActivityRandomCharacterBinding {
        return ActivityRandomCharacterBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        dataViewModel.ensureData(this)
    }

    override fun dataObservable() {
        lifecycleScope.launch {
            lifecycleScope.launch {
                dataViewModel.allData.collect { data ->
                    if (data.isNotEmpty()) {
                        initData()
                    }
                }
            }
        }
    }

    override fun viewListener() {
        binding.apply {
            actionBar.btnActionBarLeft.tap { handleBackLeftToRight() }

        }

        randomCharacterAdapter.onItemClick = { model -> handleItemClick(model)}

    }

    override fun initActionBar() {
        binding.actionBar.apply {
            setImageActionBar(btnActionBarLeft, R.drawable.ic_back)
            setTextActionBar(tvCenter, getString(R.string.quick_maker))
        }
    }

    private fun initData() {
        val handleExceptionCoroutine = CoroutineExceptionHandler { _, throwable ->
            eLog("initData: ${throwable.message}")
            CoroutineScope(Dispatchers.Main).launch {
                dismissLoading()
                val dialogExit = YesNoDialog(this@RandomCharacterActivity, R.string.error, R.string.an_error_occurred)
                dialogExit.show()
                dialogExit.onNoClick = {
                    dialogExit.dismiss()
                    finish()
                }
                dialogExit.onYesClick = {
                    dialogExit.dismiss()
                    hideNavigation()
                    startIntentRightToLeft(
                        RandomCharacterActivity::class.java, customizeCharacterViewModel.positionSelected
                    )
                    finish()
                }
            }
        }

        CoroutineScope(SupervisorJob() + Dispatchers.IO + handleExceptionCoroutine).launch {
            showLoading()
            // Get data from list
            val deferred1 = async {
                val timeStart1 = System.currentTimeMillis()
                val size = if (dataViewModel.allData.value.size > ValueKey.POSITION_API){
                    dataViewModel.allData.value.size
                }else{
                    if (InternetHelper.isInternetAvailable(this@RandomCharacterActivity)) {
                        dataViewModel.allData.value.size
                    } else {
                        ValueKey.POSITION_API
                    }
                }

                for (i in 0 until size) {
                    customizeCharacterViewModel.positionSelected = i
                    customizeCharacterViewModel.setDataCustomize(dataViewModel.allData.value[i])
                    customizeCharacterViewModel.updateAvatarPath(customizeCharacterViewModel.dataCustomize.value!!.avatar)

                    customizeCharacterViewModel.resetDataList()
                    customizeCharacterViewModel.addValueToItemNavList()
                    customizeCharacterViewModel.setItemColorDefault()
                    customizeCharacterViewModel.setBottomNavigationListDefault()

                    for (i in 0 until ValueKey.RANDOM_QUANTITY) {
                        customizeCharacterViewModel.setClickRandomFullLayer()
                        viewModel.updateRandomList(customizeCharacterViewModel.getSuggestionList())
                    }
                }
                viewModel.upsideDownList()

                dLog("deferred1: ${System.currentTimeMillis() - timeStart1}")
                return@async true
            }

            withContext(Dispatchers.Main) {
                if (deferred1.await()) {
                    dismissLoading()
                    initRcv()
                }
            }
        }
    }

    private fun initRcv() {
        binding.rcvRandomCharacter.apply {
            adapter = randomCharacterAdapter
            itemAnimator = null
        }
        randomCharacterAdapter.submitList(viewModel.randomList)
    }

    private fun handleItemClick(model: SuggestionModel) {
        customizeCharacterViewModel.positionSelected = dataViewModel.allData.value.indexOfFirst { it.avatar == model.avatarPath }
        viewModel.setIsDataAPI(customizeCharacterViewModel.positionSelected > ValueKey.POSITION_API)
        viewModel.checkDataInternet(this@RandomCharacterActivity) {
            lifecycleScope.launch {
                showLoading()
                withContext(Dispatchers.IO) {
                    MediaHelper.writeModelToFile(this@RandomCharacterActivity, ValueKey.SUGGESTION_FILE_INTERNAL, model)
                }
                val intent = Intent(this@RandomCharacterActivity, CustomizeCharacterActivity::class.java)
                intent.putExtra(IntentKey.INTENT_KEY, customizeCharacterViewModel.positionSelected)
                intent.putExtra(IntentKey.STATUS_FROM_KEY, ValueKey.SUGGESTION)
                val option = ActivityOptions.makeCustomAnimation(
                    this@RandomCharacterActivity,
                    R.anim.slide_out_left,
                    R.anim.slide_in_right
                )
                dismissLoading()
                startActivity(intent, option.toBundle())
            }
        }
    }
}