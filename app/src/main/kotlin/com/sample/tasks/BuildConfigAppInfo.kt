package com.sample.tasks

import com.sample.tasks.core.domain.appinfo.AppInfo

class BuildConfigAppInfo : AppInfo {

    override val versionName: String = BuildConfig.VERSION_NAME
}
