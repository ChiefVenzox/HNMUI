package com.hnmlabs.hnmui.ui

/** Maps pager positions to the optional Today page, home pages, and app library. */
internal class LauncherPageStructure(showTodayPage: Boolean, homePages: Int) {
    private val homePageCount = homePages.coerceAtLeast(1)

    val primaryHomeIndex: Int = if (showTodayPage) 1 else 0
    val lastHomeIndex: Int = primaryHomeIndex + homePageCount - 1
    val appLibraryIndex: Int = lastHomeIndex + 1
    val totalPages: Int = appLibraryIndex + 1

    fun isHomePage(page: Int): Boolean = page in primaryHomeIndex..lastHomeIndex

    fun homeIndex(page: Int): Int = (page - primaryHomeIndex).coerceIn(0, homePageCount - 1)
}
