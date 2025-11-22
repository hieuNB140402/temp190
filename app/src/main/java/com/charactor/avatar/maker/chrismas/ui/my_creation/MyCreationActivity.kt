package com.charactor.avatar.maker.chrismas.ui.my_creation

import android.app.ActivityOptions
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.PopupWindow
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.core.base.BaseActivity
import com.charactor.avatar.maker.chrismas.core.extensions.checkPermissions
import com.charactor.avatar.maker.chrismas.core.extensions.goToSettings
import com.charactor.avatar.maker.chrismas.core.extensions.gone
import com.charactor.avatar.maker.chrismas.core.extensions.hideNavigation
import com.charactor.avatar.maker.chrismas.core.extensions.invisible
import com.charactor.avatar.maker.chrismas.core.extensions.requestPermission
import com.charactor.avatar.maker.chrismas.core.extensions.select
import com.charactor.avatar.maker.chrismas.core.extensions.setImageActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.setTextActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.tap

import com.charactor.avatar.maker.chrismas.core.extensions.startIntentWithClearTop
import com.charactor.avatar.maker.chrismas.core.extensions.visible
import com.charactor.avatar.maker.chrismas.core.helper.LanguageHelper
import com.charactor.avatar.maker.chrismas.core.helper.UnitHelper
import com.charactor.avatar.maker.chrismas.core.utils.key.IntentKey
import com.charactor.avatar.maker.chrismas.core.utils.key.RequestKey
import com.charactor.avatar.maker.chrismas.core.utils.key.ValueKey
import com.charactor.avatar.maker.chrismas.core.utils.share.whatsapp.WhatsappSharingActivity
import com.charactor.avatar.maker.chrismas.core.utils.state.HandleState
import com.charactor.avatar.maker.chrismas.databinding.ActivityAlbumBinding
import com.charactor.avatar.maker.chrismas.dialog.YesNoDialog
import com.charactor.avatar.maker.chrismas.ui.home.HomeActivity
import com.charactor.avatar.maker.chrismas.ui.view.ViewActivity
import com.charactor.avatar.maker.chrismas.databinding.PopupMyAlbumBinding
import com.charactor.avatar.maker.chrismas.dialog.CreateNameDialog
import com.charactor.avatar.maker.chrismas.ui.my_creation.adapter.MyAvatarAdapter
import com.charactor.avatar.maker.chrismas.ui.my_creation.adapter.TypeAdapter
import com.charactor.avatar.maker.chrismas.ui.my_creation.view_model.MyAvatarViewModel
import com.charactor.avatar.maker.chrismas.ui.my_creation.view_model.MyCreationViewModel
import com.charactor.avatar.maker.chrismas.ui.permission.PermissionViewModel
import kotlinx.coroutines.launch

class MyCreationActivity : WhatsappSharingActivity<ActivityAlbumBinding>() {
    private val viewModel: MyCreationViewModel by viewModels()
    private val permissionViewModel: PermissionViewModel by viewModels()
    private val typeAdapter by lazy { TypeAdapter(this) }

    override fun setViewBinding(): ActivityAlbumBinding {
        return ActivityAlbumBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        initRcv()
        viewModel.setStatusFrom(intent.getBooleanExtra(IntentKey.FROM_SAVE, false))
    }

    override fun dataObservable() {
        binding.apply {
            lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.CREATED){
                    launch {
                        viewModel.typeStatus.collect { type ->
                            if (type != -1){
                                when(type){
                                    ValueKey.AVATAR_TYPE -> {
                                        imvFocusMyAvatar.visible()
                                        imvFocusMyDesign.gone()
                                    }
                                    ValueKey.MY_DESIGN_TYPE -> {
                                        imvFocusMyAvatar.gone()
                                        imvFocusMyDesign.visible()
                                    }
                                    else -> {}
                                }
                                vpgFragment.currentItem = type

                            }

                        }
                    }
                    launch {
                        viewModel.downloadState.collect { state ->
                            when (state) {
                                HandleState.LOADING -> {
                                    showLoading()
                                }

                                HandleState.SUCCESS -> {
                                    dismissLoading()
                                    hideNavigation()
                                    showToast(R.string.download_success)
                                }

                                else -> {
                                    dismissLoading()
                                    hideNavigation()
                                    showToast(R.string.download_failed_please_try_again_later)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun viewListener() {
        binding.apply {
            actionBar.apply {
                btnActionBarLeft.tap { startIntentWithClearTop(HomeActivity::class.java) }
            }

            btnMyAvatar.tap { viewModel.setTypeStatus(ValueKey.AVATAR_TYPE) }
            btnMyDesign.tap { viewModel.setTypeStatus(ValueKey.MY_DESIGN_TYPE) }
        }
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            setImageActionBar(btnActionBarLeft, R.drawable.ic_back)
            setTextActionBar(tvCenter, getString(R.string.my_character))

            btnActionBarRight.setImageResource(R.drawable.ic_not_select_all)
            btnActionBarNextToRight.setImageResource(R.drawable.ic_delete_white)
        }
    }

    override fun initText() {
        binding.apply {
            tvWhatsapp.select()
            tvTelegram.select()
            tvMyAvatar.select()
            tvMyDesign.select()
        }
    }

    private fun initRcv() {
        binding.apply {
            vpgFragment.apply {
                adapter = typeAdapter
                isUserInputEnabled = false
            }
            viewModel.setTypeStatus(ValueKey.AVATAR_TYPE)
        }
    }

    fun changeImageActionBarRight(isReset: Boolean) {
        val res = if (isReset) R.drawable.ic_not_select_all else R.drawable.ic_select_all
        binding.actionBar.btnActionBarRight.setImageResource(res)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == RequestKey.STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                permissionViewModel.updateStorageGranted(sharePreference, true)
                showToast(R.string.granted_storage)
            } else {
                permissionViewModel.updateStorageGranted(sharePreference, false)
            }
        }
    }

    fun handleAddToTelegram(list: ArrayList<String>){
        if (list.isEmpty()) {
            showToast(R.string.please_select_an_image)
            return
        }
        viewModel.addToTelegram(this, list)
    }

    fun handleAddToWhatsApp(list: ArrayList<String>) {
        if (list.size < 3) {
            showToast(R.string.limit_3_items)
            return
        }
        if (list.size > 30) {
            showToast(R.string.limit_30_items)
            return
        }

        val dialog = CreateNameDialog(this)
        LanguageHelper.setLocale(this)
        dialog.show()

        dialog.onNoClick = {
            dialog.dismiss()
            hideNavigation()
        }
        dialog.onDismissClick = {
            dialog.dismiss()
            hideNavigation()
        }

        dialog.onYesClick = { packageName ->
            viewModel.addToWhatsapp(this, packageName, list) { stickerPack ->
                if (stickerPack != null) {
                    addToWhatsapp(stickerPack)
                }
            }
        }
    }

    fun handleDownload(list: ArrayList<String>) {
        if (list.isEmpty()) {
            showToast(R.string.please_select_an_image)
            return
        }
        viewModel.downloadFiles(this, list)
    }
}