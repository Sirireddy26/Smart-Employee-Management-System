package com.sems.ui;

/** Implemented by any content panel that should reload its data every time the user navigates to it. */
public interface Refreshable {
    void onShow();
}
