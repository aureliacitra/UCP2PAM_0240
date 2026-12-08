package com.example.ternakku.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"

    // id = -1 berarti mode tambah, selain itu mode edit
    const val HEWAN_FORM = "hewan_form?id={id}"
    fun hewanForm(id: Int = -1) = "hewan_form?id=$id"
}