package com.detask.controller;

/**
 * Interface for modal controllers that need to refresh the main board after changes.
 */
public interface BoardRefreshable {
    void setBoardController(MainBoardController controller);
}
