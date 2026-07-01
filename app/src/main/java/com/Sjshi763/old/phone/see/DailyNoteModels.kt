package com.Sjshi763.old.phone.see

import com.google.gson.annotations.SerializedName

/**
 * 通用的米哈游 API 返回封装
 */
data class MiHoYoResponse<T>(
    val retcode: Int,
    val message: String,
    val data: T?
)

/**
 * 原神体力数据
 */
data class GenshinDailyNote(
    @SerializedName("current_resin") val currentResin: Int,
    @SerializedName("max_resin") val maxResin: Int,
    @SerializedName("resin_recovery_time") val resinRecoveryTime: String,
    @SerializedName("finished_task_num") val finishedTaskNum: Int,
    @SerializedName("total_task_num") val totalTaskNum: Int,
    @SerializedName("is_extra_task_reward_received") val isExtraTaskRewardReceived: Boolean,
    @SerializedName("current_expedition_num") val currentExpeditionNum: Int,
    @SerializedName("max_expedition_num") val maxExpeditionNum: Int
)

/**
 * 星铁体力数据
 */
data class StarRailDailyNote(
    @SerializedName("current_stamina") val currentStamina: Int,
    @SerializedName("max_stamina") val maxStamina: Int,
    @SerializedName("stamina_recover_time") val staminaRecoverTime: Long,
    @SerializedName("accepted_epedition_num") val acceptedExpeditionNum: Int,
    @SerializedName("total_expedition_num") val totalExpeditionNum: Int
)

/**
 * 绝区零体力数据
 */
data class ZZZDailyNote(
    @SerializedName("energy") val energy: ZZZEnergy,
    @SerializedName("vitality") val vitality: ZZZVitality
)

data class ZZZEnergy(
    @SerializedName("current") val current: Int,
    @SerializedName("max") val max: Int,
    @SerializedName("restore") val restore: Long
)

data class ZZZVitality(
    @SerializedName("current") val current: Int,
    @SerializedName("max") val max: Int
)
