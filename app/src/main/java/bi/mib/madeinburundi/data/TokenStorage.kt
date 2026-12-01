package bi.mib.madeinburundi.data

import android.content.Context
import android.content.SharedPreferences

object TokenStorage {
	private const val PREFS_NAME = "auth_prefs"
	private const val KEY_ACCESS = "access_token"
	private const val KEY_REFRESH = "refresh_token"

	@Volatile
	private var prefs: SharedPreferences? = null

	fun init(context: Context) {
		if (prefs == null) {
			prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
		}
	}

	fun save(token: Token) {
		prefs?.edit()
			?.putString(KEY_ACCESS, token.access)
			?.putString(KEY_REFRESH, token.refresh)
			?.apply()
	}

	fun accessToken(): String? = prefs?.getString(KEY_ACCESS, null)?.takeIf { it.isNotBlank() }

	fun refreshToken(): String? = prefs?.getString(KEY_REFRESH, null)?.takeIf { it.isNotBlank() }

	fun clear() {
		prefs?.edit()?.clear()?.apply()
	}

	fun isLoggedIn(): Boolean = !accessToken().isNullOrBlank()
}
