package br.guaranalabs.leitura_android.core.presentation.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/** The activity behind a Compose context, needed to change the system bars. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
