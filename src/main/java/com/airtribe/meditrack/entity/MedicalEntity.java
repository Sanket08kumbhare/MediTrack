package com.airtribe.meditrack.entity;

import java.io.Serializable;


public abstract class MedicalEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;

    protected MedicalEntity(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    
    public abstract String getDisplayInfo();

   
    public abstract void validate() throws com.airtribe.meditrack.exception.InvalidDataException;

    @Override
    public String toString() {
        return getDisplayInfo();
    }
}
