package com.charactor.avatar.maker.chrismas.ui.view

import android.content.pm.PackageManager
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.charactor.avatar.maker.chrismas.R
import com.charactor.avatar.maker.chrismas.core.base.BaseActivity
import com.charactor.avatar.maker.chrismas.core.extensions.checkPermissions
import com.charactor.avatar.maker.chrismas.core.extensions.goToSettings
import com.charactor.avatar.maker.chrismas.core.extensions.gone
import com.charactor.avatar.maker.chrismas.core.extensions.handleBackLeftToRight
import com.charactor.avatar.maker.chrismas.core.extensions.hideNavigation
import com.charactor.avatar.maker.chrismas.core.extensions.loadImage
import com.charactor.avatar.maker.chrismas.core.extensions.requestPermission
import com.charactor.avatar.maker.chrismas.core.extensions.select
import com.charactor.avatar.maker.chrismas.core.extensions.setImageActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.setTextActionBar
import com.charactor.avatar.maker.chrismas.core.extensions.tap

import com.charactor.avatar.maker.chrismas.core.extensions.startIntentWithClearTop
import com.charactor.avatar.maker.chrismas.core.extensions.visible
import com.charactor.avatar.maker.chrismas.core.helper.LanguageHelper
import com.charactor.avatar.maker.chrismas.core.utils.key.IntentKey
import com.charactor.avatar.maker.chrismas.core.utils.key.RequestKey
import com.charactor.avatar.maker.chrismas.core.utils.key.ValueKey
import com.charactor.avatar.maker.chrismas.core.utils.state.HandleState
import com.charactor.avatar.maker.chrismas.databinding.ActivityViewBinding
import com.charactor.avatar.maker.chrismas.dialog.YesNoDialog
import com.charactor.avatar.maker.chrismas.ui.home.HomeActivity
import com.charactor.avatar.maker.chrismas.ui.my_creation.MyCreationActivity
import com.charactor.avatar.maker.chrismas.core.extensions.startIntentRightToLeft
import com.charactor.avatar.maker.chrismas.core.extensions.strings
import com.charactor.avatar.maker.chrismas.core.helper.UnitHelper
import com.charactor.avatar.maker.chrismas.ui.permission.PermissionViewModel
import kotlinx.coroutines.launch

class ViewActivity : BaseActivity<ActivityViewBinding>() {
    private val viewModel: ViewViewModel by viewModels()
    private val permissionViewModel: PermissionViewModel by viewModels()

    override fun setViewBinding(): ActivityViewBinding {
        return ActivityViewBinding.inflate(LayoutInflater.from(this))
    }

    override fun initView() {
        viewModel.setPath(intent.getStringExtra(IntentKey.INTENT_KEY)!!)
        viewModel.updateStatusFrom(intent.getIntExtra(IntentKey.STATUS_KEY, ValueKey.AVATAR_TYPE))
        viewModel.setType(intent.getIntExtra(IntentKey.TYPE_KEY, ValueKey.TYPE_VIEW))
    }

