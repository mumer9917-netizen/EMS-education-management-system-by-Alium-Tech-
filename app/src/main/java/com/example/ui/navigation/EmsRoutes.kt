package com.example.ui.navigation

object EmsRoutes {
  const val SPLASH = "splash"
  const val WELCOME = "welcome"
  const val INSTITUTION_SELECTION = "institution_selection"
  const val LOGIN = "login"
  const val REGISTER = "register"
  const val FORGOT_PASSWORD = "forgot_password"
  const val RESET_PASSWORD = "reset_password"
  const val INSTITUTION_SETUP = "institution_setup"
  const val PROFILE_SETUP = "profile_setup"
  const val MAIN_HOME = "main_home"
  const val MODULE_WORKSPACE = "module_workspace/{moduleName}"

  fun moduleWorkspace(moduleName: String): String = "module_workspace/$moduleName"
}
