package com.bunbeauty.core

import org.koin.core.qualifier.named

val isDebugQualifier = named("isDebug")
val flavorQualifier = named("flavor")
val appVersionQualifier = named("appVersion")
val buildVersionQualifier = named("buildVersion")