    override fun dataObservable() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.pathInternal.collect { path ->
                        loadImage(this@ViewActivity, path, binding.imvImage)
                    }
                }
                launch {
                    viewModel.typeUI.collect { type ->
                        if (type != -1) {
                            when (type) {
                                ValueKey.TYPE_VIEW -> setUpViewUI()
                                else -> setUpSuccessUI()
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
                btnActionBarLeft.tap { handleBackLeftToRight() }
                btnActionBarRight.tap { handleActionBarRight() }
            }
            btnShare.tap { viewModel.shareFiles(this@ViewActivity) }
            btnBottomLeft.tap { handleBottomBarLeft() }
            btnBottomRight.tap { handleBottomBarRight() }
        }
    }

    override fun initActionBar() {
        binding.actionBar.apply {
            setImageActionBar(btnActionBarLeft, R.drawable.ic_back)
        }
    }

    private fun setUpViewUI() {
        binding.apply {
            actionBar.apply {
                setImageActionBar(btnActionBarRight, R.drawable.ic_delete_view)
                setTextActionBar(tvCenter, getString(R.string.my_character))
            }
            btnShare.gone()
            cvImage.apply {
                radius = 16f
                strokeWidth = 2
                strokeColor = getColor(R.color.red_BA)
            }

            val params = cvImage.layoutParams as ConstraintLayout.LayoutParams
            val ratio = if (viewModel.statusFrom == ValueKey.AVATAR_TYPE) "1:1" else "32:39"
            params.dimensionRatio = ratio
            cvImage.layoutParams = params

            tvSuccess.gone()

            btnBottomLeft.text = strings(R.string.share)
            btnBottomLeft.select()

            btnBottomRight.text = strings(R.string.download)
            btnBottomRight.select()
        }
    }

    private fun setUpSuccessUI() {
        binding.apply {
            actionBar.apply {
                setImageActionBar(btnActionBarRight, R.drawable.ic_home)
                setTextActionBar(tvCenter, getString(R.string.successfully))
            }
            btnShare.visible()

            cvImage.apply {
                radius = 20f
                strokeWidth = 4
                strokeColor = getColor(R.color.white)
            }

            val params = cvImage.layoutParams as ConstraintLayout.LayoutParams
            params.dimensionRatio = "1:1"
            cvImage.layoutParams = params

            tvSuccess.visible()

            btnBottomLeft.text = strings(R.string.my_album)
            btnBottomLeft.select()

            btnBottomRight.text = strings(R.string.download)
            btnBottomRight.select()
        }
    }

    private fun handleActionBarRight() {
        when (viewModel.typeUI.value) {
            ValueKey.TYPE_VIEW -> {
                handleDelete()
            }

            else -> {
                startIntentWithClearTop(HomeActivity::class.java)
            }
        }
    }

    private fun handleBottomBarLeft() {
        when (viewModel.typeUI.value) {
            ValueKey.TYPE_VIEW -> {
                viewModel.shareFiles(this@ViewActivity)
            }

            else -> {
                startIntentRightToLeft(MyCreationActivity::class.java, true)
            }
        }
    }

    private fun handleBottomBarRight() {
        checkStoragePermission()
    }

    private fun checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            handleDownload()
        } else {
            val perms = permissionViewModel.getStoragePermissions()
            if (checkPermissions(perms)) {
                handleDownload()
            } else if (permissionViewModel.needGoToSettings(sharePreference, true)) {
                goToSettings()
            } else {
                requestPermission(perms, RequestKey.STORAGE_PERMISSION_CODE)
            }
        }
    }

    private fun handleDownload() {
        lifecycleScope.launch {
            viewModel.downloadFiles(this@ViewActivity).collect { state ->
                when (state) {
                    HandleState.LOADING -> showLoading()
                    HandleState.SUCCESS -> {
                        dismissLoading()
                        showToast(R.string.download_success)
                    }

                    else -> {
                        dismissLoading()
                        showToast(R.string.download_failed_please_try_again_later)
                    }

                }
            }
        }

    }

    private fun handleDelete() {
        val dialog = YesNoDialog(this, R.string.delete, R.string.are_you_sure_want_to_delete_this_item)
        LanguageHelper.setLocale(this)
        dialog.show()
        dialog.onNoClick = {
            dialog.dismiss()
            hideNavigation()
        }
        dialog.onYesClick = {
            dialog.dismiss()
            lifecycleScope.launch {
                viewModel.deleteFile(this@ViewActivity, viewModel.pathInternal.value).collect { state ->
                    when (state) {
                        HandleState.LOADING -> showLoading()
                        HandleState.SUCCESS -> {
                            dismissLoading()
                            finish()
                        }

                        else -> {
                            dismissLoading()
                            showToast(R.string.delete_failed_please_try_again)
                        }
                    }
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == RequestKey.STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                permissionViewModel.updateStorageGranted(sharePreference, true)
                handleDownload()
            } else {
                permissionViewModel.updateStorageGranted(sharePreference, false)
            }
        }
    }

}
