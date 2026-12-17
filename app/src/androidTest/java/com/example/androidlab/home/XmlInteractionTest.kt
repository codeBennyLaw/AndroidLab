package com.example.androidlab.home

import android.content.Intent
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.IdlingResource
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidlab.R
import com.example.androidlab.demo.xmlviews.RecyclerViewDemoActivity
import org.junit.Assert.assertEquals
import org.junit.Test
import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver

class XmlInteractionTest {
    @Test fun deletingAnXmlRowCanBeUndoneUsingTheNativeSnackbar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ActivityScenario.launch<RecyclerViewDemoActivity>(Intent(context, RecyclerViewDemoActivity::class.java)).use { scenario ->
            onView(withId(R.id.item_list)).check(matches(isDisplayed()))
            var before = 0
            scenario.onActivity { activity ->
                val list = activity.findViewById<RecyclerView>(R.id.item_list)
                before = list.adapter!!.itemCount
                list.findViewHolderForAdapterPosition(0)!!.itemView.findViewById<android.view.View>(R.id.delete_item_button).performClick()
                assertEquals(before - 1, list.adapter!!.itemCount)
            }
            lateinit var decor: View
            scenario.onActivity { decor = it.window.decorView }
            val shown = SnackbarShownResource(decor)
            IdlingRegistry.getInstance().register(shown)
            try { onView(withText(R.string.undo)).perform(click()) }
            finally {
                IdlingRegistry.getInstance().unregister(shown)
                scenario.onActivity { shown.dispose() }
            }
            scenario.onActivity { assertEquals(before, it.findViewById<RecyclerView>(R.id.item_list).adapter!!.itemCount) }
        }
    }
}

/** Wait for native View animation visibility, retaining system animation settings. */
private class SnackbarShownResource(private val decor: View) : IdlingResource {
    private var callback: IdlingResource.ResourceCallback? = null
    private var shown = false
    private val listener = ViewTreeObserver.OnPreDrawListener {
        if (isIdleNow) callback?.onTransitionToIdle()
        true
    }
    override fun getName() = "XML Snackbar action is fully visible"
    override fun isIdleNow(): Boolean {
        if (!shown) {
            val action = decor.findViewById<View>(com.google.android.material.R.id.snackbar_action)
            if (action != null && action.width > 0 && action.height > 0) {
                val visible = Rect()
                shown = action.isShown && action.getGlobalVisibleRect(visible) && visible.width() >= action.width && visible.height() >= action.height
            }
        }
        return shown
    }
    override fun registerIdleTransitionCallback(callback: IdlingResource.ResourceCallback) {
        this.callback = callback
        decor.viewTreeObserver.addOnPreDrawListener(listener)
    }
    fun dispose() { decor.viewTreeObserver.removeOnPreDrawListener(listener) }
}
