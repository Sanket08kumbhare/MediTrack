package com.airtribe.meditrack.interfaces;


public interface Searchable {

    
    boolean matchesQuery(String query);

    
    default boolean matchesId(String id) {
        return false; // subclasses should override if needed
    }
}
