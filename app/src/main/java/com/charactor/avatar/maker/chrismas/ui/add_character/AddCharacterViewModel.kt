package com.charactor.avatar.maker.chrismas.ui.add_character

import android.content.Context
import androidx.lifecycle.ViewModel
import com.charactor.avatar.maker.chrismas.core.helper.AssetHelper
import com.charactor.avatar.maker.chrismas.core.helper.MediaHelper
import com.charactor.avatar.maker.chrismas.core.utils.DataLocal
import com.charactor.avatar.maker.chrismas.core.utils.key.AssetsKey
import com.charactor.avatar.maker.chrismas.data.model.SelectedModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AddCharacterViewModel : ViewModel() {
    var stickerList: ArrayList<SelectedModel> = arrayListOf()
    var backgroundImageList: ArrayList<SelectedModel> = arrayListOf()
    var backgroundColorList: ArrayList<SelectedModel> = arrayListOf()
    var speechList: ArrayList<SelectedModel> = arrayListOf()

    private val _typeNavigation = MutableStateFlow<Int>(-1)
    val typeNavigation = _typeNavigation.asStateFlow()

    private val _typeBackground = MutableStateFlow<Int>(-1)
    val typeBackground = _typeBackground.asStateFlow()

    fun updateStickerList(list: ArrayList<String>) {
        stickerList.clear()
        stickerList.addAll(list.map { SelectedModel(path = it) })
    }

    fun setTypeNavigation(type: Int) {
        _typeNavigation.value = type
    }

    fun setTypeBackground(type: Int) {
        _typeBackground.value = type
    }

    suspend fun loadDataDefault(context: Context) {
        backgroundImageList.clear()
        backgroundImageList.addAll(
            AssetHelper.getSubfoldersAsset(context, AssetsKey.BACKGROUND_ASSET).map { SelectedModel(path = it) })

        backgroundColorList.clear()
        backgroundColorList.addAll(DataLocal.getBackgroundColorDefault(context))

        speechList.clear()
        speechList.addAll(
            AssetHelper.getSubfoldersAsset(context, AssetsKey.SPEECH_ASSET).map { SelectedModel(path = it) })
    }

    suspend fun updateBackgroundImageSelected(position: Int) {
        backgroundColorList = backgroundColorList.map { it.copy(isSelected = false) }.toCollection(ArrayList())
        backgroundImageList.forEachIndexed { index, model ->
            model.isSelected = index == position
        }
    }

    suspend fun updateBackgroundColorSelected(position: Int) {
        backgroundImageList = backgroundImageList.map { it.copy(isSelected = false) }.toCollection(ArrayList())
        backgroundColorList.forEachIndexed { index, model ->
            model.isSelected = index == position
        }
    }
}