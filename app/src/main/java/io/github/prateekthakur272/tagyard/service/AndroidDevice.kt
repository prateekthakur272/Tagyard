package io.github.prateekthakur272.tagyard.service

import android.os.Build
import io.github.prateekthakur272.tagyard.domain.service.Device
import javax.inject.Inject

class AndroidDevice @Inject constructor() : Device {
    override val abis: List<String> = Build.SUPPORTED_ABIS.toList()
}
