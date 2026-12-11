package com.webtoapp.clone.modder;

public interface ModderAction {

    String id();

    void execute(ModderContext context, String value) throws Exception;
}
