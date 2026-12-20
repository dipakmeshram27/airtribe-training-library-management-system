package com.library.event;

/** Observer pattern: implement and register as a {@code @Component} to react to library events. */
public interface LibraryEventListener {

    void onEvent(LibraryEvent event);
}
